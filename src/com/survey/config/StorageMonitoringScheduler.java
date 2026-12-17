package com.survey.config;

import com.survey.service.StorageMonitoringService;
import jakarta.ejb.Schedule;
import jakarta.ejb.Singleton;
import jakarta.ejb.Startup;
import jakarta.inject.Inject;

@Singleton
@Startup
public class StorageMonitoringScheduler {

    @Inject
    private StorageMonitoringService monitoringService;

    @Schedule(hour = "2", minute = "0", second = "0", persistent = false)
    public void runDailyStorageCheck() {
        monitoringService.runMonitoringAndLog();
    }
}

