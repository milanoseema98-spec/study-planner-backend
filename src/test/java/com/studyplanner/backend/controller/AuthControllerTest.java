package com.studyplanner.backend.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.studyplanner.backend.dto.LoginRequest;
import com.studyplanner.backend.dto.RegisterRequest;
import com.studyplanner.backend.model.User;
import com.studyplanner.backend.repository.userRepository;
import com.studyplanner.backend.security.JwtUtil;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private userRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private AuthController authController;

    @Test
    void registerFailsWhenEmailAlreadyExists() {
        RegisterRequest request = new RegisterRequest();
        request.setFullName("Milano");
        request.setEmail("milano@gmail.com");
        request.setPassword("123456");

        when(userRepository.existsByEmail("milano@gmail.com")).thenReturn(true);

        ResponseEntity<Map<String, String>> response = authController.register(request);

        assertEquals(409, response.getStatusCode().value());
        assertEquals("Email already registered", response.getBody().get("message"));
    }

    @Test
    void loginFailsWithWrongPassword() {
        User user = new User();
        user.setEmail("milano@gmail.com");
        user.setPassword("encoded-password");

        LoginRequest request = new LoginRequest();
        request.setEmail("milano@gmail.com");
        request.setPassword("wrong");

        when(userRepository.findByEmail("milano@gmail.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(false);

        ResponseEntity<Map<String, String>> response = authController.login(request);

        assertEquals(401, response.getStatusCode().value());
    }

    @Test
    void loginReturnsTokenWithCorrectPassword() {
        User user = new User();
        user.setFullName("Milano");
        user.setEmail("milano@gmail.com");
        user.setPassword("encoded-password");

        LoginRequest request = new LoginRequest();
        request.setEmail("milano@gmail.com");
        request.setPassword("123456");

        when(userRepository.findByEmail("milano@gmail.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("123456", "encoded-password")).thenReturn(true);
        when(jwtUtil.generateToken("milano@gmail.com")).thenReturn("fake-token");

        ResponseEntity<Map<String, String>> response = authController.login(request);

        assertEquals(200, response.getStatusCode().value());
        assertEquals("fake-token", response.getBody().get("token"));
    }
}