package com.example.bibliotheque_backend.common.exception;

public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }

    public NotFoundException(String resource, Long id) {
        super(String.format("%s non trouvé avec l'id: %d", resource, id));
    }

    public NotFoundException(String resource, String field, String value) {
        super(String.format("%s non trouvé avec %s: %s", resource, field, value));
    }
}