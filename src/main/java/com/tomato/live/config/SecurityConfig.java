package com.tomato.live.config;

import com.tomato.live.security.JwtAuthenticationFilter;
import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(
            JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
                .csrf(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/auth/register",
                                "/api/auth/login"
                        ).permitAll()

                        .requestMatchers(
                                "/actuator/health"
                        ).permitAll()

                        .dispatcherTypeMatchers(
                                DispatcherType.ERROR
                        ).permitAll()
                        .requestMatchers("/api/admin/**")
                        .hasRole("ADMIN")

                        .requestMatchers("/api/restaurant/**")
                        .hasRole("RESTAURANT")

                        .requestMatchers("/api/rider/**")
                        .hasRole("RIDER")

                        .requestMatchers("/api/customer/**")
                        .hasRole("CUSTOMER")
                        .requestMatchers(HttpMethod.POST,
                                "/api/payments/webhook").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/orders")
                        .hasRole("CUSTOMER")

                        .requestMatchers(HttpMethod.GET, "/api/orders")
                        .hasRole("CUSTOMER")

                        .requestMatchers(HttpMethod.POST, "/api/orders/*/status")
                        .hasAnyRole("CUSTOMER", "RESTAURANT", "RIDER")

                        .requestMatchers("/api/riders/**")
                        .hasRole("RIDER")

                        .requestMatchers(HttpMethod.GET, "/api/orders/*/track")
                        .hasRole("CUSTOMER")

                        .requestMatchers(HttpMethod.GET, "/api/orders/*")
                        .hasAnyRole("CUSTOMER", "RESTAURANT", "RIDER", "ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/eval/actors")
                        .permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/support/ask")
                        .hasRole("CUSTOMER")
                        .anyRequest().authenticated()
                )

                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(
                                (request, response, exception) ->
                                        response.sendError(401, "Unauthorized")
                        )
                )

                .addFilterBefore(
                        jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }
}