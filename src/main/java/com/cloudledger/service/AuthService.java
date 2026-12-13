package com.cloudledger.service;

import com.cloudledger.dto.Dto.AuthResponse;
import com.cloudledger.dto.Dto.LoginRequest;
import com.cloudledger.dto.Dto.RegisterRequest;
import com.cloudledger.entity.User;
import com.cloudledger.exception.ApiException;
import com.cloudledger.repository.UserRepository;
import com.cloudledger.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public AuthService(UserRepository users, PasswordEncoder encoder, JwtService jwt) {
        this.users = users;
        this.encoder = encoder;
        this.jwt = jwt;
    }

    public AuthResponse register(RegisterRequest r) {
        String email = r.email().trim().toLowerCase();
        if (users.existsByEmail(email)) {
            throw new ApiException(HttpStatus.CONFLICT, "This e-mail is already registered.");
        }
        User u = new User();
        u.setFullName(r.fullName().trim());
        u.setEmail(email);
        u.setPassword(encoder.encode(r.password()));
        u.setRole("USER");
        users.save(u);
        return new AuthResponse(jwt.generate(u), u.getFullName(), u.getEmail(), u.getRole());
    }

    public AuthResponse login(LoginRequest r) {
        User u = users.findByEmail(r.email().trim().toLowerCase()).orElse(null);
        if (u == null || !u.isEnabled() || !encoder.matches(r.password(), u.getPassword())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid e-mail or password.");
        }
        return new AuthResponse(jwt.generate(u), u.getFullName(), u.getEmail(), u.getRole());
    }
}
