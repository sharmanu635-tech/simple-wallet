package com.as.simplewallet.service;

import com.as.simplewallet.exception.WalletException;
import com.as.simplewallet.payload.response.ProfileResponseDTO;

public interface ProfileService {

    ProfileResponseDTO getMyProfile(String mobileNumber) throws WalletException;
}