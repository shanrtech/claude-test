package com.bos.t24.exception;

import com.bos.t24.constants.ErrorCode;
import com.bos.t24.properties.MaintenanceProperties;
import lombok.Getter;

import java.util.List;

@Getter
public class ServiceUnavailableException extends BaseException {
    protected final List<MaintenanceProperties.MaintenanceWindowConfig> greenZoneTimes;

    public ServiceUnavailableException(ErrorCode errorCode,List<MaintenanceProperties.MaintenanceWindowConfig> greenZoneTimes){
        super(errorCode);
        this.greenZoneTimes = greenZoneTimes;
    }
}
