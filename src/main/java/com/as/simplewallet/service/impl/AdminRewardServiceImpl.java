package com.as.simplewallet.service.impl;

import com.as.simplewallet.entity.RewardRuleEntity;
import com.as.simplewallet.exception.WalletException;
import com.as.simplewallet.mapper.RewardMapper;
import com.as.simplewallet.payload.request.RewardRuleRequestDTO;
import com.as.simplewallet.payload.response.RewardRuleResponseDTO;
import com.as.simplewallet.repository.RewardRuleRepository;
import com.as.simplewallet.service.AdminRewardService;
import com.as.simplewallet.util.GenericExceptions;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminRewardServiceImpl implements AdminRewardService {

    private final RewardRuleRepository ruleRepository;
    private final RewardMapper rewardMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public RewardRuleResponseDTO createRule(RewardRuleRequestDTO requestDTO) throws WalletException {
        BigDecimal min = requestDTO.getMinAmount().setScale(2, RoundingMode.HALF_UP);
        BigDecimal max = requestDTO.getMaxAmount().setScale(2, RoundingMode.HALF_UP);
        // 0 is used as the id of a rule that does not exist yet
        validateRule(min, max, requestDTO.getPoints(), requestDTO.getActive(), 0);

        RewardRuleEntity saved = ruleRepository.save(RewardRuleEntity.builder()
                .minAmount(min)
                .maxAmount(max)
                .points(requestDTO.getPoints())
                .active(requestDTO.getActive())
                .build());

        return rewardMapper.toRuleResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RewardRuleResponseDTO> getRules() {
        return rewardMapper.toRuleResponseList(ruleRepository.findAllByOrderByMinAmountAsc());
    }

    @Override
    @Transactional(readOnly = true)
    public RewardRuleResponseDTO getRule(Integer ruleId) throws WalletException {
        return rewardMapper.toRuleResponse(findRule(ruleId));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public RewardRuleResponseDTO updateRule(Integer ruleId, RewardRuleRequestDTO requestDTO)
            throws WalletException {
        RewardRuleEntity rule = findRule(ruleId);

        BigDecimal min = requestDTO.getMinAmount().setScale(2, RoundingMode.HALF_UP);
        BigDecimal max = requestDTO.getMaxAmount().setScale(2, RoundingMode.HALF_UP);
        validateRule(min, max, requestDTO.getPoints(), requestDTO.getActive(), ruleId);

        rule.setMinAmount(min);
        rule.setMaxAmount(max);
        rule.setPoints(requestDTO.getPoints());
        rule.setActive(requestDTO.getActive());

        return rewardMapper.toRuleResponse(ruleRepository.save(rule));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteRule(Integer ruleId) throws WalletException {
        RewardRuleEntity rule = findRule(ruleId);

        rule.setActive(false);
        ruleRepository.save(rule);
    }

    // ---------- helpers ----------

    // RWD002: the minimum is not above the maximum. RWD004: the points are a positive whole
    // number. RWD003: an active range does not share amounts with another active range.
    private void validateRule(BigDecimal min, BigDecimal max, Integer points, Boolean active,
                              Integer excludeId) throws WalletException {
        if (min.compareTo(max) > 0) {
            throw GenericExceptions.rewardRangeMinAboveMax();
        }
        if (points == null || points < 1) {
            throw GenericExceptions.invalidPoints();
        }
        if (Boolean.TRUE.equals(active) && !ruleRepository.findOverlapping(min, max, excludeId).isEmpty()) {
            throw GenericExceptions.rewardRangesOverlap();
        }
    }

    private RewardRuleEntity findRule(Integer ruleId) throws WalletException {
        return ruleRepository.findById(ruleId)
                .orElseThrow(() -> GenericExceptions.rewardRuleNotFound(ruleId));
    }
}