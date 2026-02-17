package csd230.lab1.controllers;

public class AudioBookNotFoundException extends RuntimeException {
    public AudioBookNotFoundException(Long id) {
        super("Could not find Audiobook with ID: " + id);
    }
}
