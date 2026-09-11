package com.deliverradar.repository;

import com.deliverradar.domain.account.ProjectWin;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProjectWinRepository extends JpaRepository<ProjectWin, Long> {
    List<ProjectWin> findByProjectIdOrderByCreatedAtDesc(Long projectId);
}
