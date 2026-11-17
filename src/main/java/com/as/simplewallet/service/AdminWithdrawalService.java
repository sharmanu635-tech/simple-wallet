package com.as.simplewallet.service;

import com.as.simplewallet.enums.WithdrawalStatusEnums;
import com.as.simplewallet.exception.WalletException;
import com.as.simplewallet.payload.response.AdminWithdrawalResponseDTO;
import com.as.simplewallet.payload.response.PageResponseDTO;
import com.as.simplewallet.payload.request.RejectWithdrawalRequestDTO;

public interface AdminWithdrawalService {

    // all the requests, or only the ones with one status
    PageResponseDTO<AdminWithdrawalResponseDTO> getWithdrawals(
            int page, int size, String sortBy, String sortDir, WithdrawalStatusEnums status)
            throws WalletException;

    AdminWithdrawalResponseDTO getWithdrawal(Integer withdrawalId) throws WalletException;

    AdminWithdrawalResponseDTO approve(String adminMobileNumber, Integer withdrawalId)
            throws WalletException;

    // a reason is required, and the money goes back to the wallet
    AdminWithdrawalResponseDTO reject(String adminMobileNumber, Integer withdrawalId,
                                      RejectWithdrawalRequestDTO requestDTO) throws WalletException;
}