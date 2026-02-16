package com.bos.t24.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@ConfigurationProperties(prefix = "maintenance")
public record MaintenanceProperties(List<MaintenanceWindowConfig> windows) {

    public record MaintenanceWindowConfig(
            String timezone,
            String startDay,
            String startTime,
            String endDay,
            String endTime
    ) {
    }

}
