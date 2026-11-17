package com.as.simplewallet.repository;

import com.as.simplewallet.entity.KnownDeviceEntity;
import com.as.simplewallet.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface KnownDeviceRepository extends JpaRepository<KnownDeviceEntity, Integer> {

    Optional<KnownDeviceEntity> findByUserAndDeviceHash(UserEntity user, String deviceHash);

    boolean existsByUser(UserEntity user);
}