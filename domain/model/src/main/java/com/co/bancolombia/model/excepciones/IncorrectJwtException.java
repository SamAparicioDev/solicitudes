package com.co.bancolombia.model.excepciones;

public class IncorrectJwtException extends RuntimeException {
    public IncorrectJwtException(String message) {
        super(message);
    }
}
