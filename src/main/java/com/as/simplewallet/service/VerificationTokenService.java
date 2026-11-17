package com.as.simplewallet.service;

import com.as.simplewallet.entity.UserEntity;
import com.as.simplewallet.enums.TokenPurposeEnums;
import com.as.simplewallet.exception.WalletException;

public interface VerificationTokenService {

    // makes a new UUID token for this user and purpose, and returns it. Only its hash is
    // saved. Older unused tokens of the same purpose stop working.
    String issue(UserEntity user, TokenPurposeEnums purpose);

    // checks that the token belongs to this user, is for this purpose, is not used and is
    // not expired. Then marks it as used.
    void consume(UserEntity user, TokenPurposeEnums purpose, String token) throws WalletException;
}