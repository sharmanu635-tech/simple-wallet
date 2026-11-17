package com.as.simplewallet.service;

import com.as.simplewallet.exception.WalletException;
import com.as.simplewallet.payload.request.PasswordPolicyRequestDTO;
import com.as.simplewallet.payload.response.PasswordPolicyResponseDTO;

public interface PasswordPolicyService {

    PasswordPolicyResponseDTO getPasswordPolicy() throws WalletException;

    // changes the rules for new passwords. Existing passwords are not touched.
    PasswordPolicyResponseDTO updatePasswordPolicy(PasswordPolicyRequestDTO requestDTO)
            throws WalletException;
}