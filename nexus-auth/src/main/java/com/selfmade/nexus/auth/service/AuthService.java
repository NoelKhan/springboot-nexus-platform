package com.selfmade.nexus.auth.service;

import com.selfmade.nexus.auth.dto.*;
import com.selfmade.nexus.auth.entity.Role;
import com.selfmade.nexus.auth.entity.User;
import com.selfmade.nexus.auth.repository.UserRepository;
import com.selfmade.nexus.auth.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class AuthService {

    private static final String REFRESH_KEY_PREFIX = "token:refresh:";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final StringRedisTemplate redisTemplate;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new IllegalArgumentException("Username already taken");
        }
        if (userRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("Email already registered");
        }

        User user = new User();
        user.setUsername(request.username());
        user.setEmail(request.email());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setDisplayName(request.displayName());
        user.setRoles(new HashSet<>(Set.of(Role.USER)));
        user = userRepository.save(user);

        return buildAuthResponse(user);
    }

    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.usernameOrEmail())
                .or(() -> userRepository.findByEmail(request.usernameOrEmail()))
                .orElseThrow(() -> new UsernameNotFoundException("Invalid credentials"));

        if (!user.isEnabled()) {
            throw new BadCredentialsException("Account disabled");
        }

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new BadCredentialsException("Invalid credentials");
        }

        return buildAuthResponse(user);
    }

    public AuthResponse refresh(String refreshToken) {
        if (!jwtTokenProvider.isValid(refreshToken)) {
            throw new BadCredentialsException("Invalid or expired refresh token");
        }

        String username = jwtTokenProvider.getSubject(refreshToken);

        // Verify the refresh token is still stored (not revoked)
        Boolean exists = redisTemplate.hasKey(REFRESH_KEY_PREFIX + username + ":" + refreshToken);
        if (!Boolean.TRUE.equals(exists)) {
            throw new BadCredentialsException("Refresh token revoked");
        }

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        // Rotate: revoke old, issue new
        redisTemplate.delete(REFRESH_KEY_PREFIX + username + ":" + refreshToken);
        return buildAuthResponse(user);
    }

    public void logout(String accessToken, String username) {
        // Blacklist the access token until it expires (1h TTL)
        redisTemplate.opsForValue().set(
                "token:blacklist:" + accessToken,
                "1",
                Duration.ofMillis(jwtTokenProvider.getAccessTokenMs()));

        // Revoke all refresh tokens for this user
        redisTemplate.delete(redisTemplate.keys(REFRESH_KEY_PREFIX + username + ":*"));
    }

    private AuthResponse buildAuthResponse(User user) {
        Map<String, Object> claims = Map.of(
                "roles", user.getRoles().stream().map(Role::name).toList(),
                "email", user.getEmail()
        );

        String accessToken = jwtTokenProvider.generateAccessToken(user.getUsername(), claims);
        String refreshToken = jwtTokenProvider.generateRefreshToken(user.getUsername());

        // Store refresh token in Redis (7d TTL) — enables server-side revocation
        redisTemplate.opsForValue().set(
                REFRESH_KEY_PREFIX + user.getUsername() + ":" + refreshToken,
                "1",
                Duration.ofDays(7));

        var userInfo = new AuthResponse.UserInfo(
                user.getId().toString(),
                user.getUsername(),
                user.getEmail(),
                user.getDisplayName()
        );

        return new AuthResponse(
                accessToken,
                refreshToken,
                "Bearer",
                jwtTokenProvider.getAccessTokenMs() / 1000,
                userInfo
        );
    }
}
