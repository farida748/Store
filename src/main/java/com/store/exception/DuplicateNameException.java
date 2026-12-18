package com.store.exception;

public class DuplicateNameException extends ConflictException {

    public DuplicateNameException(String type, String name) {
        super("there is already a " + type + " called '" + name + "'");
    }
}
