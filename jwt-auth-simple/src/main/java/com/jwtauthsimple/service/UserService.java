package com.jwtauthsimple.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.jwtauthsimple.dto.*;
import com.jwtauthsimple.model.User;
import com.jwtauthsimple.repository.UserRepository;
import com.jwtauthsimple.util.JwtUtil;

@Service
public class UserService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    private BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    
    // REGISTER - Returns UserResponse (consistent!)
    public UserResponse registerUser(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already registered!");
        }
        
        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(encoder.encode(request.getPassword()));
        
        User savedUser = userRepository.save(user);
        
        return new UserResponse(savedUser.getId(), savedUser.getName(), savedUser.getEmail());
    }
    
    // LOGIN - Returns LoginResponse (with token!)
    public LoginResponse loginUser(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail());
        
        if (user == null) {
            throw new RuntimeException("Invalid email or password!");
        }
        
        if (!encoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid email or password!");
        }
        
        // Generate JWT token
        String token = jwtUtil.generateToken(user.getEmail());
        
        // Create user response
        UserResponse userResponse = new UserResponse(user.getId(), user.getName(), user.getEmail());
        
        // Return token + user data
        return new LoginResponse(token, userResponse, "Login successful!");
    }
}