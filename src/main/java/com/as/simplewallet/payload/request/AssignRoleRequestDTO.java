package com.as.simplewallet.payload.request;

import com.as.simplewallet.enums.AdminRoleEnums;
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
public class AssignRoleRequestDTO {

    @NotNull(message = "Admin role is required")
    private AdminRoleEnums adminRole;
}