package com.jwtauthsimple.controller;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import com.jwtauthsimple.dto.UserResponse;
import com.jwtauthsimple.model.User;
import com.jwtauthsimple.repository.UserRepository;
import com.jwtauthsimple.util.JwtUtil;

@RestController
@RequestMapping("/api")
public class ProfileController {
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Autowired
    private UserRepository userRepository;
    
    // PROTECTED ENDPOINT
    @GetMapping("/profile")
    public ResponseEntity<?> getProfile(@RequestHeader(value = "Authorization", required = false) String header) {
        try {
            // Check if header is missing
            if (header == null || header.isEmpty()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body("Authorization header is missing!");
            }
            
            // Check if header starts with "Bearer "
            if (!header.startsWith("Bearer ")) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body("Invalid authorization format!");
            }
            
            String token = header.substring(7);
            
            if (!jwtUtil.validateToken(token)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body("Invalid or expired token!");
            }
            
            String email = jwtUtil.getEmailFromToken(token);
            User user = userRepository.findByEmail(email);
            
            if (user == null) {
                return ResponseEntity.notFound().build();
            }
            
            UserResponse response = new UserResponse(user.getId(), user.getName(), user.getEmail());
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Authentication failed!");
        }
    }
}