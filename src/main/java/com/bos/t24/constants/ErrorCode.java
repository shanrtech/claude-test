package com.bos.t24.constants;

import lombok.Getter;

@Getter
public enum ErrorCode {

    INVALID_PARAMETER("T24-101", "Invalid Parameter"),
    INTERNAL_SERVER_ERROR("T24-102", "An unexpected error occurred while processing your request."),
    OPERATION_TIMED_OUT("T24-103", "Operation timed Out"),
    SERVICE_UNAVAILABLE("T24-104", "Service Unavailable");

    private final String code;
    private final String defaultMessage;

    ErrorCode(String code, String defaultMessage) {
        this.code = code;
        this.defaultMessage = defaultMessage;
    }
}
