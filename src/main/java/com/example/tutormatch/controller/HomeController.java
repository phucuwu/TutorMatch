package com.example.tutormatch.controller;

import org.springframework.boot.availability.ApplicationAvailability;
import org.springframework.boot.availability.ReadinessState;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {
    private final ApplicationAvailability availability;

    public HomeController(ApplicationAvailability availability) {
        this.availability = availability;
    }

    @GetMapping("/") public String home() { return "home"; }

    @GetMapping("/ready")
    public ResponseEntity<Void> readiness() {
        var status = availability.getReadinessState() == ReadinessState.ACCEPTING_TRAFFIC
                ? HttpStatus.OK : HttpStatus.SERVICE_UNAVAILABLE;
        return ResponseEntity.status(status).build();
    }
}
