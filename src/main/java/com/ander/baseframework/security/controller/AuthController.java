package com.ander.baseframework.security.controller;

import com.ander.baseframework.common.exception.BusinessException;
import com.ander.baseframework.common.exception.CommonErrorCode;
import com.ander.baseframework.common.result.Result;
import com.ander.baseframework.logging.annotation.OperationLog;
import com.ander.baseframework.security.dto.LoginRequest;
import com.ander.baseframework.security.dto.LoginResponse;
import com.ander.baseframework.security.entity.User;
import com.ander.baseframework.security.jwt.JwtTokenProvider;
import com.ander.baseframework.security.mapper.PermissionMapper;
import com.ander.baseframework.security.mapper.UserMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.Set;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserMapper userMapper;
    private final PermissionMapper permissionMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    @OperationLog(module = "Auth", operation = "Login")
    @PostMapping("/login")
    public Result<LoginResponse> login(@RequestBody LoginRequest request) {
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, request.username()));

        if (user == null || !passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new BusinessException(CommonErrorCode.UNAUTHORIZED, "Invalid username or password");
        }

        if (!Boolean.TRUE.equals(user.getEnabled())) {
            throw new BusinessException(CommonErrorCode.FORBIDDEN, "Account is disabled");
        }

        Set<String> permissions = permissionMapper.selectPermissionCodesByUserId(user.getId());
        if (permissions == null) {
            permissions = Collections.emptySet();
        }

        String token = jwtTokenProvider.createToken(user.getId(), user.getUsername(), permissions);
        return Result.success(new LoginResponse(token, user.getId(), user.getUsername()));
    }
}
