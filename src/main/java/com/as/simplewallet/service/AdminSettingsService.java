package com.as.simplewallet.service;

import com.as.simplewallet.enums.TransactionTypeEnums;
import com.as.simplewallet.exception.WalletException;
import com.as.simplewallet.payload.request.FeeSettingRequestDTO;
import com.as.simplewallet.payload.response.FeeSettingResponseDTO;
import com.as.simplewallet.payload.request.LimitRequestDTO;
import com.as.simplewallet.payload.response.LimitResponseDTO;

import java.util.List;

public interface AdminSettingsService {

    List<FeeSettingResponseDTO> getFees();

    FeeSettingResponseDTO updateFee(TransactionTypeEnums type, FeeSettingRequestDTO requestDTO)
            throws WalletException;

    List<LimitResponseDTO> getLimits();

    LimitResponseDTO updateLimit(TransactionTypeEnums type, LimitRequestDTO requestDTO)
            throws WalletException;
}