package com.as.simplewallet.service;

import com.as.simplewallet.entity.UserEntity;
import com.as.simplewallet.enums.TokenPurposeEnums;
import com.as.simplewallet.exception.WalletException;

public interface VerificationTokenService {

    String issue(UserEntity user, TokenPurposeEnums purpose);

    // checks the token belongs to this user, for this purpose, not used and mot expired
    void consume(UserEntity user, TokenPurposeEnums purpose, String token) throws WalletException;
}