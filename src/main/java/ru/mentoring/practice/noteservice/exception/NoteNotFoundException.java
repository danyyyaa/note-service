package ru.mentoring.practice.noteservice.exception;

public class NoteNotFoundException extends NoteException {

    public NoteNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }

    public NoteNotFoundException(String message) {
        super(message);
    }
}
