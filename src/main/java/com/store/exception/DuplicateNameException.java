package com.store.exception;

public class DuplicateNameException extends ConflictException {

    public DuplicateNameException(String type, String name) {
        super("a " + type + " with the name '" + name + "' already exists");
    }
}
