package com.example.jobproject.service.impl;

import com.example.jobproject.config.JwtService;
import com.example.jobproject.entity.User;
import com.example.jobproject.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private UserServiceImpl userService;

    @Test
    void testRegisterUser() {
        User user = new User();
        user.setUsername("john");
        user.setPassword("123");

        when(passwordEncoder.encode("123")).thenReturn("ENCODED");
        when(userRepository.save(user)).thenReturn(user);

        User savedUser = userService.registerUser(user);

        assertEquals("ENCODED", savedUser.getPassword());
    }

    @Test
    void testLoginSuccess() {
        User user = new User();
        user.setUsername("john");
        user.setPassword("ENCODED");

        when(userRepository.findByUsername("john")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("123", "ENCODED")).thenReturn(true);
        when(jwtService.generateToken("john")).thenReturn("JWT-TOKEN");

        String token = userService.login("john", "123");
        assertEquals("JWT-TOKEN", token);
    }

    @Test
    void testLoginFail() {
        when(userRepository.findByUsername(anyString())).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> {
            userService.login("john", "wrong");
        });
    }

}

