package com.bos.t24.payload;

import com.bos.t24.dto.SectionDto;

public record HoldingResponse(SectionDto positions,
							  SectionDto transactions
) {
}
