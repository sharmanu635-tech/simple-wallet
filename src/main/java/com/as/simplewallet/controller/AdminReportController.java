package com.as.simplewallet.controller;

import com.as.simplewallet.exception.WalletException;
import com.as.simplewallet.payload.response.DailyReportResponseDTO;
import com.as.simplewallet.payload.response.PointsReportResponseDTO;
import com.as.simplewallet.payload.response.WalletResponse;
import com.as.simplewallet.service.AdminReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@Tag(name = "Admin - reports")
@RestController
@RequestMapping("/admin/reports")
@RequiredArgsConstructor
public class AdminReportController {

    private final AdminReportService adminReportService;

    // from and to are optional: no dates means today, and the range is at most 31 days
    @Operation(summary = "Daily transactions report")
    @GetMapping("/daily-transactions")
    @PreAuthorize("hasAuthority('PER_VIEW_REPORT')")
    public ResponseEntity<WalletResponse<DailyReportResponseDTO>> getDailyTransactions(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to)
            throws WalletException {
        return ResponseEntity.ok(WalletResponse.successResponse("RPT101",
                adminReportService.getDailyTransactions(from, to)));
    }

    @Operation(summary = "Fee income report")
    @GetMapping("/fee-income")
    @PreAuthorize("hasAuthority('PER_VIEW_REPORT')")
    public ResponseEntity<WalletResponse<DailyReportResponseDTO>> getFeeIncome(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to)
            throws WalletException {
        return ResponseEntity.ok(WalletResponse.successResponse("RPT102",
                adminReportService.getFeeIncome(from, to)));
    }

    @Operation(summary = "Reward points report")
    @GetMapping("/reward-points")
    @PreAuthorize("hasAuthority('PER_VIEW_REPORT')")
    public ResponseEntity<WalletResponse<PointsReportResponseDTO>> getPointsGiven(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to)
            throws WalletException {
        return ResponseEntity.ok(WalletResponse.successResponse("RPT103",
                adminReportService.getPointsGiven(from, to)));
    }
}