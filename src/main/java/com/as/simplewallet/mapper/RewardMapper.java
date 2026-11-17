package com.as.simplewallet.mapper;

import com.as.simplewallet.entity.RewardPointHistoryEntity;
import com.as.simplewallet.entity.RewardRuleEntity;
import com.as.simplewallet.payload.response.RewardHistoryResponseDTO;
import com.as.simplewallet.payload.response.RewardRuleResponseDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface RewardMapper {

    RewardRuleResponseDTO toRuleResponse(RewardRuleEntity rule);

    List<RewardRuleResponseDTO> toRuleResponseList(List<RewardRuleEntity> rules);

    @Mapping(target = "referenceNo", source = "transaction.referenceNo")
    RewardHistoryResponseDTO toHistoryResponse(RewardPointHistoryEntity history);

    List<RewardHistoryResponseDTO> toHistoryResponseList(List<RewardPointHistoryEntity> history);
}