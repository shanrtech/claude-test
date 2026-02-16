package com.bos.t24.dto;

import java.time.LocalDateTime;

public record MetadataDto(
        LocalDateTime requestParseTime,
        LocalDateTime responseParseTime,
        long t24Time
) {
}
