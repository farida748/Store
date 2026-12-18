package com.store.exception;

public class PriceChangeTooBigException extends ConflictException {

    public PriceChangeTooBigException(int oldPrice, int newPrice) {
        super("the price cannot change by more than half at once (from " + oldPrice + " to " + newPrice + ")");
    }
}
