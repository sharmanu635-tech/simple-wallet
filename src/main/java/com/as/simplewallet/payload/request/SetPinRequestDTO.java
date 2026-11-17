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
public class SetPinRequestDTO {

    @NotBlank(message = "PIN is required")
    private String pin;

    @NotBlank(message = "Confirm PIN is required")
    private String confirmPin;
}