package com.as.simplewallet.service;

import com.as.simplewallet.exception.WalletException;
import com.as.simplewallet.payload.response.DashboardResponseDTO;

public interface DashboardService {

    DashboardResponseDTO getDashboard(String mobileNumber) throws WalletException;
}