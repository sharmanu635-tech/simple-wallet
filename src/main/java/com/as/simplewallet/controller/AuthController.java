package com.as.simplewallet.controller;

import com.as.simplewallet.exception.WalletException;
import com.as.simplewallet.payload.request.*;
import com.as.simplewallet.payload.response.LoginResponseDTO;
import com.as.simplewallet.payload.response.TokenResponseDTO;
import com.as.simplewallet.payload.response.UserResponseDTO;
import com.as.simplewallet.payload.response.WalletResponse;
import com.as.simplewallet.service.AuthService;
import com.as.simplewallet.service.PasswordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@Tag(name = "Authentication")
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private static final String BEARER_PREFIX = "Bearer ";

    private final AuthService authService;
    private final PasswordService passwordService;

    // ---------- register and login ----------

    @Operation(summary = "Register. A temporary password and a first login token are emailed")
    @PostMapping("/register")
    public ResponseEntity<WalletResponse<UserResponseDTO>> register(
            @Valid @RequestBody RegisterRequestDTO requestDTO) throws WalletException {
        UserResponseDTO created = authService.register(requestDTO);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(WalletResponse.successResponse("USR101", created));
    }

    @Operation(summary = "Login. On the first login no tokens are given, only passwordChangeRequired = true")
    @PostMapping("/login")
    public ResponseEntity<WalletResponse<LoginResponseDTO>> login(
            @Valid @RequestBody LoginRequestDTO requestDTO,
            HttpServletRequest request) throws WalletException {
        // when the app does not send a device id or name, the browser or app name is used
        String userAgent = request.getHeader("User-Agent");
        if (requestDTO.getDeviceId() == null || requestDTO.getDeviceId().isBlank()) {
            requestDTO.setDeviceId(userAgent);
        }
        if (requestDTO.getDeviceName() == null || requestDTO.getDeviceName().isBlank()) {
            requestDTO.setDeviceName(userAgent);
        }

        LoginResponseDTO response = authService.login(requestDTO);
        String code = response.isPasswordChangeRequired() ? "AUT105" : "AUT101";
        return ResponseEntity.ok(WalletResponse.successResponse(code, response));
    }

    @Operation(summary = "First login: the token from the email and a new password")
    @PostMapping("/first-login/change-password")
    public ResponseEntity<WalletResponse<Void>> firstLoginChangePassword(
            @Valid @RequestBody FirstLoginChangePasswordRequestDTO requestDTO) throws WalletException {
        passwordService.firstLoginChangePassword(requestDTO);
        return ResponseEntity.ok(WalletResponse.successResponse("AUT104", null));
    }

    // ---------- refresh and logout ----------

    @Operation(summary = "Get a new access token and a new refresh token")
    @PostMapping("/refresh")
    public ResponseEntity<WalletResponse<LoginResponseDTO>> refresh(
            @Valid @RequestBody RefreshTokenRequestDTO requestDTO) throws WalletException {
        LoginResponseDTO response = authService.refresh(requestDTO);
        return ResponseEntity.ok(WalletResponse.successResponse("AUT102", response));
    }

    @Operation(summary = "Logout (needs the access token and the refresh token)")
    @PostMapping("/logout")
    public ResponseEntity<WalletResponse<Void>> logout(
            Authentication authentication,
            @RequestHeader("Authorization") String authHeader,
            @Valid @RequestBody RefreshTokenRequestDTO requestDTO) throws WalletException {
        String accessToken = authHeader.startsWith(BEARER_PREFIX)
                ? authHeader.substring(BEARER_PREFIX.length())
                : authHeader;
        authService.logout(authentication.getName(), accessToken, requestDTO);
        return ResponseEntity.ok(WalletResponse.successResponse("AUT103", null));
    }

    // ---------- forgot password (the user is not logged in) ----------

    @Operation(summary = "Forgot password, step 1: email or mobile number, then an OTP is sent")
    @PostMapping("/forgot-password")
    public ResponseEntity<WalletResponse<Void>> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequestDTO requestDTO) throws WalletException {
        passwordService.forgotPassword(requestDTO);
        return ResponseEntity.ok(WalletResponse.successResponse("OTP103", null));
    }

    @Operation(summary = "Forgot password, step 2: the OTP, then the UUID token comes back")
    @PostMapping("/forgot-password/verify-otp")
    public ResponseEntity<WalletResponse<TokenResponseDTO>> verifyForgotPasswordOtp(
            @Valid @RequestBody VerifyOtpRequestDTO requestDTO) throws WalletException {
        TokenResponseDTO token = passwordService.verifyForgotPasswordOtp(requestDTO);
        return ResponseEntity.ok(WalletResponse.successResponse("OTP102", token));
    }

    @Operation(summary = "Forgot password, step 3: the token and the new password")
    @PostMapping("/forgot-password/reset")
    public ResponseEntity<WalletResponse<Void>> resetPassword(
            @Valid @RequestBody ResetPasswordRequestDTO requestDTO) throws WalletException {
        passwordService.resetPassword(requestDTO);
        return ResponseEntity.ok(WalletResponse.successResponse("PWD101", null));
    }

    // ---------- change password (the user is logged in) ----------

    @Operation(summary = "Change password, step 1: an OTP is sent to the email of the logged-in user")
    @PostMapping("/change-password/request-otp")
    public ResponseEntity<WalletResponse<Void>> requestChangePasswordOtp(
            Authentication authentication) throws WalletException {
        passwordService.requestChangePasswordOtp(authentication.getName());
        return ResponseEntity.ok(WalletResponse.successResponse("OTP101", null));
    }

    @Operation(summary = "Change password, step 2: the OTP, then the UUID token comes back")
    @PostMapping("/change-password/verify-otp")
    public ResponseEntity<WalletResponse<TokenResponseDTO>> verifyChangePasswordOtp(
            Authentication authentication,
            @Valid @RequestBody ChangePasswordOtpRequestDTO requestDTO) throws WalletException {
        TokenResponseDTO token = passwordService.verifyChangePasswordOtp(authentication.getName(), requestDTO);
        return ResponseEntity.ok(WalletResponse.successResponse("OTP102", token));
    }

    @Operation(summary = "Change password, step 3: the token, the current password and the new password")
    @PostMapping("/change-password")
    public ResponseEntity<WalletResponse<Void>> changePassword(
            Authentication authentication,
            @Valid @RequestBody ChangePasswordRequestDTO requestDTO) throws WalletException {
        passwordService.changePassword(authentication.getName(), requestDTO);
        return ResponseEntity.ok(WalletResponse.successResponse("PWD102", null));
    }
}