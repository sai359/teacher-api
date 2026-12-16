package io.github.sai359.teacher.common;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * App-wide error mapping. Everything comes back as RFC 9457 Problem Details.
 * Validation errors (400) are already handled by Spring because problemdetails are enabled.
 */
@RestControllerAdvice
public class ApiExceptionHandler {

    /** A feature that exists in the API but whose logic hasn't been written yet. */
    @ExceptionHandler(NotImplementedYetException.class)
    ProblemDetail notImplemented(NotImplementedYetException e) {
        var pd = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_IMPLEMENTED, e.getMessage());
        pd.setTitle("Not implemented yet");
        return pd;
    }

    @ExceptionHandler(NotFoundException.class)
    ProblemDetail notFound(NotFoundException e) {
        var pd = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
        pd.setTitle("Not found");
        return pd;
    }

    @ExceptionHandler(ConflictException.class)
    ProblemDetail conflict(ConflictException e) {
        var pd = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.getMessage());
        pd.setTitle("Conflict");
        return pd;
    }

    /** Business-rule violations that validation annotations can't express (e.g. "rate too high for this type"). */
    @ExceptionHandler(IllegalArgumentException.class)
    ProblemDetail badInput(IllegalArgumentException e) {
        var pd = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.getMessage());
        pd.setTitle("Invalid input");
        return pd;
    }
}
