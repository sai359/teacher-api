package io.github.sai359.teacher.welcome;

import java.time.DateTimeException;
import java.time.ZoneId;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;

/**
 * GET /v1/welcome?lat=55.95&lon=-3.19&tz=Europe/London
 * Defaults to Edinburgh if the browser doesn't share a location.
 */
@RestController
@RequestMapping("/v1/welcome")
public class WelcomeController {

    private final WelcomeService service;

    public WelcomeController(WelcomeService service) {
        this.service = service;
    }

    @GetMapping
    public WelcomeResponse welcome(
            @RequestParam(defaultValue = "55.9533") @DecimalMin("-90") @DecimalMax("90") double lat,
            @RequestParam(defaultValue = "-3.1883") @DecimalMin("-180") @DecimalMax("180") double lon,
            @RequestParam(defaultValue = "Europe/London") String tz) {
        return service.welcome(lat, lon, ZoneId.of(tz));
    }

    @ExceptionHandler(DateTimeException.class)
    ProblemDetail badTimezone(DateTimeException e) {
        var pd = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Unknown timezone: " + e.getMessage());
        pd.setTitle("Invalid timezone");
        return pd;
    }
}
