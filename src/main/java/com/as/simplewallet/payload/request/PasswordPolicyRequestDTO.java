package com.as.simplewallet.payload.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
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
public class PasswordPolicyRequestDTO {

    @NotNull(message = "Minimum length is required")
    @Min(value = 1, message = "Minimum length must be at least 1")
    private Integer minLength;

    @NotNull(message = "Maximum length is required")
    @Min(value = 1, message = "Maximum length must be at least 1")
    @Max(value = 72, message = "Maximum length must not be more than 72")
    private Integer maxLength;

    @NotNull(message = "requireUppercase is required")
    private Boolean requireUppercase;

    @NotNull(message = "requireLowercase is required")
    private Boolean requireLowercase;

    @NotNull(message = "requireDigit is required")
    private Boolean requireDigit;

    @NotNull(message = "requireSpecialCharacter is required")
    private Boolean requireSpecialCharacter;

    @NotNull(message = "allowWhitespace is required")
    private Boolean allowWhitespace;
}