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
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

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

                // Enable CORS instead of disabling it
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))

                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                .authorizeHttpRequests(auth -> auth

                        // Important for browser preflight requests
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                        // Public auth APIs
                        .requestMatchers(
                                "/users/userlogin",
                                "/users/userregister"
                        ).permitAll()


                        .requestMatchers(HttpMethod.GET, "/bookings/driver/my").hasRole("DRIVER")
                        .requestMatchers(HttpMethod.PUT, "/bookings/driver/accept/**").hasRole("DRIVER")

                        .requestMatchers(HttpMethod.GET, "/vehicles/available-approved").permitAll()
                        .requestMatchers(HttpMethod.GET, "/vehicles/*").permitAll()
                        .requestMatchers(HttpMethod.GET, "/users/public/*").permitAll()

                        .requestMatchers(HttpMethod.GET, "/vehicles/available-approved").permitAll()

                        .requestMatchers(HttpMethod.POST, "/bookings/create").authenticated()
                        .requestMatchers(HttpMethod.GET, "/bookings/my").authenticated()

                        .requestMatchers(HttpMethod.GET, "/bookings/all").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/bookings/accept/**").hasRole("DRIVER")

                        .requestMatchers(HttpMethod.GET, "/vehicles/approved/available").permitAll()

                        .requestMatchers("/vehicles/driver/**").hasRole("DRIVER")

                        .requestMatchers("/vehicles/admin/**").hasRole("ADMIN")

                        // Admin-only car APIs
                        .requestMatchers(HttpMethod.POST, "/cars/add").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/cars/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/cars/**").hasRole("ADMIN")

                        // Other APIs
                        .requestMatchers("/bookings/**").authenticated()

                        .anyRequest().authenticated()
                )

                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration configuration = new CorsConfiguration();

        configuration.setAllowedOrigins(List.of(
                "http://localhost:3000"
        ));

        configuration.setAllowedMethods(List.of(
                "GET",
                "POST",
                "PUT",
                "DELETE",
                "OPTIONS"
        ));

        configuration.setAllowedHeaders(List.of(
                "Authorization",
                "Content-Type"
        ));

        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", configuration);

        return source;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}