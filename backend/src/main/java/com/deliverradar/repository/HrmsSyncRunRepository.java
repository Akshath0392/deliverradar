package com.deliverradar.repository;

import com.deliverradar.domain.hrms.HrmsSyncRun;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface HrmsSyncRunRepository extends JpaRepository<HrmsSyncRun, Long> {
    List<HrmsSyncRun> findTop20ByOrderByStartedAtDesc();
}
