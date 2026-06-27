package com.trading.trackingSignalApp.controller;

import com.trading.trackingSignalApp.entity.User;
import com.trading.trackingSignalApp.repository.UserRepository;
import com.trading.trackingSignalApp.security.UserDetailsImpl;
import com.trading.trackingSignalApp.security.jwt.JwtUtils;
import com.trading.trackingSignalApp.security.request.LoginRequest;
import com.trading.trackingSignalApp.security.request.SignupRequest;
import com.trading.trackingSignalApp.security.response.LoginResponse;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@Slf4j
public class AuthController {


    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private UserRepository userRepository;

    @PostMapping("/signin")
    public ResponseEntity<?> signin(@Valid @RequestBody LoginRequest loginRequest) {

        Authentication authentication;

        try {

            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getEmail(),
                            loginRequest.getPassword()
                    )
            );
        } catch (AuthenticationException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("message", "Invalid email or password");
            error.put("status", false);
            return new ResponseEntity<>(error, HttpStatus.UNAUTHORIZED);
        }


        SecurityContextHolder.getContext().setAuthentication(authentication);


        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        String jwtToken = jwtUtils.generateTokenFromUsername(userDetails);

        log.info("User logged in: {}", userDetails.getEmail());


        LoginResponse response = new LoginResponse(
                userDetails.getId(),
                userDetails.getName(),
                userDetails.getEmail(),
                jwtToken
        );

        return new ResponseEntity<>(response, HttpStatus.OK);
    }


    @PostMapping("/signup")
    public ResponseEntity<?> signup(@Valid @RequestBody SignupRequest signupRequest) {


        if (userRepository.existsByEmail(signupRequest.getEmail())) {
            Map<String, Object> error = new HashMap<>();
            error.put("message", "Email is already registered!");
            error.put("status", false);
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        }


        User user = new User();
        user.setName(signupRequest.getName());
        user.setEmail(signupRequest.getEmail());
        user.setPassword(passwordEncoder.encode(signupRequest.getPassword()));

        userRepository.save(user);

        log.info("New user registered: {}", user.getEmail());

        Map<String, Object> response = new HashMap<>();
        response.put("message", "User registered successfully!");
        response.put("status", true);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }


    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser(Authentication authentication) {

        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();

        LoginResponse response = new LoginResponse(
                userDetails.getId(),
                userDetails.getName(),
                userDetails.getEmail()
        );

        return new ResponseEntity<>(response, HttpStatus.OK);
    }


    @PostMapping("/logout")
    public ResponseEntity<String> logout() {
        return ResponseEntity.ok("Logout successful");
    }



}
