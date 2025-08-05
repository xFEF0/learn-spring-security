package com.xfef0.learn_spring_security;

import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;

import java.util.List;
import java.util.Optional;

public class RobotAuthenticationProvider implements AuthenticationProvider {

    private final List<String> passwords;

    public RobotAuthenticationProvider(List<String> passwords) {
        this.passwords = passwords;
    }

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        /* _Imperative equivalent_
           RobotAuthentication authRequest = (RobotAuthentication) authentication;
           String password = authRequest.getPassword();
           if (!passwords.contains(password)) {
               throw new BadCredentialsException("🚫 You are not Ms Robot 🤖");
           }
           return RobotAuthentication.authenticated();
        */
        return Optional.of(authentication)
                .map(com.xfef0.learn_spring_security.RobotAuthentication.class::cast)
                .map(com.xfef0.learn_spring_security.RobotAuthentication::getPassword)
                .filter(passwords::contains)
                .map(password -> com.xfef0.learn_spring_security.RobotAuthentication.authenticated())
                .orElseThrow(() -> new BadCredentialsException("🚫 You are not Ms Robot 🤖"));
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return com.xfef0.learn_spring_security.RobotAuthentication.class.isAssignableFrom(authentication);
    }
}
