package io.github.sai359.teacher.security;

import java.util.UUID;

import org.springframework.security.oauth2.jwt.Jwt;

/** The ONLY place a user id comes from: the verified token's subject. Never from a request body or URL. */
public final class CurrentUser {

    private CurrentUser() {}

    public static UUID id(Jwt jwt) {
        return UUID.fromString(jwt.getSubject());
    }
}
