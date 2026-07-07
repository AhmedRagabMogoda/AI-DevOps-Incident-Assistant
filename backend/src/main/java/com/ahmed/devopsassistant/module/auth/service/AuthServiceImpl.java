package com.ahmed.devopsassistant.module.auth.service;

import com.ahmed.devopsassistant.common.exception.EmailAlreadyExistsException;
import com.ahmed.devopsassistant.common.exception.InvalidCredentialsException;
import com.ahmed.devopsassistant.common.exception.InvalidTokenException;
import com.ahmed.devopsassistant.module.auth.dto.AuthResponse;
import com.ahmed.devopsassistant.module.auth.dto.LoginRequest;
import com.ahmed.devopsassistant.module.auth.dto.RefreshTokenRequest;
import com.ahmed.devopsassistant.module.auth.dto.RegisterRequest;
import com.ahmed.devopsassistant.module.auth.dto.UserSummaryResponse;
import com.ahmed.devopsassistant.module.user.entity.Role;
import com.ahmed.devopsassistant.module.user.entity.User;
import com.ahmed.devopsassistant.module.user.repository.UserRepository;
import com.ahmed.devopsassistant.security.jwt.JwtTokenProvider;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new EmailAlreadyExistsException(request.email());
        }

        // Self-registration is always DEVOPS_ENGINEER. ADMIN accounts are
        // provisioned separately (e.g. by an existing admin) — a public
        // endpoint should never be able to mint its own admin.
        User user = User.builder()
                .email(request.email())
                .passwordHash(passwordEncoder.encode(request.password()))
                .fullName(request.fullName())
                .role(Role.DEVOPS_ENGINEER)
                .enabled(true)
                .build();

        User saved = userRepository.save(user);
        return issueTokens(saved);
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.email(), request.password()));
        } catch (BadCredentialsException | DisabledException ex) {
            throw new InvalidCredentialsException();
        }

        User user = userRepository.findByEmail(request.email())
                .orElseThrow(InvalidCredentialsException::new);

        return issueTokens(user);
    }

    @Override
    public AuthResponse refresh(RefreshTokenRequest request) {
        Claims claims = jwtTokenProvider.parseClaims(request.refreshToken());

        if (claims == null || !jwtTokenProvider.isRefreshToken(claims)) {
            throw new InvalidTokenException("Refresh token is invalid or expired");
        }

        User user = userRepository.findByEmail(jwtTokenProvider.getEmail(claims))
                .orElseThrow(() -> new InvalidTokenException("User for this token no longer exists"));

        if (!user.isEnabled()) {
            throw new InvalidTokenException("User account is disabled");
        }

        // Refresh token rotation: every refresh issues a brand new refresh
        // token as well, reducing the window a stolen refresh token is useful for.
        return issueTokens(user);
    }

    private AuthResponse issueTokens(User user) {
        String accessToken = jwtTokenProvider.generateAccessToken(user);
        String refreshToken = jwtTokenProvider.generateRefreshToken(user);
        return AuthResponse.of(
                accessToken,
                refreshToken,
                jwtTokenProvider.getAccessTokenExpirationSeconds(),
                UserSummaryResponse.from(user));
    }
}
