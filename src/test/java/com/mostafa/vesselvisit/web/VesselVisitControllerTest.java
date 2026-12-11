package com.mostafa.vesselvisit.web;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.matchesPattern;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * End-to-end tests over the HTTP layer: real Spring context, real H2 database,
 * assertions on status codes and JSON bodies. Each test rolls back, so the seed
 * data stays the same for every test.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class VesselVisitControllerTest {

    private static final String VALID_BODY = """
            {
              "vesselName": "Ocean Pioneer",
              "imoNumber": "IMO9123456",
              "berthCode": "B21",
              "eta": "2026-12-20T08:00:00",
              "etd": "2026-12-21T16:30:00",
              "status": "SCHEDULED"
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("GET /api/v1/vessel-visits returns the seeded visits, earliest ETA first")
    void returnsAllVisits() throws Exception {
        mockMvc.perform(get("/api/v1/vessel-visits"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(4)))
                .andExpect(jsonPath("$[0].vesselName").value("Maersk Titan"))
                .andExpect(jsonPath("$[0].status").value("DEPARTED"));
    }

    @Test
    @DisplayName("GET /api/v1/vessel-visits?status=ARRIVED filters by status")
    void filtersByStatus() throws Exception {
        mockMvc.perform(get("/api/v1/vessel-visits").param("status", "ARRIVED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].vesselName").value("Ever Given"))
                .andExpect(jsonPath("$[0].berthCode").value("B07"));
    }

    @Test
    @DisplayName("GET with an unknown status value is a 400, not a 500")
    void rejectsUnknownStatusValue() throws Exception {
        mockMvc.perform(get("/api/v1/vessel-visits").param("status", "DOCKED"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.path").value("/api/v1/vessel-visits"));
    }

    @Test
    @DisplayName("GET /api/v1/vessel-visits/{id} returns one visit")
    void returnsVisitById() throws Exception {
        mockMvc.perform(get("/api/v1/vessel-visits/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.vesselName").value("MSC Aria"))
                .andExpect(jsonPath("$.imoNumber").value("IMO9811000"))
                .andExpect(jsonPath("$.eta").value("2026-12-12T06:00:00"));
    }

    @Test
    @DisplayName("GET /api/v1/vessel-visits/{id} for a missing id returns a clean 404")
    void returnsNotFoundForMissingVisit() throws Exception {
        mockMvc.perform(get("/api/v1/vessel-visits/9999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("No vessel visit found with id 9999"));
    }

    @Test
    @DisplayName("POST /api/v1/vessel-visits creates a visit and returns 201 with a Location header")
    void createsVisit() throws Exception {
        mockMvc.perform(post("/api/v1/vessel-visits")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location",
                        matchesPattern("http://localhost/api/v1/vessel-visits/\\d+")))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.vesselName").value("Ocean Pioneer"))
                .andExpect(jsonPath("$.status").value("SCHEDULED"));
    }

    @Test
    @DisplayName("POST with a blank name and a malformed IMO number returns 400 with field errors")
    void rejectsInvalidPayload() throws Exception {
        String body = """
                {
                  "vesselName": "   ",
                  "imoNumber": "12345",
                  "berthCode": "B21",
                  "eta": "2026-12-20T08:00:00",
                  "etd": "2026-12-21T16:30:00",
                  "status": "SCHEDULED"
                }
                """;

        mockMvc.perform(post("/api/v1/vessel-visits")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Request validation failed"))
                .andExpect(jsonPath("$.fieldErrors.vesselName").value("vesselName is required"))
                .andExpect(jsonPath("$.fieldErrors.imoNumber")
                        .value("imoNumber must look like IMO1234567"));
    }

    @Test
    @DisplayName("POST with etd before eta returns 400 from the cross-field check")
    void rejectsEtdBeforeEta() throws Exception {
        String body = """
                {
                  "vesselName": "Ocean Pioneer",
                  "imoNumber": "IMO9123456",
                  "berthCode": "B21",
                  "eta": "2026-12-21T08:00:00",
                  "etd": "2026-12-20T08:00:00",
                  "status": "SCHEDULED"
                }
                """;

        mockMvc.perform(post("/api/v1/vessel-visits")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.etdAfterEta").value("etd must be after eta"));
    }

    @Test
    @DisplayName("POST with an IMO number that already exists returns 409")
    void rejectsDuplicateImoNumber() throws Exception {
        String body = """
                {
                  "vesselName": "MSC Aria Again",
                  "imoNumber": "IMO9811000",
                  "berthCode": "B12",
                  "eta": "2026-12-20T08:00:00",
                  "etd": "2026-12-21T16:30:00",
                  "status": "SCHEDULED"
                }
                """;

        mockMvc.perform(post("/api/v1/vessel-visits")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message")
                        .value("A vessel visit already exists for IMO number IMO9811000"));
    }

    @Test
    @DisplayName("PUT /api/v1/vessel-visits/{id} updates the visit")
    void updatesVisit() throws Exception {
        String body = """
                {
                  "vesselName": "Ever Given",
                  "imoNumber": "IMO9811001",
                  "berthCode": "B08",
                  "eta": "2026-12-12T09:30:00",
                  "etd": "2026-12-13T02:00:00",
                  "status": "DEPARTED"
                }
                """;

        mockMvc.perform(put("/api/v1/vessel-visits/2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.berthCode").value("B08"))
                .andExpect(jsonPath("$.status").value("DEPARTED"));
    }

    @Test
    @DisplayName("PUT on a missing id returns 404")
    void updateMissingVisitReturns404() throws Exception {
        mockMvc.perform(put("/api/v1/vessel-visits/4242")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("No vessel visit found with id 4242"));
    }

    @Test
    @DisplayName("DELETE /api/v1/vessel-visits/{id} returns 204 and the visit is gone")
    void deletesVisit() throws Exception {
        mockMvc.perform(delete("/api/v1/vessel-visits/3"))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/vessel-visits/3"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("DELETE on a missing id returns 404")
    void deleteMissingVisitReturns404() throws Exception {
        mockMvc.perform(delete("/api/v1/vessel-visits/7777"))
                .andExpect(status().isNotFound());
    }
}
