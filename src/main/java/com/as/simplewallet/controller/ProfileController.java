package com.as.simplewallet.controller;

import com.as.simplewallet.exception.WalletException;
import com.as.simplewallet.payload.response.ProfileResponseDTO;
import com.as.simplewallet.payload.response.WalletResponse;
import com.as.simplewallet.service.ProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Profile")
@RestController
@RequestMapping("/profile")
@RequiredArgsConstructor
public class ProfileController {

    private final ProfileService profileService;

    @Operation(summary = "My profile, with the reward points")
    @GetMapping
    public ResponseEntity<WalletResponse<ProfileResponseDTO>> getMyProfile(
            Authentication authentication) throws WalletException {
        ProfileResponseDTO profile = profileService.getMyProfile(authentication.getName());
        return ResponseEntity.ok(WalletResponse.successResponse("PRF101", profile));
    }
}