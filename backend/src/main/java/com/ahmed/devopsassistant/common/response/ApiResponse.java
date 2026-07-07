package com.ahmed.devopsassistant.common.response;

import com.ahmed.devopsassistant.common.exception.ErrorResponse;
import java.time.Instant;

/**
 * Uniform response envelope for every endpoint in the API (see REST API
 * design section of the architecture doc). Exactly one of {@code data} or
 * {@code error} is populated.
 */
public record ApiResponse<T>(boolean success, T data, ErrorResponse error, Instant timestamp) {

    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(true, data, null, Instant.now());
    }

    public static <T> ApiResponse<T> error(ErrorResponse error) {
        return new ApiResponse<>(false, null, error, Instant.now());
    }
}
