package com.as.simplewallet.repository;

import com.as.simplewallet.entity.TransactionLimitEntity;
import com.as.simplewallet.enums.TransactionTypeEnums;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TransactionLimitRepository extends JpaRepository<TransactionLimitEntity, Integer> {

    Optional<TransactionLimitEntity> findByType(TransactionTypeEnums type);
}