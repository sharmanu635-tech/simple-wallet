package com.as.simplewallet.service;

import com.as.simplewallet.exception.WalletException;
import com.as.simplewallet.payload.response.LimitInfoResponseDTO;
import com.as.simplewallet.payload.response.ReceiverLookupResponseDTO;
import com.as.simplewallet.payload.request.SendMoneyRequestDTO;
import com.as.simplewallet.payload.request.SendPreviewRequestDTO;
import com.as.simplewallet.payload.response.SendPreviewResponseDTO;
import com.as.simplewallet.payload.response.TransactionResponseDTO;

import java.util.List;

public interface TransferService {

    // checks the PIN first, then moves the money
    TransactionResponseDTO sendMoney(String mobileNumber, SendMoneyRequestDTO requestDTO)
            throws WalletException;

    // shows the receiver, the fee and the total before the user confirms with the PIN
    SendPreviewResponseDTO previewSend(String mobileNumber, SendPreviewRequestDTO requestDTO)
            throws WalletException;

    ReceiverLookupResponseDTO lookupReceiver(String mobileNumber, String receiverMobileNumber)
            throws WalletException;

    // the limits of the user, with what is used and what remains
    List<LimitInfoResponseDTO> getMyLimits(String mobileNumber) throws WalletException;
}