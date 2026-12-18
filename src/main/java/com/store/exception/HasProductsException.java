package com.store.exception;

public class HasProductsException extends ConflictException {

    public HasProductsException(String type, Long id) {
        super("you can't delete " + type + " " + id + ", it still has products");
    }
}
