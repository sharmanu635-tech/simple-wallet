package com.as.simplewallet.controller;

import com.as.simplewallet.enums.TransactionStatusEnums;
import com.as.simplewallet.enums.TransactionTypeEnums;
import com.as.simplewallet.exception.WalletException;
import com.as.simplewallet.payload.response.MonthlySummaryResponseDTO;
import com.as.simplewallet.payload.response.PageResponseDTO;
import com.as.simplewallet.payload.response.StatementEntryResponseDTO;
import com.as.simplewallet.payload.response.TransactionResponseDTO;
import com.as.simplewallet.payload.response.WalletResponse;
import com.as.simplewallet.service.StatementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@Tag(name = "Statement")
@RestController
@RequestMapping("/wallet")
@RequiredArgsConstructor
@PreAuthorize("hasRole('USER')")
public class StatementController {

    private final StatementService statementService;

    // search looks at the other person's name or mobile number, and at the remarks
    @Operation(summary = "Statement with filters, search, sorting and pages")
    @GetMapping("/statement")
    public ResponseEntity<WalletResponse<PageResponseDTO<StatementEntryResponseDTO>>> getStatement(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @RequestParam(required = false) TransactionTypeEnums type,
            @RequestParam(required = false) TransactionStatusEnums status,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to)
            throws WalletException {
        PageResponseDTO<StatementEntryResponseDTO> statement = statementService.getStatement(
                authentication.getName(), page, size, sortBy, sortDir, type, status, search, from, to);
        return ResponseEntity.ok(WalletResponse.successResponse("TXN106", statement));
    }

    @Operation(summary = "One transaction by its reference number")
    @GetMapping("/transactions/{referenceNo}")
    public ResponseEntity<WalletResponse<TransactionResponseDTO>> getTransaction(
            Authentication authentication,
            @PathVariable String referenceNo) throws WalletException {
        TransactionResponseDTO transaction =
                statementService.getTransaction(authentication.getName(), referenceNo);
        return ResponseEntity.ok(WalletResponse.successResponse("TXN107", transaction));
    }

    // month looks like 2026-11, and the current month is used when it is not sent
    @Operation(summary = "Monthly summary: money in, money out and fees")
    @GetMapping("/summary")
    public ResponseEntity<WalletResponse<MonthlySummaryResponseDTO>> getMonthlySummary(
            Authentication authentication,
            @RequestParam(required = false) String month) throws WalletException {
        MonthlySummaryResponseDTO summary = statementService.getMonthlySummary(authentication.getName(), month);
        return ResponseEntity.ok(WalletResponse.successResponse("WAL104", summary));
    }
}