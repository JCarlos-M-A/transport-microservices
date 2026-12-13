package com.mobility.auth.auth;

import com.mobility.auth.config.JwtTokenProvider;
import com.mobility.auth.user.User;
import com.mobility.auth.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;

    @Value("${jwt.expiration-seconds}")
    private long expirationSeconds;

    public TokenResponseDTO login(LoginRequestDTO request) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(InvalidCredentialsException::new);
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new InvalidCredentialsException();
        }
        return new TokenResponseDTO(tokenProvider.generateToken(user.getUsername()), "Bearer", expirationSeconds);
    }

}

