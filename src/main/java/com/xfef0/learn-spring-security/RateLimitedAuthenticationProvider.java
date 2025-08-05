package com.xfef0.learn_spring_security;

import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public class RateLimitedAuthenticationProvider implements AuthenticationProvider {

    private final AuthenticationProvider delegate;
    private final ConcurrentMap<String, Instant> cache = new ConcurrentHashMap<>();

    public RateLimitedAuthenticationProvider(AuthenticationProvider delegate) {
        this.delegate = delegate;
    }

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        Authentication parentAuthentication = delegate.authenticate(authentication);
        if (parentAuthentication == null) {
            return null;
        }

        if (updateCache(parentAuthentication)) {
            return parentAuthentication;
        }

        throw new BadCredentialsException("🤠 Not so fast!");
    }

    private boolean updateCache(Authentication parentAuthentication) {
        Instant now = Instant.now();
        String name = parentAuthentication.getName();
        Instant previousAuthTime = cache.get(name);
        cache.put(name, now);
        return previousAuthTime == null ||
                previousAuthTime.plus(Duration.ofMinutes(1)).isBefore(now);
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return delegate.supports(authentication);
    }
}
