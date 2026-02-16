package com.bos.t24.payload;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import java.util.List;

public record HoldingRequest(
    @NotBlank(message = "Invalid or Missing attribute")
    @Pattern(regexp = "^[17][0-9]*-[0-9]+$",message = "portfolioNumber must start with 1 or 7 and be numeric before and after hyphen")
    String portfolioNumber,

    @NotBlank(message = "Invalid or Missing attribute")
    @Pattern(regexp = "^[0-9]+-[0-9]+$",message = "securityNumber must be numeric before and after hyphen")
    String securityNumber,

    List<@Pattern(regexp = "^[A-Za-z0-9.-]+$",
        message = "orderReferences may contain only numbers, letters, hyphen (-) and dot (.)") String> orderReferences,

    @NotBlank(message = "Invalid or Missing attribute")
    @Pattern(regexp = "^(?i)\\s*(BSS|BSH)\\s*$",message = "Entity must be BSS or BSH")
    String entity

) {
}
