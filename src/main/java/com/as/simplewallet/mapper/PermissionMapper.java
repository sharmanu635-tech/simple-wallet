package com.as.simplewallet.mapper;

import com.as.simplewallet.entity.PermissionEntity;
import com.as.simplewallet.payload.response.PermissionResponseDTO;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface PermissionMapper {

    PermissionResponseDTO toResponse(PermissionEntity permission);

    List<PermissionResponseDTO> toResponseList(List<PermissionEntity> permissions);
}