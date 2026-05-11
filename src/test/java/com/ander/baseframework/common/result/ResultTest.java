package com.ander.baseframework.common.result;

import com.ander.baseframework.common.exception.CommonErrorCode;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ResultTest {

    @Test
    void success_shouldReturnResultWithCode200() {
        Result<Void> result = Result.success();
        assertThat(result.code()).isEqualTo(200);
        assertThat(result.message()).isEqualTo("Success");
        assertThat(result.data()).isNull();
        assertThat(result.detail()).isNull();
        assertThat(result.timestamp()).isPositive();
    }

    @Test
    void success_withData_shouldCarryData() {
        Result<String> result = Result.success("hello");
        assertThat(result.code()).isEqualTo(200);
        assertThat(result.data()).isEqualTo("hello");
    }

    @Test
    void success_withNullData_shouldNotThrow() {
        Result<String> result = Result.success(null);
        assertThat(result.code()).isEqualTo(200);
        assertThat(result.data()).isNull();
    }

    @Test
    void failure_shouldUseErrorCodeFields() {
        Result<Void> result = Result.failure(CommonErrorCode.NOT_FOUND);
        assertThat(result.code()).isEqualTo(4004);
        assertThat(result.message()).isEqualTo("Not found");
        assertThat(result.detail()).isEqualTo("Resource not found");
        assertThat(result.data()).isNull();
    }

    @Test
    void failure_withDetailOverride_shouldUseProvidedDetail() {
        Result<Void> result = Result.failure(CommonErrorCode.NOT_FOUND, "User 42 not found in DB");
        assertThat(result.code()).isEqualTo(4004);
        assertThat(result.detail()).isEqualTo("User 42 not found in DB");
    }

    @Test
    void failure_withNullDetail_shouldFallbackToErrorCodeDetail() {
        Result<Void> result = Result.failure(CommonErrorCode.INTERNAL_ERROR, null);
        assertThat(result.code()).isEqualTo(5000);
        assertThat(result.detail()).isNull();
    }

    @Test
    void success_timestampShouldBeRecent() {
        long before = System.currentTimeMillis();
        Result<Void> result = Result.success();
        long after = System.currentTimeMillis();
        assertThat(result.timestamp()).isBetween(before, after + 1);
    }

    @Test
    void recordsWithSameValues_shouldBeEqual() {
        Result<String> r1 = new Result<>(200, "ok", "data", null, 1000L);
        Result<String> r2 = new Result<>(200, "ok", "data", null, 1000L);
        assertThat(r1).isEqualTo(r2);
        assertThat(r1.hashCode()).isEqualTo(r2.hashCode());
    }

    @Test
    void recordsWithDifferentValues_shouldNotBeEqual() {
        Result<String> r1 = new Result<>(200, "ok", null, null, 1000L);
        Result<String> r2 = new Result<>(500, "error", null, null, 1000L);
        assertThat(r1).isNotEqualTo(r2);
    }

    @Test
    void allErrorCodes_shouldHaveUniqueCodes() {
        CommonErrorCode[] values = CommonErrorCode.values();
        long distinctCount = java.util.Arrays.stream(values)
                .map(CommonErrorCode::getCode)
                .distinct()
                .count();
        assertThat(distinctCount).isEqualTo(values.length);
    }

    @Test
    void allErrorCodes_shouldHaveNonBlankMessages() {
        for (CommonErrorCode ec : CommonErrorCode.values()) {
            assertThat(ec.getMessage()).isNotBlank();
        }
    }

    @Test
    void allErrorCodes_shouldHaveNonBlankDetails() {
        for (CommonErrorCode ec : CommonErrorCode.values()) {
            assertThat(ec.getDetail()).isNotBlank();
        }
    }
}
