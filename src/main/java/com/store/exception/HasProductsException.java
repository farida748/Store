package com.store.exception;

public class HasProductsException extends ConflictException {

    public HasProductsException(String type, Long id) {
        super("cannot delete " + type + " " + id + " because it still has products");
    }
}
