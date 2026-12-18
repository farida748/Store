package com.store.exception;

// every "id does not exist" exception extends this one, so the advice handles them all in one place (404)
public abstract class NotFoundException extends RuntimeException {

    protected NotFoundException(String message) {
        super(message);
    }
}
