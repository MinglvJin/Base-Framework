package com.ander.baseframework.common.result;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.Instant;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record Result<T>(
    int code,
    String message,
    T data,
    String detail,
    long timestamp
) {
    static final int SUCCESS_CODE = 200;
    static final String SUCCESS_MESSAGE = "Success";

    public static <T> Result<T> success() {
        return new Result<>(SUCCESS_CODE, SUCCESS_MESSAGE, null, null, now());
    }

    public static <T> Result<T> success(T data) {
        return new Result<>(SUCCESS_CODE, SUCCESS_MESSAGE, data, null, now());
    }

    public static <T> Result<T> failure(com.ander.baseframework.common.exception.ErrorCode errorCode) {
        return new Result<>(errorCode.getCode(), errorCode.getMessage(), null, errorCode.getDetail(), now());
    }

    public static <T> Result<T> failure(com.ander.baseframework.common.exception.ErrorCode errorCode, String detail) {
        return new Result<>(errorCode.getCode(), errorCode.getMessage(), null, detail, now());
    }

    private static long now() {
        return Instant.now().toEpochMilli();
    }
}
