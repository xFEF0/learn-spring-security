package com.xfef0.learn_spring_security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

@RestController
public class WebController {

    @GetMapping("/")
    public String publicPage() {
        return "Hello world!";
    }

    @GetMapping("/private")
    public String privatePage() {
        // Thread local, not shared with other threads
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return "Welcome to the VIP room ~[ " +
                getName(authentication)
                + " ]~ 🥳☕";
    }

    private static String getName(Authentication authentication) {
        return Optional.of(authentication.getPrincipal())
                .filter(OidcUser.class::isInstance)
                .map(OidcUser.class::cast)
                .map(OidcUser::getGivenName)
                .orElseGet(authentication::getName);
    }
}
