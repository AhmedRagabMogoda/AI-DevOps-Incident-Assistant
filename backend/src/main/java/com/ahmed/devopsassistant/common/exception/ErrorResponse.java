package com.ahmed.devopsassistant.common.exception;

import java.util.Map;

/**
 * Error payload nested inside ApiResponse.error. Timestamp lives on the
 * outer ApiResponse envelope, not duplicated here.
 */
public record ErrorResponse(
        int status,
        String error,
        String message,
        String path,
        Map<String, String> fieldErrors
) {
    public static ErrorResponse of(int status, String error, String message, String path) {
        return new ErrorResponse(status, error, message, path, null);
    }

    public static ErrorResponse ofValidation(int status, String error, String message, String path,
                                              Map<String, String> fieldErrors) {
        return new ErrorResponse(status, error, message, path, fieldErrors);
    }
}
