package com.as.simplewallet.mapper;

import com.as.simplewallet.entity.FeeSettingEntity;
import com.as.simplewallet.entity.TransactionLimitEntity;
import com.as.simplewallet.entity.UserEntity;
import com.as.simplewallet.payload.response.AdminUserResponseDTO;
import com.as.simplewallet.payload.response.FeeSettingResponseDTO;
import com.as.simplewallet.payload.response.LimitResponseDTO;
import com.as.simplewallet.util.MaskUtil;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring", imports = MaskUtil.class)
public interface AdminMapper {

    @Mapping(target = "mobileNumber", expression = "java(MaskUtil.mobile(user.getMobileNumber()))")
    AdminUserResponseDTO toUserResponse(UserEntity user);

    List<AdminUserResponseDTO> toUserResponseList(List<UserEntity> users);

    FeeSettingResponseDTO toFeeResponse(FeeSettingEntity fee);

    List<FeeSettingResponseDTO> toFeeResponseList(List<FeeSettingEntity> fees);

    LimitResponseDTO toLimitResponse(TransactionLimitEntity limit);

    List<LimitResponseDTO> toLimitResponseList(List<TransactionLimitEntity> limits);
}