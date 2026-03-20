package com.example.bankcards.service;

import com.example.bankcards.dto.AuthRequest;
import com.example.bankcards.dto.AuthResponse;
import com.example.bankcards.dto.UserResponse;

public interface AuthService {
    UserResponse register(AuthRequest request);
    AuthResponse login(AuthRequest request);
}