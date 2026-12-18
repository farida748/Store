package com.store.exception;

public class NotEnoughStockException extends ConflictException {

    public NotEnoughStockException(int requested, int available) {
        super("you can't sell " + requested + ", there are only " + available + " in stock");
    }
}
