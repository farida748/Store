package com.store.exception;

public class StockLimitException extends ConflictException {

    public StockLimitException() {
        super("that is more stock than we can store");
    }
}
