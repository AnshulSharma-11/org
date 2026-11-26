package com.orgpluse.auth.controllers;

import com.orgpluse.auth.services.DemoAuthService;
import com.orgpluse.response_wrapper.ResponseWrapper;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth/demo")
@CrossOrigin(origins = "http://localhost:3000")
public class DemoAuthController {

    @Autowired
    private DemoAuthService demoAuthService;

    // POST /api/v1/auth/demo/admin     → JWT for the demo HR user
    @PostMapping("/admin")
    public ResponseEntity<ResponseWrapper> admin() {
        return demoAuthService.demoAdmin();
    }

    // POST /api/v1/auth/demo/employee  → JWT for the demo employee
    @PostMapping("/employee")
    public ResponseEntity<ResponseWrapper> employee() {
        return demoAuthService.demoEmployee();
    }
}
