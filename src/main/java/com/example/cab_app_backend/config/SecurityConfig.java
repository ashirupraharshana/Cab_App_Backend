package com.example.cab_app_backend.config;

import com.example.cab_app_backend.security.JwtFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    private final JwtFilter jwtFilter;

    public SecurityConfig(JwtFilter jwtFilter) {
        this.jwtFilter = jwtFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
                .csrf(csrf -> csrf.disable())
                .cors(cors -> cors.disable())
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .authorizeHttpRequests(auth -> auth

                        // Public APIs
                        .requestMatchers(
                                "/users/userlogin",
                                "/users/userregister"
                        ).permitAll()

                        // Public car view APIs
                        .requestMatchers(HttpMethod.GET, "/cars/all").permitAll()
                        .requestMatchers(HttpMethod.GET, "/cars/status/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/cars/*").permitAll()

                        // Admin only
                        .requestMatchers("/users/all").hasRole("ADMIN")
                        .requestMatchers("/users/staffregister").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/cars/add").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/cars/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/cars/**").hasRole("ADMIN")

                        // Booking APIs need login
                        .requestMatchers("/bookings/**").authenticated()

                        // Everything else needs login
                        .anyRequest().authenticated()
                )
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}