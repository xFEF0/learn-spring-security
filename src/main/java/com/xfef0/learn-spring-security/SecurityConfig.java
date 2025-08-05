package com.xfef0.learn_spring_security;

import org.springframework.context.ApplicationListener;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationEventPublisher;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.ObjectPostProcessor;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   AuthenticationEventPublisher publisher) throws Exception {


        return http
                .authorizeHttpRequests(
                        authorizeConfig -> {
                            authorizeConfig.requestMatchers("/").permitAll();
                            authorizeConfig.requestMatchers("/error").permitAll();
                            authorizeConfig.requestMatchers("/favicon.ico").permitAll();
                            authorizeConfig.anyRequest().authenticated();
                        }
                )
                .formLogin(Customizer.withDefaults())
                .oauth2Login(oauth2Configurer -> {
                    oauth2Configurer.withObjectPostProcessor(
                            new ObjectPostProcessor<AuthenticationProvider>() {
                                @Override
                                public <O extends AuthenticationProvider> O postProcess(O object) {
                                    return (O) new com.xfef0.learn_spring_security.RateLimitedAuthenticationProvider(object);
                                }
                            }
                    );
                })
                .apply(new com.xfef0.learn_spring_security.RobotLoginConfigurer()
                            .password("beep-boop")
                            .password("boop-beep")).and() // DEPRECATED!
                .authenticationProvider(new com.xfef0.learn_spring_security.FefoAuthenticationProvider())
                .build();
    }

    @Bean
    public UserDetailsService userDetailsService() {
        return new InMemoryUserDetailsManager(
                User.builder()
                        .username("fefo")
                        .password("{noop}password")
                        .authorities("ROLE_user")
                        .build()
        );
    }

    @Bean
    public ApplicationListener<AuthenticationSuccessEvent> authenticationSuccessListener() {
        return event -> {
            System.out.printf("🎉 SUCCESS [%s] %s\n",
                    event.getAuthentication().getClass().getSimpleName(),
                    event.getAuthentication().getName()
            );
        };
    }
}
