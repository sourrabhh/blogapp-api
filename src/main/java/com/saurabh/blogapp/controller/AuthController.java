package com.saurabh.blogapp.controller;

//region IMPORTS
import com.saurabh.blogapp.dto.AuthResponse;
import com.saurabh.blogapp.dto.LoginDto;
import com.saurabh.blogapp.dto.RefreshTokenRequest;
import com.saurabh.blogapp.dto.RegisterDto;
import com.saurabh.blogapp.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

//endregion

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;

    //region Register
    @PostMapping("/register")
    public AuthResponse register(@RequestBody RegisterDto dto) {
        return authService.register(dto);
    }
    //endregion

    //region login
    @PostMapping("/login")
    public AuthResponse login(@RequestBody LoginDto dto) {
        return authService.login(dto);
    }
    //endregion

    //region refresh
    @PostMapping("/refresh")
    public AuthResponse refresh(@RequestBody RefreshTokenRequest request) {
        return authService.refreshToken(request);
    }
    //endregion
}
