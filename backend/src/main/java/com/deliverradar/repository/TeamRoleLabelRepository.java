package com.deliverradar.repository;

import com.deliverradar.domain.account.TeamRoleLabel;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TeamRoleLabelRepository extends JpaRepository<TeamRoleLabel, String> {
}
