package csd230.lab1.controllers;

public class EbookNotFoundException extends RuntimeException {
    public EbookNotFoundException(Long id) {
        super("Could not find E-book with ID: " + id);
    }
}
