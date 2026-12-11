package com.mostafa.vesselvisit.service;

public class VesselVisitNotFoundException extends RuntimeException {

    private final Long id;

    public VesselVisitNotFoundException(Long id) {
        super("No vessel visit found with id " + id);
        this.id = id;
    }

    public Long getId() {
        return id;
    }
}
