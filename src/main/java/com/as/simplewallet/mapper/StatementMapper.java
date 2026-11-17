package com.as.simplewallet.mapper;

import com.as.simplewallet.entity.LedgerEntryEntity;
import com.as.simplewallet.payload.response.StatementEntryResponseDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface StatementMapper {

    @Mapping(target = "referenceNo", source = "transaction.referenceNo")
    @Mapping(target = "transactionType", source = "transaction.type")
    @Mapping(target = "status", source = "transaction.status")
    @Mapping(target = "remarks", source = "transaction.remarks")
    StatementEntryResponseDTO toStatementEntry(LedgerEntryEntity entry);

    List<StatementEntryResponseDTO> toStatementEntries(List<LedgerEntryEntity> entries);
}