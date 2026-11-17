package com.as.simplewallet.service;

import com.as.simplewallet.exception.WalletException;
import com.as.simplewallet.payload.request.RewardRuleRequestDTO;
import com.as.simplewallet.payload.response.RewardRuleResponseDTO;

import java.util.List;

public interface AdminRewardService {

    RewardRuleResponseDTO createRule(RewardRuleRequestDTO requestDTO) throws WalletException;

    List<RewardRuleResponseDTO> getRules();

    RewardRuleResponseDTO getRule(Integer ruleId) throws WalletException;

    RewardRuleResponseDTO updateRule(Integer ruleId, RewardRuleRequestDTO requestDTO) throws WalletException;

    // soft delete: the rule is only switched off
    void deleteRule(Integer ruleId) throws WalletException;
}