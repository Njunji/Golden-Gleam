package com.zingo.integrations.zingoxp.domain.repository;

import com.zingo.integrations.zingoxp.domain.entity.XPConfig;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface XPConfigRepository extends JpaRepository<XPConfig, Long> {
    Optional<XPConfig> findByKey(String key);
}