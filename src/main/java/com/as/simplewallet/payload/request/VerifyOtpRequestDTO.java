package com.as.simplewallet.payload.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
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
public class VerifyOtpRequestDTO {

    @NotBlank(message = "Mobile number or email is required")
    private String identifier;

    @NotBlank(message = "OTP is required")
    @Size(max = 10, message = "OTP is too long")
    @Pattern(regexp = "\\d+", message = "OTP must contain digits only")
    private String otp;
}