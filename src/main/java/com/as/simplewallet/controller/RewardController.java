package com.as.simplewallet.controller;

import com.as.simplewallet.exception.WalletException;
import com.as.simplewallet.payload.response.PageResponseDTO;
import com.as.simplewallet.payload.response.RewardHistoryResponseDTO;
import com.as.simplewallet.payload.response.RewardSummaryResponseDTO;
import com.as.simplewallet.payload.response.WalletResponse;
import com.as.simplewallet.service.RewardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Rewards")
@RestController
@RequestMapping("/rewards")
@RequiredArgsConstructor
@PreAuthorize("hasRole('USER')")
public class RewardController {

    private final RewardService rewardService;

    //View Reward Points
    @Operation(summary = "My reward points")
    @GetMapping
    public ResponseEntity<WalletResponse<RewardSummaryResponseDTO>> getSummary(
            Authentication authentication) throws WalletException {
        RewardSummaryResponseDTO summary = rewardService.getSummary(authentication.getName());
        return ResponseEntity.ok(WalletResponse.successResponse("RWD101", summary));
    }

    @Operation(summary = "My reward points history")
    @GetMapping("/history")
    public ResponseEntity<WalletResponse<PageResponseDTO<RewardHistoryResponseDTO>>> getHistory(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) throws WalletException {
        PageResponseDTO<RewardHistoryResponseDTO> history =
                rewardService.getHistory(authentication.getName(), page, size, sortBy, sortDir);
        return ResponseEntity.ok(WalletResponse.successResponse("RWD102", history));
    }
}