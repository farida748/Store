package com.store.exception;

// every broken business rule extends this one, so the advice handles them all in one place (409)
public abstract class ConflictException extends RuntimeException {

    protected ConflictException(String message) {
        super(message);
    }
}
