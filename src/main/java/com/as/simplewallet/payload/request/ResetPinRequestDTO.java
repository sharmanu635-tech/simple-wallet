package com.as.simplewallet.payload.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResetPinRequestDTO {

    // the account password proves that the real owner is resetting the PIN
    @NotBlank(message = "Password is required")
    private String password;

    @NotBlank(message = "New PIN is required")
    private String newPin;

    @NotBlank(message = "Confirm PIN is required")
    private String confirmPin;
}