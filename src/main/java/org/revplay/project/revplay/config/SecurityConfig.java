package org.revplay.project.revplay.config;

import lombok.RequiredArgsConstructor;
import org.revplay.project.revplay.security.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

/**
 * Security Configuration for JWT-based Authentication
 * 
 * This configuration:
 * - Disables CSRF (we're using stateless JWT)
 * - Enables CORS
 * - Configures session management as STATELESS
 * - Defines public and protected endpoints
 * - Adds JWT filter before UsernamePasswordAuthenticationFilter
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

        private final JwtAuthenticationFilter jwtAuthFilter;
        private final UserDetailsService userDetailsService;

        @Bean
        public PasswordEncoder passwordEncoder() {
                return new BCryptPasswordEncoder(12);
        }

        @Bean
        public DaoAuthenticationProvider authenticationProvider() {
                DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
                authProvider.setUserDetailsService(userDetailsService);
                authProvider.setPasswordEncoder(passwordEncoder());
                return authProvider;
        }

        @Bean
        public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
                return config.getAuthenticationManager();
        }

        @Bean
        public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
                http
                                // Disable CSRF for stateless API
                                .csrf(csrf -> csrf.disable())

                                // Enable CORS
                                .cors(cors -> cors.configurationSource(corsConfigurationSource()))

                                // Session management - STATELESS for JWT
                                .sessionManagement(session -> session
                                                .sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                                // Authorization rules
                                .authorizeHttpRequests(auth -> auth
                                                // Public view pages (HTML templates)
                                                .requestMatchers("/", "/index", "/home").permitAll()
                                                .requestMatchers("/login", "/register").permitAll()
                                                .requestMatchers("/browse", "/search").permitAll()

                                                // Error page
                                                .requestMatchers("/error").permitAll()

                                                // Public API endpoints
                                                .requestMatchers("/api/auth/**").permitAll()

                                                // Static resources
                                                .requestMatchers("/css/**", "/js/**", "/images/**", "/uploads/**")
                                                .permitAll()

                                                // Public API endpoints (read-only)
                                                .requestMatchers(HttpMethod.GET, "/api/songs/**").permitAll()
                                                .requestMatchers(HttpMethod.GET, "/api/albums/**").permitAll()
                                                .requestMatchers(HttpMethod.GET, "/api/artists/**").permitAll()
                                                .requestMatchers(HttpMethod.GET, "/api/playlists/public/**").permitAll()

                                                // Artist-only view pages - require authentication
                                                .requestMatchers("/artist/**").hasRole("ARTIST")

                                                // Artist-only API endpoints
                                                .requestMatchers(HttpMethod.POST, "/api/songs").hasRole("ARTIST")
                                                .requestMatchers(HttpMethod.PUT, "/api/songs/**").hasRole("ARTIST")
                                                .requestMatchers(HttpMethod.DELETE, "/api/songs/**").hasRole("ARTIST")
                                                .requestMatchers(HttpMethod.POST, "/api/albums/**").hasRole("ARTIST")
                                                .requestMatchers(HttpMethod.PUT, "/api/albums/**").hasRole("ARTIST")
                                                .requestMatchers(HttpMethod.DELETE, "/api/albums/**").hasRole("ARTIST")
                                                .requestMatchers("/api/analytics/**").hasRole("ARTIST")

                                                // All other requests require authentication
                                                .anyRequest().authenticated())

                                // Add JWT filter
                                .authenticationProvider(authenticationProvider())
                                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

                return http.build();
        }

        /**
         * CORS configuration
         * Allow requests from frontend applications
         */
        @Bean
        public CorsConfigurationSource corsConfigurationSource() {
                CorsConfiguration configuration = new CorsConfiguration();
                configuration.setAllowedOrigins(List.of("http://localhost:8080", "http://localhost:3000"));
                configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
                configuration.setAllowedHeaders(Arrays.asList("Authorization", "Content-Type"));
                configuration.setExposedHeaders(List.of("Authorization"));
                configuration.setAllowCredentials(true);
                configuration.setMaxAge(3600L);

                UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
                source.registerCorsConfiguration("/**", configuration);
                return source;
        }
}
