package com.bos.t24.exception.model;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Builder
public class FieldErrorDetail {
    private String field;
    private String message;
}
