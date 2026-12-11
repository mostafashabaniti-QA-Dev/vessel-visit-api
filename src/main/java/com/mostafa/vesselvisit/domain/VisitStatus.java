package com.mostafa.vesselvisit.domain;

/**
 * Lifecycle of a vessel visit, from the moment the berth is booked until the vessel sails.
 */
public enum VisitStatus {
    SCHEDULED,
    ARRIVED,
    DEPARTED,
    CANCELLED
}
