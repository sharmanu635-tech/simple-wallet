package com.as.simplewallet.controller;

import com.as.simplewallet.payload.response.AdminDashboardResponseDTO;
import com.as.simplewallet.payload.response.WalletResponse;
import com.as.simplewallet.service.AdminDashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Admin - dashboard")
@RestController
@RequestMapping("/admin/dashboard")
@RequiredArgsConstructor
public class AdminDashboardController {

    private final AdminDashboardService adminDashboardService;

    @Operation(summary = "Admin dashboard: users, money in the system, today's transactions, pending withdrawals")
    @GetMapping
    @PreAuthorize("hasAuthority('PER_VIEW_DASHBOARD')")
    public ResponseEntity<WalletResponse<AdminDashboardResponseDTO>> getDashboard() {
        return ResponseEntity.ok(WalletResponse.successResponse("ADM105",
                adminDashboardService.getDashboard()));
    }
}