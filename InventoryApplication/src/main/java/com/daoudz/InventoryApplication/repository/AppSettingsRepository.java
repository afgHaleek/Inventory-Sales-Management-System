package com.daoudz.InventoryApplication.repository;

import com.daoudz.InventoryApplication.entity.AppSettings;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AppSettingsRepository extends JpaRepository<AppSettings, Long> {

}
