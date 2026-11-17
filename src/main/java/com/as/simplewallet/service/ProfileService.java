package com.as.simplewallet.service;

import com.as.simplewallet.exception.WalletException;
import com.as.simplewallet.payload.response.ProfileResponseDTO;

public interface ProfileService {

    // the profile of the logged-in person, with the reward points of a user
    ProfileResponseDTO getMyProfile(String mobileNumber) throws WalletException;
}