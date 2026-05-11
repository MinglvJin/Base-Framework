package com.ander.baseframework.common.exception;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class BusinessExceptionTest {

    @Test
    void shouldHoldErrorCode() {
        BusinessException ex = new BusinessException(CommonErrorCode.UNAUTHORIZED);
        assertThat(ex.getErrorCode()).isEqualTo(CommonErrorCode.UNAUTHORIZED);
    }

    @Test
    void message_shouldComeFromErrorCode() {
        BusinessException ex = new BusinessException(CommonErrorCode.FORBIDDEN);
        assertThat(ex.getMessage()).isEqualTo("Forbidden");
    }

    @Test
    void detail_shouldBeNullWhenNotProvided() {
        BusinessException ex = new BusinessException(CommonErrorCode.NOT_FOUND);
        assertThat(ex.getDetail()).isNull();
    }

    @Test
    void detail_shouldOverrideErrorMessage() {
        BusinessException ex = new BusinessException(CommonErrorCode.NOT_FOUND, "Custom detail message");
        assertThat(ex.getDetail()).isEqualTo("Custom detail message");
        assertThat(ex.getMessage()).isEqualTo("Custom detail message");
    }

    @Test
    void shouldBeRuntimeException() {
        BusinessException ex = new BusinessException(CommonErrorCode.UNKNOWN_ERROR);
        assertThat(ex).isInstanceOf(RuntimeException.class);
    }

    @Test
    void shouldBeThrowable() {
        assertThatThrownBy(() -> { throw new BusinessException(CommonErrorCode.INTERNAL_ERROR); })
                .isInstanceOf(BusinessException.class)
                .hasMessage("Internal error")
                .extracting("errorCode")
                .isEqualTo(CommonErrorCode.INTERNAL_ERROR);
    }

    @Test
    void detailPreservesStackTrace() {
        BusinessException ex = new BusinessException(CommonErrorCode.FORBIDDEN, "No access to resource X");
        Exception wrapper = new Exception("wrapper", ex);
        assertThat(wrapper.getCause()).isEqualTo(ex);
        assertThat(ex.getStackTrace()).isNotEmpty();
    }
}
