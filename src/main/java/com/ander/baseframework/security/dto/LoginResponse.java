package com.ander.baseframework.security.dto;

public record LoginResponse(String token, Long userId, String username) {}
