package io.github.sai359.teacher;

import java.time.Clock;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
@ConfigurationPropertiesScan
public class TeacherApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(TeacherApiApplication.class, args);
    }

    /** Injected everywhere we need "now", so tests can freeze time. */
    @Bean
    Clock clock() {
        return Clock.systemUTC();
    }
}
