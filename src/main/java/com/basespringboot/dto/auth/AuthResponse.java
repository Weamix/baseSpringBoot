package com.basespringboot.dto.auth;

import com.basespringboot.dto.UserResponseDto;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class AuthResponse {
    private String token;
    private String type;
    private UserResponseDto user;
}