package com.as.simplewallet.mapper;

import com.as.simplewallet.entity.PasswordPolicyEntity;
import com.as.simplewallet.payload.request.PasswordPolicyRequestDTO;
import com.as.simplewallet.payload.response.PasswordPolicyResponseDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface PasswordPolicyMapper {

    PasswordPolicyResponseDTO toResponse(PasswordPolicyEntity policy);

    @Mapping(target = "id", ignore = true)
    void updateEntity(PasswordPolicyRequestDTO request, @MappingTarget PasswordPolicyEntity policy);
}