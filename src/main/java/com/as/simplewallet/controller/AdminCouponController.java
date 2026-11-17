package com.as.simplewallet.controller;

import com.as.simplewallet.exception.WalletException;
import com.as.simplewallet.payload.request.CouponRequestDTO;
import com.as.simplewallet.payload.response.CouponResponseDTO;
import com.as.simplewallet.payload.response.PageResponseDTO;
import com.as.simplewallet.payload.response.WalletResponse;
import com.as.simplewallet.service.AdminCouponService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Admin - coupons")
@RestController
@RequestMapping("/admin/coupons")
@RequiredArgsConstructor
public class AdminCouponController {

    private final AdminCouponService adminCouponService;

    @Operation(summary = "Create a coupon")
    @PostMapping
    @PreAuthorize("hasAuthority('PER_CREATE_COUPON')")
    public ResponseEntity<WalletResponse<CouponResponseDTO>> createCoupon(
            @Valid @RequestBody CouponRequestDTO requestDTO) throws WalletException {
        CouponResponseDTO coupon = adminCouponService.createCoupon(requestDTO);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(WalletResponse.successResponse("CPN103", coupon));
    }

    @Operation(summary = "List the coupons (optional active filter)")
    @GetMapping
    @PreAuthorize("hasAuthority('PER_VIEW_COUPON')")
    public ResponseEntity<WalletResponse<PageResponseDTO<CouponResponseDTO>>> getCoupons(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @RequestParam(required = false) Boolean active) throws WalletException {
        PageResponseDTO<CouponResponseDTO> coupons =
                adminCouponService.getCoupons(page, size, sortBy, sortDir, active);
        return ResponseEntity.ok(WalletResponse.successResponse("CPN104", coupons));
    }

    @Operation(summary = "View one coupon")
    @GetMapping("/{couponId}")
    @PreAuthorize("hasAuthority('PER_VIEW_COUPON')")
    public ResponseEntity<WalletResponse<CouponResponseDTO>> getCoupon(
            @PathVariable Integer couponId) throws WalletException {
        return ResponseEntity.ok(WalletResponse.successResponse("CPN105", adminCouponService.getCoupon(couponId)));
    }

    @Operation(summary = "Update a coupon (the code never changes)")
    @PutMapping("/{couponId}")
    @PreAuthorize("hasAuthority('PER_UPDATE_COUPON')")
    public ResponseEntity<WalletResponse<CouponResponseDTO>> updateCoupon(
            @PathVariable Integer couponId,
            @Valid @RequestBody CouponRequestDTO requestDTO) throws WalletException {
        CouponResponseDTO coupon = adminCouponService.updateCoupon(couponId, requestDTO);
        return ResponseEntity.ok(WalletResponse.successResponse("CPN106", coupon));
    }

    @Operation(summary = "Deactivate a coupon (it is not deleted)")
    @DeleteMapping("/{couponId}")
    @PreAuthorize("hasAuthority('PER_DEACTIVATE_COUPON')")
    public ResponseEntity<WalletResponse<Void>> deactivateCoupon(@PathVariable Integer couponId)
            throws WalletException {
        adminCouponService.deactivateCoupon(couponId);
        return ResponseEntity.ok(WalletResponse.successResponse("CPN107", null));
    }
}