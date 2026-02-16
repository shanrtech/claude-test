package com.bos.t24.entity;

import java.time.LocalDateTime;

public record MetadataEntity(
        LocalDateTime requestParseTime,
        LocalDateTime responseParseTime,
        long t24Time
) {
}
