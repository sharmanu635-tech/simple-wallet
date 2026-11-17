package com.as.simplewallet.service;

import com.as.simplewallet.exception.WalletException;
import com.as.simplewallet.payload.response.PageResponseDTO;
import com.as.simplewallet.payload.response.RewardHistoryResponseDTO;
import com.as.simplewallet.payload.response.RewardSummaryResponseDTO;

public interface RewardService {

    RewardSummaryResponseDTO getSummary(String mobileNumber) throws WalletException;

    PageResponseDTO<RewardHistoryResponseDTO> getHistory(
            String mobileNumber, int page, int size, String sortBy, String sortDir) throws WalletException;
}