package com.as.simplewallet.controller;

import com.as.simplewallet.exception.WalletException;
import com.as.simplewallet.payload.request.RewardRuleRequestDTO;
import com.as.simplewallet.payload.response.RewardRuleResponseDTO;
import com.as.simplewallet.payload.response.WalletResponse;
import com.as.simplewallet.service.AdminRewardService;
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
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Admin - reward ranges")
@RestController
@RequestMapping("/admin/rewards")
@RequiredArgsConstructor
public class AdminRewardController {

    private final AdminRewardService adminRewardService;

    @Operation(summary = "Create a reward range")
    @PostMapping("/rules")
    @PreAuthorize("hasAuthority('PER_CREATE_REWARD_RULE')")
    public ResponseEntity<WalletResponse<RewardRuleResponseDTO>> createRule(
            @Valid @RequestBody RewardRuleRequestDTO requestDTO) throws WalletException {
        RewardRuleResponseDTO rule = adminRewardService.createRule(requestDTO);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(WalletResponse.successResponse("RWD103", rule));
    }
    //all rewardranges view
    @Operation(summary = "List the reward ranges")
    @GetMapping("/rules")
    @PreAuthorize("hasAuthority('PER_VIEW_REWARD_RULE')")
    public ResponseEntity<WalletResponse<List<RewardRuleResponseDTO>>> getRules() {
        return ResponseEntity.ok(WalletResponse.successResponse("RWD104", adminRewardService.getRules()));
    }
    //one reward ranges view
    @Operation(summary = "View one reward range")
    @GetMapping("/rules/{ruleId}")
    @PreAuthorize("hasAuthority('PER_VIEW_REWARD_RULE')")
    public ResponseEntity<WalletResponse<RewardRuleResponseDTO>> getRule(
            @PathVariable Integer ruleId) throws WalletException {
        return ResponseEntity.ok(WalletResponse.successResponse("RWD105", adminRewardService.getRule(ruleId)));
    }

    @Operation(summary = "Update a reward range")
    @PutMapping("/rules/{ruleId}")
    @PreAuthorize("hasAuthority('PER_UPDATE_REWARD_RULE')")
    public ResponseEntity<WalletResponse<RewardRuleResponseDTO>> updateRule(
            @PathVariable Integer ruleId,
            @Valid @RequestBody RewardRuleRequestDTO requestDTO) throws WalletException {
        RewardRuleResponseDTO rule = adminRewardService.updateRule(ruleId, requestDTO);
        return ResponseEntity.ok(WalletResponse.successResponse("RWD106", rule));
    }
    //soft delete
    @Operation(summary = "Switch off a reward range (it is not deleted)")
    @DeleteMapping("/rules/{ruleId}")
    @PreAuthorize("hasAuthority('PER_DELETE_REWARD_RULE')")
    public ResponseEntity<WalletResponse<Void>> deleteRule(@PathVariable Integer ruleId)
            throws WalletException {
        adminRewardService.deleteRule(ruleId);
        return ResponseEntity.ok(WalletResponse.successResponse("RWD107", null));
    }
}