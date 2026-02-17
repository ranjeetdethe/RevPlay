package org.revplay.project.revplay.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.revplay.project.revplay.dto.request.LoginRequest;
import org.revplay.project.revplay.dto.request.RegisterRequest;
import org.revplay.project.revplay.dto.response.JwtResponse;
import org.revplay.project.revplay.dto.response.MessageResponse;
import org.revplay.project.revplay.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;

/**
 * REST API Controller for Authentication
 * Handles user registration and login
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@CrossOrigin(origins = "*", maxAge = 3600)
public class AuthController {

    private final AuthService authService;

    /**
     * POST /api/auth/register
     * Register a new user (Listener or Artist)
     */
    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest request,
            HttpServletResponse httpServletResponse) {
        try {
            JwtResponse response = authService.register(request);

            // Set HttpOnly Cookie
            Cookie cookie = new Cookie("accessToken", response.getToken());
            cookie.setHttpOnly(true);
            cookie.setPath("/");
            cookie.setMaxAge(24 * 60 * 60); // 1 day
            httpServletResponse.addCookie(cookie);

            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    /**
     * POST /api/auth/login
     * Authenticate user and return JWT token
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request, HttpServletResponse httpServletResponse) {
        try {
            JwtResponse response = authService.login(request);

            // Set HttpOnly Cookie
            Cookie cookie = new Cookie("accessToken", response.getToken());
            cookie.setHttpOnly(true);
            cookie.setPath("/");
            cookie.setMaxAge(24 * 60 * 60); // 1 day
            httpServletResponse.addCookie(cookie);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse("Invalid username or password"));
        }
    }

    /**
     * POST /api/auth/logout
     * Clear the JWT token cookie
     */
    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletResponse response) {
        Cookie cookie = new Cookie("accessToken", null);
        cookie.setPath("/");
        cookie.setHttpOnly(true);
        cookie.setMaxAge(0);
        response.addCookie(cookie);
        return ResponseEntity.ok(new MessageResponse("Log out successful!"));
    }
}
