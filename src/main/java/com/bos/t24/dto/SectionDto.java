package com.bos.t24.dto;

import java.util.List;

public record SectionDto(
        List<TransactionDto> records,
        MetadataDto metadata
) {
}
