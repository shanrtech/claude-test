package com.bos.t24.config;

import com.bos.t24.properties.MaintenanceProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(MaintenanceProperties.class)
class MaintenanceConfig {

}
