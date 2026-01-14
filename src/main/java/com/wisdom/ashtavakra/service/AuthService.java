package com.wisdom.ashtavakra.service;

import com.wisdom.ashtavakra.config.JwtUtils;
import com.wisdom.ashtavakra.dto.AuthRequest;
import com.wisdom.ashtavakra.dto.AuthResponse;
import com.wisdom.ashtavakra.dto.RegisterRequest;
import com.wisdom.ashtavakra.model.User;
import com.wisdom.ashtavakra.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private CustomUserDetailsService userDetailsService;

    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already in use.");
        }

        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        userRepository.save(user);

        return new AuthResponse("✅ Registered successfully!", null, null);
    }

    public AuthResponse login(AuthRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));

        final UserDetails userDetails = userDetailsService.loadUserByUsername(request.getEmail());
        // We need the User entity to get the name and ID
        User user = userRepository.findByEmail(request.getEmail()).orElseThrow();

        final String token = jwtUtils.generateToken(userDetails, user.getId());

        return new AuthResponse(
                "✅ Login successful",
                token,
                new AuthResponse.UserDto(user.getName(), user.getEmail()));
    }
}
