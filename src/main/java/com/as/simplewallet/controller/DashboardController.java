package com.as.simplewallet.controller;

import com.as.simplewallet.exception.WalletException;
import com.as.simplewallet.payload.response.DashboardResponseDTO;
import com.as.simplewallet.payload.response.WalletResponse;
import com.as.simplewallet.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Dashboard")
@RestController
@RequestMapping("/dashboard")
@RequiredArgsConstructor
@PreAuthorize("hasRole('USER')")
public class DashboardController {

    private final DashboardService dashboardService;

    @Operation(summary = "My dashboard: balance, reward points, latest 5 transactions and coupons")
    @GetMapping
    public ResponseEntity<WalletResponse<DashboardResponseDTO>> getDashboard(
            Authentication authentication) throws WalletException {
        DashboardResponseDTO dashboard = dashboardService.getDashboard(authentication.getName());
        return ResponseEntity.ok(WalletResponse.successResponse("DSH101", dashboard));
    }
}