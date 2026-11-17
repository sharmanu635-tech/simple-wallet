package com.as.simplewallet.payload.request;

import jakarta.validation.constraints.NotBlank;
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
public class LoginRequestDTO {

    // the mobile number or the email
    @NotBlank(message = "Mobile number or email is required")
    private String identifier;

    @NotBlank(message = "Password is required")
    private String password;

    //used for the new device alert
    @Size(max = 200, message = "Device id must be at most 200 characters")
    private String deviceId;

    @Size(max = 200, message = "Device name must be at most 200 characters")
    private String deviceName;
}