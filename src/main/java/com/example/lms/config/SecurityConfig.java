package com.example.lms.config;

import com.example.lms.entity.User.Role;
import com.example.lms.service.AuthService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.filter.CorsFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final AuthService authService;

    public SecurityConfig(AuthService authService) {
        this.authService = authService;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(authz -> authz
                // Public endpoints
                .requestMatchers("/api/auth/**").permitAll()
                .requestMatchers("/api/courses/**").permitAll()
                .requestMatchers("/api/modules/**").permitAll()
                .requestMatchers("/api/lessons/**").permitAll()
                .requestMatchers("/api/articles/**").permitAll()
                
                // Protected endpoints - Instructors and Admins
                .requestMatchers(HttpMethod.POST, "/api/courses/**").hasAnyRole(Role.INSTRUCTOR.name(), Role.ADMIN.name())
                .requestMatchers(HttpMethod.PUT, "/api/courses/**").hasAnyRole(Role.INSTRUCTOR.name(), Role.ADMIN.name())
                .requestMatchers(HttpMethod.DELETE, "/api/courses/**").hasAnyRole(Role.INSTRUCTOR.name(), Role.ADMIN.name())
                
                // Admin only endpoints
                .requestMatchers(HttpMethod.POST, "/api/articles/**").hasRole(Role.ADMIN.name())
                .requestMatchers(HttpMethod.PUT, "/api/articles/**").hasRole(Role.ADMIN.name())
                .requestMatchers(HttpMethod.DELETE, "/api/articles/**").hasRole(Role.ADMIN.name())
                .requestMatchers("/api/admin/**").hasRole(Role.ADMIN.name())
                
                // All other requests need authentication
                .anyRequest().authenticated()
            )
            .httpBasic(Customizer.withDefaults());

        return http.build();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
