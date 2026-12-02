package com.as.simplewallet.service;

import com.as.simplewallet.enums.UserStatusEnums;
import com.as.simplewallet.exception.WalletException;
import com.as.simplewallet.payload.response.AdminUserDetailResponseDTO;
import com.as.simplewallet.payload.response.AdminUserResponseDTO;
import com.as.simplewallet.payload.response.PageResponseDTO;

public interface AdminUserService {

    PageResponseDTO<AdminUserResponseDTO> searchUsers(
            int page, int size, String sortBy, String sortDir, String search, UserStatusEnums status)
            throws WalletException;

    AdminUserDetailResponseDTO getUser(Integer userId) throws WalletException;

    AdminUserResponseDTO blockUser(Integer userId) throws WalletException;

    AdminUserResponseDTO unblockUser(Integer userId) throws WalletException;
}