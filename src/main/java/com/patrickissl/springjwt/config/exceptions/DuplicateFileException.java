package com.patrickissl.springjwt.config.exceptions;

public class DuplicateFileException extends RuntimeException {
    public DuplicateFileException(String message) {
        super(message);
    }
} 