package com.as.simplewallet.payload.response;

import com.as.simplewallet.enums.AdminRoleEnums;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoleResponseDTO {

    private AdminRoleEnums role;
    private List<String> permissions;
}