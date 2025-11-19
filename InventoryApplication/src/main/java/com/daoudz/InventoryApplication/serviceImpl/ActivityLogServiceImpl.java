package com.daoudz.InventoryApplication.serviceImpl;

import com.daoudz.InventoryApplication.entity.ActivityLog;
import com.daoudz.InventoryApplication.entity.user.User;
import com.daoudz.InventoryApplication.repository.activityLog.ActivityLogRepository;
import com.daoudz.InventoryApplication.service.ActivityLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ActivityLogServiceImpl implements ActivityLogService {

    private final ActivityLogRepository activityLogRepository;
    @Override
    public void log(String message, User user) {
        ActivityLog log = ActivityLog.builder()
                .message(message)
                .timestamp(LocalDateTime.now())
                .user(user)
                .build();
        activityLogRepository.save(log);
    }

    @Override
    public List<ActivityLog> getRecentActivities() {
        return activityLogRepository.findTop10ByOrderByTimestampDesc();
    }
}
