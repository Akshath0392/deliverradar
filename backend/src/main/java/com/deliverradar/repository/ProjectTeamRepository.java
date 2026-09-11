package com.deliverradar.repository;

import com.deliverradar.domain.account.ProjectTeam;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ProjectTeamRepository extends JpaRepository<ProjectTeam, Long> {
    Optional<ProjectTeam> findByProjectId(Long projectId);
}
