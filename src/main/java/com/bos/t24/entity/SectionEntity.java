package com.bos.t24.entity;

import java.util.List;

public record SectionEntity(
        List<TransactionEntity> records,
        MetadataEntity metadata
) {
}
