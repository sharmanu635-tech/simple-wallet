package com.as.simplewallet.service;

import com.as.simplewallet.exception.WalletException;
import com.as.simplewallet.payload.request.LoginRequestDTO;
import com.as.simplewallet.payload.response.LoginResponseDTO;
import com.as.simplewallet.payload.request.RefreshTokenRequestDTO;
import com.as.simplewallet.payload.request.RegisterRequestDTO;
import com.as.simplewallet.payload.response.UserResponseDTO;

public interface AuthService {

    UserResponseDTO register(RegisterRequestDTO requestDTO) throws WalletException;

    // gives the access token and the refresh token
    LoginResponseDTO login(LoginRequestDTO requestDTO) throws WalletException;

    // a new access token and a new refresh token. The old refresh token works only once.
    LoginResponseDTO refresh(RefreshTokenRequestDTO requestDTO) throws WalletException;

    void logout(String mobileNumber, String accessToken, RefreshTokenRequestDTO requestDTO)
            throws WalletException;
}