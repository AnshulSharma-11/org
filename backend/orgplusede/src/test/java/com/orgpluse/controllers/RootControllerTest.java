package com.orgpluse.controllers;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RootControllerTest {

    @Test
    void redirectsRootToConfiguredFrontend() {
        String frontendUrl = "https://example.vercel.app";

        var response = new RootController(frontendUrl).redirectToFrontend();

        assertEquals(HttpStatus.FOUND, response.getStatusCode());
        assertEquals(frontendUrl, response.getHeaders().getLocation().toString());
    }
}
