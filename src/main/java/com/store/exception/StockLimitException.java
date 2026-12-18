package com.store.exception;

public class StockLimitException extends ConflictException {

    public StockLimitException() {
        super("the stock would become larger than the system can store");
    }
}
