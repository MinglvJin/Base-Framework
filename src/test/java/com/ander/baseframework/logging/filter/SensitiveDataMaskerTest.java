package com.ander.baseframework.logging.filter;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class SensitiveDataMaskerTest {

    private final SensitiveDataMasker masker = new SensitiveDataMasker();

    @Test
    void shouldMaskPasswordInJson() {
        String result = masker.mask("{\"username\":\"admin\",\"password\":\"admin123\"}");
        assertThat(result).isEqualTo("{\"username\":\"admin\",\"password\":\"******\"}");
    }

    @Test
    void shouldMaskTokenInJson() {
        String result = masker.mask("{\"token\":\"eyJhbGciOiJIUzI1NiJ9.test\"}");
        assertThat(result).isEqualTo("{\"token\":\"******\"}");
    }

    @Test
    void shouldMaskSecretInJson() {
        String result = masker.mask("{\"secret\":\"my-secret-value\"}");
        assertThat(result).isEqualTo("{\"secret\":\"******\"}");
    }

    @Test
    void shouldMaskAuthorizationInJson() {
        String result = masker.mask("{\"authorization\":\"Bearer token123\"}");
        assertThat(result).isEqualTo("{\"authorization\":\"******\"}");
    }

    @Test
    void shouldMaskMultipleSensitiveFields() {
        String input = "{\"username\":\"admin\",\"password\":\"admin123\",\"token\":\"jwt-token\"}";
        String result = masker.mask(input);
        assertThat(result).isEqualTo("{\"username\":\"admin\",\"password\":\"******\",\"token\":\"******\"}");
    }

    @Test
    void shouldReturnNullForNullInput() {
        assertThat(masker.mask(null)).isNull();
    }

    @Test
    void shouldReturnBlankForBlankInput() {
        assertThat(masker.mask("")).isEqualTo("");
        assertThat(masker.mask("   ")).isEqualTo("   ");
    }

    @Test
    void shouldNotModifyNonSensitiveJson() {
        String input = "{\"username\":\"admin\",\"role\":\"admin\"}";
        String result = masker.mask(input);
        assertThat(result).isEqualTo(input);
    }

    @Test
    void shouldMaskPasswordCaseInsensitively() {
        String result = masker.mask("{\"Password\":\"secret123\"}");
        assertThat(result).isEqualTo("{\"Password\":\"******\"}");
    }
}
