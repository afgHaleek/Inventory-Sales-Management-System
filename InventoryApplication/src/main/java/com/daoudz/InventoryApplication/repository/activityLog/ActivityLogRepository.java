package com.daoudz.InventoryApplication.repository.activityLog;

import com.daoudz.InventoryApplication.entity.ActivityLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ActivityLogRepository extends JpaRepository<ActivityLog, Long> {
    List<ActivityLog> findTop10ByOrderByTimestampDesc(); //recent 10
}
