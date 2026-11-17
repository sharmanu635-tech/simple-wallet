package com.as.simplewallet.payload.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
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
public class SendPreviewRequestDTO {

    @NotBlank(message = "Receiver mobile number is required")
    @Pattern(regexp = "\\d{10}", message = "Receiver mobile number must be exactly 10 digits")
    private String receiverMobileNumber;

    @NotNull(message = "Amount is required")
    private BigDecimal amount;
}