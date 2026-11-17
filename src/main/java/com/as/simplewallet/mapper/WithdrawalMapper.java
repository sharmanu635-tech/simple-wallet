package com.as.simplewallet.mapper;

import com.as.simplewallet.entity.WithdrawalRequestEntity;
import com.as.simplewallet.payload.response.AdminWithdrawalResponseDTO;
import com.as.simplewallet.payload.response.WithdrawalResponseDTO;
import com.as.simplewallet.util.MaskUtil;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring", imports = MaskUtil.class)
public interface WithdrawalMapper {

    @Mapping(target = "referenceNo", source = "transaction.referenceNo")
    @Mapping(target = "accountNumber",
            expression = "java(MaskUtil.account(withdrawal.getAccountNumber()))")
    @Mapping(target = "totalAmount",
            expression = "java(withdrawal.getAmount().add(withdrawal.getFeeAmount()))")
    WithdrawalResponseDTO toResponse(WithdrawalRequestEntity withdrawal);

    List<WithdrawalResponseDTO> toResponseList(List<WithdrawalRequestEntity> withdrawals);

    @Mapping(target = "referenceNo", source = "transaction.referenceNo")
    @Mapping(target = "userName",
            expression = "java(withdrawal.getUser().getFirstName() + \" \" + withdrawal.getUser().getLastName())")
    @Mapping(target = "userMobileNumber",
            expression = "java(MaskUtil.mobile(withdrawal.getUser().getMobileNumber()))")
    @Mapping(target = "totalAmount",
            expression = "java(withdrawal.getAmount().add(withdrawal.getFeeAmount()))")
    @Mapping(target = "reviewedByName",
            expression = "java(withdrawal.getReviewedBy() == null ? null : withdrawal.getReviewedBy().getFirstName() + \" \" + withdrawal.getReviewedBy().getLastName())")
    AdminWithdrawalResponseDTO toAdminResponse(WithdrawalRequestEntity withdrawal);

    List<AdminWithdrawalResponseDTO> toAdminResponseList(List<WithdrawalRequestEntity> withdrawals);
}