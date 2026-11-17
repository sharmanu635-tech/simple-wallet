package com.as.simplewallet.payload.response;

import com.as.simplewallet.enums.AdminRoleEnums;
import com.as.simplewallet.enums.UserRoleEnums;
import com.as.simplewallet.enums.UserStatusEnums;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProfileResponseDTO {

    private Integer userId;
    private String mobileNumber;
    private String email;
    private String firstName;
    private String lastName;
    private UserRoleEnums role;
    private AdminRoleEnums adminRole;
    private UserStatusEnums status;
    private boolean pinSet;
    // empty for an admin, who has no wallet
    private Integer rewardPoints;
    private LocalDateTime createdAt;
}