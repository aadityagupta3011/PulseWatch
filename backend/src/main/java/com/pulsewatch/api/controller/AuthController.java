package com.pulsewatch.api.controller;

import com.pulsewatch.api.dto.auth.AuthResponse;
import com.pulsewatch.api.dto.auth.LoginRequest;
import com.pulsewatch.api.dto.auth.LogoutRequest;
import com.pulsewatch.api.dto.auth.RefreshTokenRequest;
import com.pulsewatch.api.dto.auth.RegisterRequest;
import com.pulsewatch.api.dto.auth.UserProfileResponse;
import com.pulsewatch.api.dto.common.ApiResponse;
import com.pulsewatch.api.exception.AuthenticationException;
import com.pulsewatch.api.security.RefreshTokenCookieService;
import com.pulsewatch.api.service.AuthService;
import com.pulsewatch.api.service.AuthService.AuthSession;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/auth")
@Tag(name = "Authentication", description = "Signup, login, refresh-token rotation, logout, and current-user APIs")
public class AuthController {

    private final AuthService authService;
    private final RefreshTokenCookieService refreshTokenCookieService;

    @PostMapping("/register")
    @Operation(summary = "Create a viewer account and issue an authenticated session")
    public ResponseEntity<ApiResponse<AuthResponse>> register(@Valid @RequestBody RegisterRequest request) {
        AuthSession session = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .header(HttpHeaders.SET_COOKIE, refreshTokenCookieService.create(session.refreshToken()).toString())
                .body(ApiResponse.success("User registered", session.response()));
    }

    @PostMapping("/login")
    @Operation(summary = "Authenticate with email and password")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        AuthSession session = authService.authenticate(request);
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, refreshTokenCookieService.create(session.refreshToken()).toString())
                .body(ApiResponse.success("Authenticated", session.response()));
    }

    @PostMapping("/refresh")
    @Operation(summary = "Rotate the refresh token and issue a new JWT access token")
    public ResponseEntity<ApiResponse<AuthResponse>> refresh(
            @RequestBody(required = false) RefreshTokenRequest request,
            HttpServletRequest httpRequest) {
        String refreshToken = resolveRefreshToken(request, httpRequest);
        AuthSession session = authService.refresh(refreshToken);
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, refreshTokenCookieService.create(session.refreshToken()).toString())
                .body(ApiResponse.success("Token refreshed", session.response()));
    }

    @PostMapping("/logout")
    @Operation(summary = "Revoke the active refresh token and clear the refresh cookie")
    public ResponseEntity<ApiResponse<Void>> logout(
            @RequestBody(required = false) LogoutRequest request,
            HttpServletRequest httpRequest) {
        String refreshToken = resolveRefreshToken(
                request == null ? null : new RefreshTokenRequest(request.refreshToken()),
                httpRequest);
        authService.logout(refreshToken);
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, refreshTokenCookieService.clear().toString())
                .body(ApiResponse.success("Logged out", null));
    }

    @GetMapping("/me")
    @Operation(summary = "Return the authenticated user's profile and roles")
    public ApiResponse<UserProfileResponse> me(Authentication authentication) {
        return ApiResponse.success("User profile retrieved", authService.currentUser(authentication.getName()));
    }

    private String resolveRefreshToken(RefreshTokenRequest request, HttpServletRequest httpRequest) {
        if (request != null && request.refreshToken() != null && !request.refreshToken().isBlank()) {
            return request.refreshToken();
        }
        return refreshTokenCookieService.read(httpRequest)
                .orElseThrow(() -> new AuthenticationException("Refresh token is missing"));
    }
}
