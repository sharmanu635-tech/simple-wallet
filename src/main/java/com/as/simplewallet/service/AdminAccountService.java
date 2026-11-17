package com.as.simplewallet.service;

import com.as.simplewallet.exception.WalletException;
import com.as.simplewallet.payload.response.AdminUserResponseDTO;
import com.as.simplewallet.payload.request.AssignRoleRequestDTO;
import com.as.simplewallet.payload.request.CreateAdminRequestDTO;

import java.util.List;

public interface AdminAccountService {

    // creates an admin with a temporary password. The password and the first login token
    // are emailed to the admin.
    AdminUserResponseDTO createAdmin(CreateAdminRequestDTO requestDTO) throws WalletException;

    List<AdminUserResponseDTO> getAdmins();

    // gives an admin another role (never SUPER_ADMIN)
    AdminUserResponseDTO assignRole(Integer userId, AssignRoleRequestDTO requestDTO) throws WalletException;

    // gives a user or an admin a new temporary password and a token, by email
    void resetPassword(String callerMobileNumber, Integer userId) throws WalletException;
}