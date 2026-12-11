package com.mostafa.vesselvisit.service;

public class DuplicateImoNumberException extends RuntimeException {

    public DuplicateImoNumberException(String imoNumber) {
        super("A vessel visit already exists for IMO number " + imoNumber);
    }
}
