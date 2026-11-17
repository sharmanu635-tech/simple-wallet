package com.as.simplewallet.service.impl;

import com.as.simplewallet.entity.WithdrawalRequestEntity;
import com.as.simplewallet.enums.WithdrawalStatusEnums;
import com.as.simplewallet.exception.WalletException;
import com.as.simplewallet.mapper.WithdrawalMapper;
import com.as.simplewallet.payload.response.AdminWithdrawalResponseDTO;
import com.as.simplewallet.payload.response.PageResponseDTO;
import com.as.simplewallet.payload.request.RejectWithdrawalRequestDTO;
import com.as.simplewallet.repository.WithdrawalRequestRepository;
import com.as.simplewallet.service.AdminWithdrawalService;
import com.as.simplewallet.util.GenericExceptions;
import com.as.simplewallet.util.PageUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class AdminWithdrawalServiceImpl implements AdminWithdrawalService {

    private static final Map<String, String> SORTABLE_FIELDS = Map.of(
            "createdAt", "createdAt",
            "amount", "amount"
    );

    private final WithdrawalRequestRepository withdrawalRepository;
    private final WithdrawalProcessor withdrawalProcessor;
    private final WithdrawalMapper withdrawalMapper;

    @Override
    @Transactional(readOnly = true)
    public PageResponseDTO<AdminWithdrawalResponseDTO> getWithdrawals(
            int page, int size, String sortBy, String sortDir, WithdrawalStatusEnums status)
            throws WalletException {
        Pageable pageable = PageUtil.pageable(page, size, sortBy, sortDir, SORTABLE_FIELDS, "withdrawalId");

        Page<WithdrawalRequestEntity> result = status == null
                ? withdrawalRepository.findAll(pageable)
                : withdrawalRepository.findByStatus(status, pageable);

        return PageUtil.toResponse(result, withdrawalMapper.toAdminResponseList(result.getContent()), sortBy);
    }

    @Override
    @Transactional(readOnly = true)
    public AdminWithdrawalResponseDTO getWithdrawal(Integer withdrawalId) throws WalletException {
        WithdrawalRequestEntity withdrawal = withdrawalRepository.findById(withdrawalId)
                .orElseThrow(() -> GenericExceptions.withdrawalNotFound(withdrawalId));
        return withdrawalMapper.toAdminResponse(withdrawal);
    }

    // the money transaction itself lives in WithdrawalProcessor
    @Override
    public AdminWithdrawalResponseDTO approve(String adminMobileNumber, Integer withdrawalId)
            throws WalletException {
        return withdrawalProcessor.approve(adminMobileNumber, withdrawalId);
    }

    @Override
    public AdminWithdrawalResponseDTO reject(String adminMobileNumber, Integer withdrawalId,
                                             RejectWithdrawalRequestDTO requestDTO) throws WalletException {
        return withdrawalProcessor.reject(adminMobileNumber, withdrawalId, requestDTO.getReason());
    }
}