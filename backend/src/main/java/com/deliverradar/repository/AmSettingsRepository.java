package com.deliverradar.repository;

import com.deliverradar.domain.config.AmSettings;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AmSettingsRepository extends JpaRepository<AmSettings, Long> {
}
