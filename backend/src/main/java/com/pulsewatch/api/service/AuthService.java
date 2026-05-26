package com.pulsewatch.api.service;

import com.pulsewatch.api.dto.auth.AuthResponse;
import com.pulsewatch.api.dto.auth.LoginRequest;
import com.pulsewatch.api.dto.auth.RegisterRequest;
import com.pulsewatch.api.dto.auth.UserProfileResponse;
import com.pulsewatch.api.entity.Role;
import com.pulsewatch.api.entity.User;
import com.pulsewatch.api.exception.ConflictException;
import com.pulsewatch.api.exception.ResourceNotFoundException;
import com.pulsewatch.api.repository.RoleRepository;
import com.pulsewatch.api.repository.UserRepository;
import com.pulsewatch.api.security.JwtProperties;
import com.pulsewatch.api.security.JwtTokenProvider;
import com.pulsewatch.api.security.RoleName;
import java.util.Comparator;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider tokenProvider;
    private final RefreshTokenService refreshTokenService;
    private final JwtProperties jwtProperties;

    @Transactional
    public AuthSession register(RegisterRequest request) {
        if (userRepository.existsByEmailIgnoreCase(request.email())) {
            throw new ConflictException("Email is already registered");
        }

        Role defaultRole = roleRepository.findByName(RoleName.VIEWER)
                .orElseThrow(() -> new ResourceNotFoundException("Requested role is unavailable"));

        User user = new User();
        user.setEmail(request.email().toLowerCase());
        user.setFullName(request.fullName());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.getRoles().add(defaultRole);
        userRepository.save(user);

        log.info("Registered new PulseWatch user {}", user.getEmail());
        return authenticate(new LoginRequest(request.email(), request.password()));
    }

    public AuthSession authenticate(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password()));
        String token = tokenProvider.generateToken(authentication);

        User user = userRepository.findByEmailIgnoreCase(request.email())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        String refreshToken = refreshTokenService.rotateFor(user);

        return new AuthSession(toAuthResponse(user, token), refreshToken);
    }

    @Transactional
    public AuthSession refresh(String refreshToken) {
        User user = refreshTokenService.consumeAndRotate(refreshToken);
        String rotatedRefreshToken = refreshTokenService.rotateFor(user);
        String accessToken = tokenProvider.generateToken(
                user.getEmail(),
                user.getRoles().stream().map(role -> new SimpleGrantedAuthority(role.getName())).toList());
        return new AuthSession(toAuthResponse(user, accessToken), rotatedRefreshToken);
    }

    @Transactional
    public void logout(String refreshToken) {
        refreshTokenService.revoke(refreshToken);
    }

    @Transactional(readOnly = true)
    public UserProfileResponse currentUser(String email) {
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return new UserProfileResponse(user.getEmail(), user.getFullName(), roles(user));
    }

    private AuthResponse toAuthResponse(User user, String accessToken) {
        return new AuthResponse(
                "Bearer",
                accessToken,
                jwtProperties.accessTokenExpirationMinutes() * 60,
                user.getEmail(),
                user.getFullName(),
                roles(user));
    }

    private List<String> roles(User user) {
        return user.getRoles().stream()
                .map(Role::getName)
                .sorted(Comparator.naturalOrder())
                .toList();
    }

    public record AuthSession(AuthResponse response, String refreshToken) {
    }
}
