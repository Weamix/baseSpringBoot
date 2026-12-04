package com.basespringboot.service;

import com.basespringboot.dto.UserDto;
import com.basespringboot.dto.UserResponseDto;
import com.basespringboot.entity.User;
import com.basespringboot.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserServiceImpl userService;

    private UserDto validUserDto() {
        UserDto dto = new UserDto();
        dto.setUsername("theo.duriez");
        dto.setEmail("Theo.Duriez@Company.com");
        dto.setDepartment("IT");
        return dto;
    }

    @Test
    void createUser_shouldNormalizeAndSave_whenValidAndEmailNotUsed() {
        UserDto dto = validUserDto();
        when(userRepository.existsByEmail("theo.duriez@company.com")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User saved = invocation.getArgument(0);
            saved.setId(1L);
            return saved;
        });

        UserResponseDto response = userService.createUser(dto);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("theo.duriez", response.getUsername());
        assertEquals("theo.duriez@company.com", response.getEmail());
        assertEquals("IT", response.getDepartment());
        verify(userRepository).save(any(User.class));
    }

    @Test
    void createUser_shouldThrowConflict_whenEmailAlreadyExists() {
        UserDto dto = validUserDto();
        when(userRepository.existsByEmail("theo.duriez@company.com")).thenReturn(true);

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> userService.createUser(dto)
        );

        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
        verify(userRepository, never()).save(any());
    }

    @Test
    void createUser_shouldThrowBadRequest_whenEmailIsInvalid() {
        UserDto dto = validUserDto();
        dto.setEmail("invalid-email");

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> userService.createUser(dto)
        );

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
        verify(userRepository, never()).save(any());
    }

    @Test
    void getAllUsers_shouldFilterByDepartment_whenDepartmentProvided() {
        User user = new User();
        user.setId(1L);
        user.setUsername("theo.duriez");
        user.setEmail("theo.duriez@company.com");
        user.setDepartment("IT");

        when(userRepository.findByDepartmentIgnoreCase("IT")).thenReturn(List.of(user));

        List<UserResponseDto> result = userService.getAllUsers("  IT  ");

        assertEquals(1, result.size());
        assertEquals("IT", result.get(0).getDepartment());
        verify(userRepository).findByDepartmentIgnoreCase("IT");
        verify(userRepository, never()).findAll();
    }

    @Test
    void getUserById_shouldThrowNotFound_whenUserDoesNotExist() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> userService.getUserById(99L)
        );

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    @Test
    void deleteUser_shouldDelete_whenUserExists() {
        User user = new User();
        user.setId(1L);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        userService.deleteUser(1L);

        verify(userRepository).delete(user);
    }
}