package com.store.exception;

public class NotEnoughStockException extends ConflictException {

    public NotEnoughStockException(int requested, int available) {
        super("cannot sell " + requested + ", only " + available + " in stock");
    }
}
