package com.as.simplewallet.payload.response;

import com.as.simplewallet.enums.AdminRoleEnums;
import com.as.simplewallet.enums.UserRoleEnums;
import com.as.simplewallet.enums.UserStatusEnums;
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
public class LoginResponseDTO {

    private Integer userId;
    private String mobileNumber;
    private String email;
    private UserRoleEnums role;
    private AdminRoleEnums adminRole;
    private UserStatusEnums status;
    // true on the first login
    private boolean passwordChangeRequired;
    // the short access token (15 minutes)
    private String token;
    // the long refresh token (7 days), used only to get a new access token
    private String refreshToken;
}