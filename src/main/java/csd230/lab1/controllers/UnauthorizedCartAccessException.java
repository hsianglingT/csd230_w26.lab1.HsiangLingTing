package csd230.lab1.controllers;

public class UnauthorizedCartAccessException extends RuntimeException {
    public UnauthorizedCartAccessException() {
        super("You must be logged in to access the cart.");
    }
}
