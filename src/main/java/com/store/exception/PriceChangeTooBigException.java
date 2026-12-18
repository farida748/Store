package com.store.exception;

public class PriceChangeTooBigException extends ConflictException {

    public PriceChangeTooBigException(int oldPrice, int newPrice) {
        super("the price can't go from " + oldPrice + " to " + newPrice + ", the limit is half of the current price");
    }
}
