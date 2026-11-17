package com.as.simplewallet.service.impl;

import com.as.simplewallet.entity.RewardPointHistoryEntity;
import com.as.simplewallet.entity.RewardRuleEntity;
import com.as.simplewallet.entity.WalletEntity;
import com.as.simplewallet.entity.WalletTransactionEntity;
import com.as.simplewallet.repository.RewardPointHistoryRepository;
import com.as.simplewallet.repository.RewardRuleRepository;
import com.as.simplewallet.repository.WalletRepository;
import com.as.simplewallet.service.PointsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PointsServiceImpl implements PointsService {

    private final WalletRepository walletRepository;
    private final RewardRuleRepository ruleRepository;
    private final RewardPointHistoryRepository historyRepository;

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void earnForTransfer(WalletEntity wallet, WalletTransactionEntity transaction, BigDecimal amount) {
        List<RewardRuleEntity> rules = ruleRepository.findMatching(amount);
        if (rules.isEmpty()) {
            return;
        }
        addPoints(wallet, transaction, rules.get(0).getPoints(),
                "Points for sending Rs. " + amount.toPlainString());
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void addPoints(WalletEntity wallet, WalletTransactionEntity transaction, int points,
                          String reason) {
        if (points <= 0) {
            return;
        }

        int updated = (wallet.getRewardPoints() == null ? 0 : wallet.getRewardPoints()) + points;
        wallet.setRewardPoints(updated);
        walletRepository.save(wallet);

        historyRepository.save(RewardPointHistoryEntity.builder()
                .wallet(wallet)
                .transaction(transaction)
                .points(points)
                .balanceAfter(updated)
                .reason(reason)
                .build());
    }
}