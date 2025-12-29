package com.saurabh.blogapp.interfaces;

import com.saurabh.blogapp.dto.AuthResponse;
import com.saurabh.blogapp.dto.LoginDto;
import com.saurabh.blogapp.dto.RefreshTokenRequest;
import com.saurabh.blogapp.dto.RegisterDto;

public interface IAuthService {
    AuthResponse register(RegisterDto dto);
    AuthResponse login(LoginDto dto);
    AuthResponse refreshToken(RefreshTokenRequest request);
}
