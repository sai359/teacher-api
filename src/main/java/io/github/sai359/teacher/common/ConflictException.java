package io.github.sai359.teacher.common;

/** 409: the request is valid but the current state doesn't allow it (e.g. the upload never arrived). */
public class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }
}
