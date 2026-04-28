package com.lms.backend.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HomeController {

    @GetMapping("/")
    public String home() {
        return "<h1>Loan Management System Backend is Successfully Running!</h1>" +
               "<p>Access the API documentation at: <a href='/swagger-ui.html'>/swagger-ui.html</a></p>" +
               "<p>Access the H2 Console at: <a href='/h2-console'>/h2-console</a></p>";
    }
}
