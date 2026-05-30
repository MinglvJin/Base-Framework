package com.ander.baseframework.logging.filter;

import java.util.List;

final class SensitiveDataMasker {

    private static final List<String> SENSITIVE_FIELDS = List.of(
            "password", "token", "secret", "authorization"
    );

    String mask(String text) {
        if (text == null || text.isBlank()) {
            return text;
        }
        String masked = text;
        for (String field : SENSITIVE_FIELDS) {
            masked = masked.replaceAll(
                    "(?i)(\"" + field + "\"\\s*:\\s*\")([^\"]*)(\")",
                    "$1******$3");
        }
        return masked;
    }
}
