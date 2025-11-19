package com.daoudz.InventoryApplication.service;

import com.daoudz.InventoryApplication.entity.ActivityLog;
import com.daoudz.InventoryApplication.entity.user.User;

import java.util.List;

public interface ActivityLogService {
    void log(String message, User user);
    List<ActivityLog> getRecentActivities();
}
