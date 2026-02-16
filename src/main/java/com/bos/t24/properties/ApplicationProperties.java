package com.bos.t24.properties;

import com.bos.t24.model.Schedule;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "ms-security-holdings-gwm-cb")
public class ApplicationProperties {

    private List<Schedule> schedules;
    private long timeout;

}
