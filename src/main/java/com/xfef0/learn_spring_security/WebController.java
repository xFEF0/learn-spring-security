package com.xfef0.learn_spring_security;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class WebController {

    @GetMapping("/")
    public String publicPage() {
        return "Hello world!";
    }

    @GetMapping("/private")
    public String privatePage() {
        return "Mmmmm this should be private 🤐";
    }
}
