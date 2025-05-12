package com.betgroup.backend.controllers;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

@RestController
public class MainController {

    @GetMapping("/secured")
    public String unsecured(Principal principal) {
        return principal.getName();
    }

}
