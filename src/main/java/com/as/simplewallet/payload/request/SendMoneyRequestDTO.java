package com.as.simplewallet.payload.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SendMoneyRequestDTO {

    @NotBlank(message = "Receiver mobile number is required")
    @Pattern(regexp = "\\d{10}", message = "Receiver mobile number must be exactly 10 digits")
    private String receiverMobileNumber;

    @NotNull(message = "Amount is required")
    private BigDecimal amount;

    @Size(max = 100, message = "Remarks must be at most 100 characters")
    private String remarks;

    @NotBlank(message = "PIN is required")
    private String pin;
}