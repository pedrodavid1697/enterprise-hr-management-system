package com.example.hr_management_system.config;


import com.example.hr_management_system.dto.ErrorResponse;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;


import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsConfigurationSource;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;
import tools.jackson.databind.ObjectMapper;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.time.LocalDateTime;
import java.util.Base64;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {
    //Dev Only: lets you build and test the crud before adding JWT login.

//    private ObjectMapper objectMapper;


    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    //Configure JwtEncoder and JwtDecoder
    @Bean
    public SecretKey jwtSecretKey(
        @Value("${app.security.jwt.secret}") String secret) {

        byte[] decodedKey = Base64.getDecoder().decode(secret);

        if(decodedKey.length <32) {
            throw new IllegalArgumentException(
                    "JWT secret must contain at least 32 bytes" );
        }

        return new SecretKeySpec(decodedKey, "HmacSHA256");
        }

    @Bean
    public JwtEncoder jwtEncoder(SecretKey jwtSecretKey) {
        return new NimbusJwtEncoder(
                new ImmutableSecret<>(jwtSecretKey) );
    }

    @Bean
    public JwtDecoder jwtDecoder(SecretKey jwtSecretKey) {

        return NimbusJwtDecoder
                .withSecretKey(jwtSecretKey)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();
    }

    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtGrantedAuthoritiesConverter authoritiesConverter = new JwtGrantedAuthoritiesConverter();

        authoritiesConverter.setAuthoritiesClaimName("roles");

        //The roles already contain ROLE
        authoritiesConverter.setAuthorityPrefix("");

        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();

        converter.setJwtGrantedAuthoritiesConverter(authoritiesConverter);

        return converter;
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration ) throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http,ObjectMapper objectMapper,
                                    JwtAuthenticationConverter jwtConverter) throws Exception {
        http
                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint((request,response, ex) -> {
                            response.setStatus(401);
                            response.setContentType("application/json");

                            objectMapper.writeValue(response.getOutputStream(),
                                    new ErrorResponse(
                                            LocalDateTime.now(),
                                            401,
                                            "Unauthorized",
                                            "Authentication is required",
                                            request.getRequestURI()
                                    )
                            );
                        })
                        .accessDeniedHandler((request, response, ex) ->{

                            response.setStatus(403);
                            response.setContentType("application/json");

                            objectMapper.writeValue(response.getOutputStream(),
                                    new ErrorResponse(
                                            LocalDateTime.now(),
                                            403,
                                            "Forbidden",
                                            "You do not have the permission to access this resource",
                                            request.getRequestURI()
                                    )
                            );
                        })
                )
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                .authorizeHttpRequests(
                auth -> auth

                        //Health check
                        .requestMatchers("/actuator/health", "/actuator/health/**").permitAll()

                        // Anyone can log in
                        .requestMatchers("/api/auth/login").permitAll()

                        // Employees can access their own profile
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/employees/me"
                        ).hasRole("EMPLOYEE")

                        // Admin and HR can access employee management APIs
                        .requestMatchers("/api/employees/**")
                        .hasAnyRole("ADMIN", "HR")

                        // Only ADMIN can access admin APIs
                        .requestMatchers("/api/admin/**")
                        .hasRole("ADMIN")

                        // ADMIN and HR can manage departments
                        .requestMatchers("/api/departments/**")
                        .hasAnyRole("ADMIN", "HR")

                        //Login, Refresh and Logout
                        .requestMatchers("/api/auth/login", "/api/auth/refresh", "/api/auth/logout")
                        .permitAll()

                        // Everything else requires authentication
                        .anyRequest().authenticated()
                )

                .oauth2ResourceServer(oauth2 ->
                        oauth2.jwt(jwt->
                                jwt.jwtAuthenticationConverter(jwtConverter))
                );


        return http.build();

    }


    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration configuration =
                new CorsConfiguration();

        configuration.setAllowedOrigins(
                java.util.List.of(
                        "https://your-frontend-domain.com"
                )
        );

        configuration.setAllowedMethods(
                java.util.List.of(
                        "GET", "POST", "PUT", "PATCH", "DELETE"
                )
        );

        configuration.setAllowedHeaders(
                java.util.List.of(
                        "Authorization",
                        "Content-Type",
                        "X-CSRF-TOKEN"
                )
        );

        // Needed when using cross-origin cookies.
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration(
                "/**",
                configuration
        );

        return source;
    }


}
