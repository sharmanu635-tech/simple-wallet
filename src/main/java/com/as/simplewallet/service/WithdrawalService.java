package com.as.simplewallet.service;

import com.as.simplewallet.enums.WithdrawalStatusEnums;
import com.as.simplewallet.exception.WalletException;
import com.as.simplewallet.payload.response.PageResponseDTO;
import com.as.simplewallet.payload.request.WithdrawalPreviewRequestDTO;
import com.as.simplewallet.payload.response.WithdrawalPreviewResponseDTO;
import com.as.simplewallet.payload.request.WithdrawalRequestDTO;
import com.as.simplewallet.payload.response.WithdrawalResponseDTO;

public interface WithdrawalService {

    // checks the PIN first, then takes the money out of the wallet and waits for the admin
    WithdrawalResponseDTO requestWithdrawal(String mobileNumber, WithdrawalRequestDTO requestDTO)
            throws WalletException;

    // shows the fee and the total before the user confirms with the PIN
    WithdrawalPreviewResponseDTO previewWithdrawal(String mobileNumber,
                                                   WithdrawalPreviewRequestDTO requestDTO)
            throws WalletException;

    PageResponseDTO<WithdrawalResponseDTO> getMyWithdrawals(
            String mobileNumber, int page, int size, String sortBy, String sortDir,
            WithdrawalStatusEnums status) throws WalletException;

    WithdrawalResponseDTO getMyWithdrawal(String mobileNumber, Integer withdrawalId)
            throws WalletException;
}