package com.example.jobproject.service;

import com.example.jobproject.entity.User;
import com.example.jobproject.entity.Role;  // ✅ Add this import
import com.example.jobproject.repository.UserRepository;
import com.example.jobproject.service.impl.CustomUserDetailsService;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

class CustomUserDetailsServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CustomUserDetailsService customUserDetailsService;

    @Test
    void testLoadUserSuccess() {
        User user = new User();
        user.setEmail("test@gmail.com");
        user.setPassword("encoded");
        user.setRole(Role.EMPLOYER);   // ✅ Correct enum assignment

        when(userRepository.findByEmail("test@gmail.com"))
                .thenReturn(Optional.of(user));

        UserDetails userDetails =
                customUserDetailsService.loadUserByUsername("test@gmail.com");

        assertEquals("test@gmail.com", userDetails.getUsername());
        assertEquals("encoded", userDetails.getPassword());
    }

    @Test
    void testUserNotFound() {
        when(userRepository.findByEmail("no@gmail.com"))
                .thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class, () -> {
            customUserDetailsService.loadUserByUsername("no@gmail.com");
        });
    }
}
