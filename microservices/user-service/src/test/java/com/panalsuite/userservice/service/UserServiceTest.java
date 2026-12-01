package com.panalsuite.userservice.service;

import com.panalsuite.userservice.dto.LoginRequest;
import com.panalsuite.userservice.dto.UserResponse;
import com.panalsuite.userservice.model.AppUser;
import com.panalsuite.userservice.model.Role;
import com.panalsuite.userservice.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class UserServiceTest {

    private UserRepository userRepository;
    private UserService userService;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        userService = new UserService(userRepository);
    }

    @Test
    void loginReturnsUserWhenPasswordMatches() {
        // Arrange
        AppUser user = new AppUser("camila@panalsuite.test", "Camila", Role.REQUESTER, "Demo1234");
        when(userRepository.findByEmail("camila@panalsuite.test")).thenReturn(Optional.of(user));

        // Act
        UserResponse response = userService.login(new LoginRequest("Camila@PanalSuite.test", "Demo1234"));

        // Assert
        assertEquals("Camila", response.name());
        assertEquals(Role.REQUESTER, response.role());
    }

    @Test
    void loginFailsWithWrongPassword() {
        AppUser user = new AppUser("camila@panalsuite.test", "Camila", Role.REQUESTER, "Demo1234");
        when(userRepository.findByEmail("camila@panalsuite.test")).thenReturn(Optional.of(user));

        assertThrows(ResponseStatusException.class,
                () -> userService.login(new LoginRequest("camila@panalsuite.test", "otra-clave")));
    }
}
