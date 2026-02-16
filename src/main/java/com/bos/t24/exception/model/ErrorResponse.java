package com.bos.t24.exception.model;

import com.bos.t24.properties.MaintenanceProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Setter
@Getter
@Builder
public class ErrorResponse {
    private String code;
    private String message;
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private List<FieldErrorDetail> errors;
    private String timestamp;
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private List<MaintenanceProperties.MaintenanceWindowConfig> greenZones;
}
