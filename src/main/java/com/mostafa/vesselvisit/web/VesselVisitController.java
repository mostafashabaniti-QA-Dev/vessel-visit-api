package com.mostafa.vesselvisit.web;

import com.mostafa.vesselvisit.domain.VisitStatus;
import com.mostafa.vesselvisit.dto.VesselVisitRequest;
import com.mostafa.vesselvisit.dto.VesselVisitResponse;
import com.mostafa.vesselvisit.service.VesselVisitService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/vessel-visits")
@Tag(name = "Vessel Visits", description = "Book, read, update and delete vessel visits for a berth.")
public class VesselVisitController {

    private final VesselVisitService service;

    public VesselVisitController(VesselVisitService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "List vessel visits",
            description = "Returns every visit, earliest ETA first, or only the visits in one status.")
    @ApiResponse(responseCode = "400", description = "The status value is not one of the four visit statuses",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    public List<VesselVisitResponse> list(
            @Parameter(description = "Optional status filter; omit it to get every visit", example = "ARRIVED")
            @RequestParam(name = "status", required = false) VisitStatus status) {
        return service.findAll(status);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Read one vessel visit by id")
    @ApiResponse(responseCode = "404", description = "No visit exists with that id",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    public VesselVisitResponse get(
            @Parameter(description = "Id of the visit", example = "1") @PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    @Operation(summary = "Create a vessel visit",
            description = "The IMO number must be unique across visits and etd must be after eta.")
    @ApiResponse(responseCode = "201", description = "Visit created; Location holds the URL of the new visit",
            headers = @Header(name = "Location", description = "URL of the created visit"))
    @ApiResponse(responseCode = "400", description = "Validation failed; fieldErrors names each bad field",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "409", description = "A visit already exists for that IMO number",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    public ResponseEntity<VesselVisitResponse> create(@Valid @RequestBody VesselVisitRequest request) {
        VesselVisitResponse created = service.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Replace a vessel visit",
            description = "Every field is replaced, so send the whole visit. The IMO number may stay as it is.")
    @ApiResponse(responseCode = "404", description = "No visit exists with that id",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "400", description = "Validation failed; fieldErrors names each bad field",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "409", description = "Another visit already uses that IMO number",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    public VesselVisitResponse update(
            @Parameter(description = "Id of the visit", example = "2") @PathVariable Long id,
            @Valid @RequestBody VesselVisitRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a vessel visit", description = "Returns 204 with no body when the visit is gone.")
    @ApiResponse(responseCode = "204", description = "Visit deleted")
    @ApiResponse(responseCode = "404", description = "No visit exists with that id",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    public void delete(
            @Parameter(description = "Id of the visit", example = "4") @PathVariable Long id) {
        service.delete(id);
    }
}
