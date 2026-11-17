package com.as.simplewallet.controller;

import com.as.simplewallet.exception.WalletException;
import com.as.simplewallet.payload.response.AvailableCouponResponseDTO;
import com.as.simplewallet.payload.request.ClaimCouponRequestDTO;
import com.as.simplewallet.payload.response.CouponClaimResponseDTO;
import com.as.simplewallet.payload.response.CouponUsageResponseDTO;
import com.as.simplewallet.payload.response.PageResponseDTO;
import com.as.simplewallet.payload.response.WalletResponse;
import com.as.simplewallet.service.UserCouponService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Coupons")
@RestController
@RequestMapping("/coupons")
@RequiredArgsConstructor
@PreAuthorize("hasRole('USER')")
public class CouponController {

    private final UserCouponService userCouponService;

    // a standalone coupon, such as a welcome bonus, that needs no payment
    @Operation(summary = "Claim a standalone coupon")
    @PostMapping("/claim")
    public ResponseEntity<WalletResponse<CouponClaimResponseDTO>> claim(
            Authentication authentication,
            @Valid @RequestBody ClaimCouponRequestDTO requestDTO) throws WalletException {
        CouponClaimResponseDTO claimed = userCouponService.claim(authentication.getName(), requestDTO);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(WalletResponse.successResponse("CPN101", claimed));
    }

    @Operation(summary = "The coupons that are available today")
    @GetMapping("/available")
    public ResponseEntity<WalletResponse<List<AvailableCouponResponseDTO>>> getAvailable() {
        return ResponseEntity.ok(WalletResponse.successResponse("CPN108",
                userCouponService.getAvailableCoupons()));
    }

    @Operation(summary = "My coupon history")
    @GetMapping("/history")
    public ResponseEntity<WalletResponse<PageResponseDTO<CouponUsageResponseDTO>>> getHistory(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) throws WalletException {
        PageResponseDTO<CouponUsageResponseDTO> history =
                userCouponService.getHistory(authentication.getName(), page, size, sortBy, sortDir);
        return ResponseEntity.ok(WalletResponse.successResponse("CPN102", history));
    }
}