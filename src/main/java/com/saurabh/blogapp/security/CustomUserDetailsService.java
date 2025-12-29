package com.saurabh.blogapp.security;

import com.saurabh.blogapp.entity.Role;
import com.saurabh.blogapp.entity.User;
import com.saurabh.blogapp.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email)
                .orElseThrow( () -> new UsernameNotFoundException("User Not Found"));

        return new CustomUserDetails(user);
//        return org.springframework.security.core.userdetails.User
//                .withUsername(user.getEmail())
//                .password(user.getPassword())
//                .authorities(
//                        user.getRoles()
//                                .stream()
//                                .map(Role::getName)
//                                .toArray(String[]::new)
//                )
//                .build();
    }
}
