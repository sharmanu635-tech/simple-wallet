package com.as.simplewallet.repository;

import com.as.simplewallet.entity.PasswordPolicyEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PasswordPolicyRepository extends JpaRepository<PasswordPolicyEntity, Integer> {
}