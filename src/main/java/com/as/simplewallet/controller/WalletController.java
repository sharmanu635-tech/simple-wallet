package com.as.simplewallet.controller;

import com.as.simplewallet.exception.WalletException;
import com.as.simplewallet.payload.response.LimitInfoResponseDTO;
import com.as.simplewallet.payload.request.LoadMoneyRequestDTO;
import com.as.simplewallet.payload.request.LowBalanceAlertRequestDTO;
import com.as.simplewallet.payload.response.ReceiverLookupResponseDTO;
import com.as.simplewallet.payload.request.SendMoneyRequestDTO;
import com.as.simplewallet.payload.request.SendPreviewRequestDTO;
import com.as.simplewallet.payload.response.SendPreviewResponseDTO;
import com.as.simplewallet.payload.response.TransactionResponseDTO;
import com.as.simplewallet.payload.response.WalletResponse;
import com.as.simplewallet.payload.response.WalletResponseDTO;
import com.as.simplewallet.service.TransferService;
import com.as.simplewallet.service.WalletService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Wallet")
@RestController
@RequestMapping("/wallet")
@RequiredArgsConstructor
@PreAuthorize("hasRole('USER')")
public class WalletController {

    private final WalletService walletService;
    private final TransferService transferService;

    @Operation(summary = "My wallet: the balance, the reward points and the low-balance alert")
    @GetMapping
    public ResponseEntity<WalletResponse<WalletResponseDTO>> getMyWallet(
            Authentication authentication) throws WalletException {
        WalletResponseDTO wallet = walletService.getMyWallet(authentication.getName());
        return ResponseEntity.ok(WalletResponse.successResponse("WAL101", wallet));
    }

    //load money in wallet
    @Operation(summary = "Load money into the wallet")
    @PostMapping("/load")
    public ResponseEntity<WalletResponse<TransactionResponseDTO>> loadMoney(
            Authentication authentication,
            @Valid @RequestBody LoadMoneyRequestDTO requestDTO) throws WalletException {
        TransactionResponseDTO transaction = walletService.loadMoney(authentication.getName(), requestDTO);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(WalletResponse.successResponse("TXN101", transaction));
    }

    //transfer money
    @Operation(summary = "Send money to another user (the PIN is needed)")
    @PostMapping("/send")
    public ResponseEntity<WalletResponse<TransactionResponseDTO>> sendMoney(
            Authentication authentication,
            @Valid @RequestBody SendMoneyRequestDTO requestDTO) throws WalletException {
        TransactionResponseDTO transaction = transferService.sendMoney(authentication.getName(), requestDTO);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(WalletResponse.successResponse("TXN102", transaction));
    }

    // the confirm screen, receiver name, fee and total, before the PIN is asked
    @Operation(summary = "Preview a payment: the receiver, the fee and the total")
    @PostMapping("/send/preview")
    public ResponseEntity<WalletResponse<SendPreviewResponseDTO>> previewSend(
            Authentication authentication,
            @Valid @RequestBody SendPreviewRequestDTO requestDTO) throws WalletException {
        SendPreviewResponseDTO preview = transferService.previewSend(authentication.getName(), requestDTO);
        return ResponseEntity.ok(WalletResponse.successResponse("TXN103", preview));
    }

    @Operation(summary = "Find the name of a receiver by mobile number")
    @GetMapping("/receiver/{mobileNumber}")
    public ResponseEntity<WalletResponse<ReceiverLookupResponseDTO>> lookupReceiver(
            Authentication authentication,
            @PathVariable String mobileNumber) throws WalletException {
        ReceiverLookupResponseDTO receiver =
                transferService.lookupReceiver(authentication.getName(), mobileNumber);
        return ResponseEntity.ok(WalletResponse.successResponse("TXN104", receiver));
    }

    @Operation(summary = "My limits: the daily and monthly limit, what is used and what remains")
    @GetMapping("/limits")
    public ResponseEntity<WalletResponse<List<LimitInfoResponseDTO>>> getMyLimits(
            Authentication authentication) throws WalletException {
        List<LimitInfoResponseDTO> limits = transferService.getMyLimits(authentication.getName());
        return ResponseEntity.ok(WalletResponse.successResponse("TXN105", limits));
    }

    @Operation(summary = "Turn on the low-balance alert with an amount")
    @PutMapping("/low-balance-alert")
    public ResponseEntity<WalletResponse<WalletResponseDTO>> setLowBalanceAlert(
            Authentication authentication,
            @Valid @RequestBody LowBalanceAlertRequestDTO requestDTO) throws WalletException {
        WalletResponseDTO wallet = walletService.setLowBalanceAlert(authentication.getName(), requestDTO);
        return ResponseEntity.ok(WalletResponse.successResponse("WAL102", wallet));
    }

    @Operation(summary = "Turn off the low-balance alert")
    @DeleteMapping("/low-balance-alert")
    public ResponseEntity<WalletResponse<WalletResponseDTO>> clearLowBalanceAlert(
            Authentication authentication) throws WalletException {
        WalletResponseDTO wallet = walletService.clearLowBalanceAlert(authentication.getName());
        return ResponseEntity.ok(WalletResponse.successResponse("WAL103", wallet));
    }
}