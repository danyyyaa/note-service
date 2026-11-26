package ru.mentoring.practice.noteservice.exceptionl;

public class NoteNotFoundException extends NoteException {

    public NoteNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }

    public NoteNotFoundException(String message) {
        super(message);
    }
}
