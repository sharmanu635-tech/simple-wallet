package com.as.simplewallet.repository;

import com.as.simplewallet.entity.FeeSettingEntity;
import com.as.simplewallet.enums.TransactionTypeEnums;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface FeeSettingRepository extends JpaRepository<FeeSettingEntity, Integer> {

    Optional<FeeSettingEntity> findByType(TransactionTypeEnums type);
}