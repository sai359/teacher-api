package io.github.sai359.teacher.common;

/**
 * 404. Also used when a resource exists but belongs to someone else:
 * answering 403 would confirm to an attacker that the id exists.
 */
public class NotFoundException extends RuntimeException {
    public NotFoundException(String what) {
        super(what + " not found.");
    }
}
