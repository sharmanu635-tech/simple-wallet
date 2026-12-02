package com.as.simplewallet.service;

import com.as.simplewallet.exception.WalletException;
import com.as.simplewallet.payload.response.AdminUserResponseDTO;
import com.as.simplewallet.payload.request.AssignRoleRequestDTO;
import com.as.simplewallet.payload.request.CreateAdminRequestDTO;

import java.util.List;

public interface AdminAccountService {

    // creates admin with temp password. The password and the first login token is then emailed.
    AdminUserResponseDTO createAdmin(CreateAdminRequestDTO requestDTO) throws WalletException;

    List<AdminUserResponseDTO> getAdmins();

    // gives an admin another role
    AdminUserResponseDTO assignRole(Integer userId, AssignRoleRequestDTO requestDTO) throws WalletException;

    // gives user or admin a new temporary password and a token, by email
    void resetPassword(String callerMobileNumber, Integer userId) throws WalletException;
}