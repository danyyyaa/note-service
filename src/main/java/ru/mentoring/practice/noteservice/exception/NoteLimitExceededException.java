package ru.mentoring.practice.noteservice.exception;

public class NoteLimitExceededException extends NoteException {

    public NoteLimitExceededException(String message, Throwable cause) {
        super(message, cause);
    }

    public NoteLimitExceededException(String message) {
        super(message);
    }
}
