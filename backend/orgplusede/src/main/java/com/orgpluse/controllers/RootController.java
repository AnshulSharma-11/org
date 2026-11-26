package com.orgpluse.controllers;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
public class RootController {

    private final URI frontendUrl;

    public RootController(@Value("${app.frontend-url}") String frontendUrl) {
        this.frontendUrl = URI.create(frontendUrl);
    }

    @GetMapping("/")
    public ResponseEntity<Void> redirectToFrontend() {
        return ResponseEntity.status(HttpStatus.FOUND)
                .location(frontendUrl)
                .build();
    }
}
