package com.as.simplewallet.service.impl;

import com.as.simplewallet.entity.PasswordPolicyEntity;
import com.as.simplewallet.exception.WalletException;
import com.as.simplewallet.mapper.PasswordPolicyMapper;
import com.as.simplewallet.payload.request.PasswordPolicyRequestDTO;
import com.as.simplewallet.payload.response.PasswordPolicyResponseDTO;
import com.as.simplewallet.repository.PasswordPolicyRepository;
import com.as.simplewallet.service.PasswordPolicyService;
import com.as.simplewallet.util.Constants;
import com.as.simplewallet.util.GenericExceptions;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PasswordPolicyServiceImpl implements PasswordPolicyService {

    private final PasswordPolicyRepository passwordPolicyRepository;
    private final PasswordPolicyMapper passwordPolicyMapper;

    @Override
    @Transactional(readOnly = true)
    public PasswordPolicyResponseDTO getPasswordPolicy() throws WalletException {
        return passwordPolicyMapper.toResponse(findPolicy());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PasswordPolicyResponseDTO updatePasswordPolicy(PasswordPolicyRequestDTO requestDTO)
            throws WalletException {
        PasswordPolicyEntity policy = findPolicy();

        validateRules(requestDTO);

        passwordPolicyMapper.updateEntity(requestDTO, policy);
        return passwordPolicyMapper.toResponse(passwordPolicyRepository.save(policy));
    }

    // ---------- helpers ----------

    // the new rules must make sense together
    private void validateRules(PasswordPolicyRequestDTO dto) throws WalletException {
        if (dto.getMinLength() > dto.getMaxLength()) {
            throw GenericExceptions.passwordPolicyMinExceedsMax(dto.getMinLength(), dto.getMaxLength());
        }

        // a password must be long enough to hold one character of every required type
        int requiredTypes = countRequiredTypes(dto);
        if (dto.getMinLength() < requiredTypes) {
            throw GenericExceptions.passwordPolicyMinTooShort(dto.getMinLength(), requiredTypes);
        }
    }

    private int countRequiredTypes(PasswordPolicyRequestDTO dto) {
        int count = 0;
        if (Boolean.TRUE.equals(dto.getRequireUppercase())) {
            count++;
        }
        if (Boolean.TRUE.equals(dto.getRequireLowercase())) {
            count++;
        }
        if (Boolean.TRUE.equals(dto.getRequireDigit())) {
            count++;
        }
        if (Boolean.TRUE.equals(dto.getRequireSpecialCharacter())) {
            count++;
        }
        return count;
    }

    private PasswordPolicyEntity findPolicy() throws WalletException {
        return passwordPolicyRepository.findById(Constants.PASSWORD_POLICY_ID)
                .orElseThrow(GenericExceptions::passwordPolicyNotFound);
    }
}