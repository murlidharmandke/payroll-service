package com.murlidhar.payrollservice.controller;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;


@RestController
@RequestMapping("/api")
public class payrollController {
    @GetMapping("/welcome")
    public String Employee() {
        return "Murlidhar Mandke";
    }
    
}
