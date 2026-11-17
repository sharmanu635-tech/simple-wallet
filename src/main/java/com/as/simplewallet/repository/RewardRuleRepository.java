package com.as.simplewallet.repository;

import com.as.simplewallet.entity.RewardRuleEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface RewardRuleRepository extends JpaRepository<RewardRuleEntity, Integer> {

    // the active rules whose range holds this amount
    @Query("select r from RewardRuleEntity r where r.active = true "
            + "and r.minAmount <= :amount and r.maxAmount >= :amount order by r.minAmount asc")
    List<RewardRuleEntity> findMatching(@Param("amount") BigDecimal amount);

    // the other active rules that share some amounts with the range
    @Query("select r from RewardRuleEntity r where r.active = true "
            + "and r.minAmount <= :max and r.maxAmount >= :min and r.ruleId <> :excludeId")
    List<RewardRuleEntity> findOverlapping(@Param("min") BigDecimal min,
                                           @Param("max") BigDecimal max,
                                           @Param("excludeId") Integer excludeId);

    List<RewardRuleEntity> findAllByOrderByMinAmountAsc();
}