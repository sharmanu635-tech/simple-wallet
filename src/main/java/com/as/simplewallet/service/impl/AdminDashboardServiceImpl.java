package com.as.simplewallet.service.impl;

import com.as.simplewallet.enums.UserRoleEnums;
import com.as.simplewallet.enums.WithdrawalStatusEnums;
import com.as.simplewallet.payload.response.AdminDashboardResponseDTO;
import com.as.simplewallet.repository.UserRepository;
import com.as.simplewallet.repository.WalletRepository;
import com.as.simplewallet.repository.WalletTransactionRepository;
import com.as.simplewallet.repository.WithdrawalRequestRepository;
import com.as.simplewallet.service.AdminDashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AdminDashboardServiceImpl implements AdminDashboardService {

    private final UserRepository userRepository;
    private final WalletRepository walletRepository;
    private final WalletTransactionRepository transactionRepository;
    private final WithdrawalRequestRepository withdrawalRepository;

    @Override
    @Transactional(readOnly = true)
    public AdminDashboardResponseDTO getDashboard() {
        LocalDateTime dayStart = LocalDate.now().atStartOfDay();

        // the sum is empty when there are no wallets yet
        BigDecimal totalMoney = walletRepository.sumAllBalances();

        return AdminDashboardResponseDTO.builder()
                .totalUsers(userRepository.countByRole(UserRoleEnums.USER))
                .totalMoneyInSystem(totalMoney == null ? BigDecimal.ZERO.setScale(2) : totalMoney)
                .todayTransactions(transactionRepository
                        .countByCreatedAtGreaterThanEqualAndCreatedAtLessThan(dayStart, dayStart.plusDays(1)))
                .pendingWithdrawals(withdrawalRepository.countByStatus(WithdrawalStatusEnums.PENDING))
                .build();
    }
}