package com.saurabh.blogapp.service;

//region IMPORTS
import com.saurabh.blogapp.dto.AuthResponse;
import com.saurabh.blogapp.dto.LoginDto;
import com.saurabh.blogapp.dto.RefreshTokenRequest;
import com.saurabh.blogapp.dto.RegisterDto;
import com.saurabh.blogapp.entity.Role;
import com.saurabh.blogapp.entity.User;
import com.saurabh.blogapp.exception.UnauthorizedActionException;
import com.saurabh.blogapp.interfaces.IAuthService;
import com.saurabh.blogapp.repository.RoleRepository;
import com.saurabh.blogapp.repository.UserRepository;
import com.saurabh.blogapp.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

//endregion

@Service
@RequiredArgsConstructor
public class AuthService implements IAuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder encoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;

    //region REGISTER NEW USER
    @Override
    public AuthResponse register(RegisterDto dto) {
        if(userRepository.existsByEmail(dto.getEmail())){
            throw new RuntimeException("Email already exists");
        }

        User newUser = new User();
        newUser.setName(dto.getName());
        newUser.setEmail(dto.getEmail());
        newUser.setPassword(encoder.encode(dto.getPassword()));

        // Assign ROLE_USER by default
        Role userRole = roleRepository.findByName("USER")
                .orElseThrow(() -> new RuntimeException("USER Role is missing"));
        newUser.getRoles().add(userRole);

        userRepository.save(newUser);

        UserDetails userDetails = loadUserDetails(newUser);

        String accessToken = jwtTokenProvider.generateAccessToken(userDetails);
        String refreshToken = jwtTokenProvider.generateRefreshToken(userDetails);

        return new AuthResponse(accessToken, refreshToken);
    }
    //endregion

    //region LOGIN USER
    @Override
    public AuthResponse login(LoginDto dto) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(dto.getEmail(), dto.getPassword())
        );

        User foundUser = userRepository.findByEmail(dto.getEmail())
                .orElseThrow(() -> new RuntimeException("Invalid email or password"));

        UserDetails userDetails = loadUserDetails(foundUser);

        String accessToken = jwtTokenProvider.generateAccessToken(userDetails);
        String refreshToken = jwtTokenProvider.generateRefreshToken(userDetails);

        return new AuthResponse(accessToken, refreshToken);
    }
    //endregion

    //region REFRESH ACCESS TOKEN
    @Override
    public AuthResponse refreshToken(RefreshTokenRequest request) {
        String refreshToken = request.getRefreshToken();

        if (!jwtTokenProvider.validateToken(refreshToken)) {
            throw new UnauthorizedActionException("Invalid refresh token");
        }

        String email = jwtTokenProvider.getUsername(refreshToken);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        UserDetails userDetails = loadUserDetails(user);

        String newAccessToken = jwtTokenProvider.generateAccessToken(userDetails);

        return new AuthResponse(newAccessToken, refreshToken);
    }
    //endregion

    //region loadUserDetails - Helper method
    private UserDetails loadUserDetails(User user) {
        return org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                .password(user.getPassword())
                .authorities(
                        user.getRoles()
                                .stream()
                                .map(Role::getName)
                                .toArray(String[]::new)
                )
                .build();
    }
    //endregion
}
