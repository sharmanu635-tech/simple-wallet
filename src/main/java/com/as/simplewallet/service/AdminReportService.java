package com.as.simplewallet.service;

import com.as.simplewallet.exception.WalletException;
import com.as.simplewallet.payload.response.DailyReportResponseDTO;
import com.as.simplewallet.payload.response.PointsReportResponseDTO;

import java.time.LocalDate;

public interface AdminReportService {

    // successful transactions of each day, by type
    DailyReportResponseDTO getDailyTransactions(LocalDate from, LocalDate to) throws WalletException;

    // fees earned on successful transactions of each day, by type
    DailyReportResponseDTO getFeeIncome(LocalDate from, LocalDate to) throws WalletException;

    // the reward points given each day
    PointsReportResponseDTO getPointsGiven(LocalDate from, LocalDate to) throws WalletException;
}