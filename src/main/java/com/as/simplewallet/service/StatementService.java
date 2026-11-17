package com.as.simplewallet.service;

import com.as.simplewallet.enums.TransactionStatusEnums;
import com.as.simplewallet.enums.TransactionTypeEnums;
import com.as.simplewallet.exception.WalletException;
import com.as.simplewallet.payload.response.MonthlySummaryResponseDTO;
import com.as.simplewallet.payload.response.PageResponseDTO;
import com.as.simplewallet.payload.response.StatementEntryResponseDTO;
import com.as.simplewallet.payload.response.TransactionResponseDTO;

import java.time.LocalDate;

public interface StatementService {

    // every debit and credit of the wallet, with filters, search, sorting and pages
    PageResponseDTO<StatementEntryResponseDTO> getStatement(
            String mobileNumber, int page, int size, String sortBy, String sortDir,
            TransactionTypeEnums type, TransactionStatusEnums status, String search,
            LocalDate from, LocalDate to) throws WalletException;

    // one transaction by its reference number (only if the user is the sender or the receiver)
    TransactionResponseDTO getTransaction(String mobileNumber, String referenceNo) throws WalletException;

    // month looks like 2026-11, and the current month is used when it is empty
    MonthlySummaryResponseDTO getMonthlySummary(String mobileNumber, String month) throws WalletException;
}