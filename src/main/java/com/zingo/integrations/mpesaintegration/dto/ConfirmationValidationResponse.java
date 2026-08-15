package com.zingo.integrations.mpesaintegration.dto;

import lombok.Builder;

@Builder
public record ConfirmationValidationResponse(String ResultCode, String ResultDesc) {
}