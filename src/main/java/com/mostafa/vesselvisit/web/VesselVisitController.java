package com.mostafa.vesselvisit.web;

import com.mostafa.vesselvisit.domain.VisitStatus;
import com.mostafa.vesselvisit.dto.VesselVisitRequest;
import com.mostafa.vesselvisit.dto.VesselVisitResponse;
import com.mostafa.vesselvisit.service.VesselVisitService;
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
public class VesselVisitController {

    private final VesselVisitService service;

    public VesselVisitController(VesselVisitService service) {
        this.service = service;
    }

    /** Optional ?status=SCHEDULED filter; without it every visit is returned, earliest ETA first. */
    @GetMapping
    public List<VesselVisitResponse> list(@RequestParam(name = "status", required = false) VisitStatus status) {
        return service.findAll(status);
    }

    @GetMapping("/{id}")
    public VesselVisitResponse get(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    public ResponseEntity<VesselVisitResponse> create(@Valid @RequestBody VesselVisitRequest request) {
        VesselVisitResponse created = service.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    public VesselVisitResponse update(@PathVariable Long id, @Valid @RequestBody VesselVisitRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
