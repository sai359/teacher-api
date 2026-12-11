package io.github.sai359.teacher.common;

/** Thrown by stubs whose logic hasn't been written yet. Mapped to HTTP 501. */
public class NotImplementedYetException extends RuntimeException {
    public NotImplementedYetException(String what) {
        super(what + " is not implemented yet.");
    }
}
