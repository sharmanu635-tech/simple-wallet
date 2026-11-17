package com.as.simplewallet.service;

import com.as.simplewallet.enums.UserStatusEnums;
import com.as.simplewallet.exception.WalletException;
import com.as.simplewallet.payload.response.AdminUserDetailResponseDTO;
import com.as.simplewallet.payload.response.AdminUserResponseDTO;
import com.as.simplewallet.payload.response.PageResponseDTO;

public interface AdminUserService {

    // normal users only. The search looks at the email, the mobile number and the name.
    PageResponseDTO<AdminUserResponseDTO> searchUsers(
            int page, int size, String sortBy, String sortDir, String search, UserStatusEnums status)
            throws WalletException;

    AdminUserDetailResponseDTO getUser(Integer userId) throws WalletException;

    // the user cannot log in, and the refresh tokens are revoked
    AdminUserResponseDTO blockUser(Integer userId) throws WalletException;

    AdminUserResponseDTO unblockUser(Integer userId) throws WalletException;
}