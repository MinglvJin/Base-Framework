package com.ander.baseframework.security.controller;

import com.ander.baseframework.common.result.Result;
import com.ander.baseframework.security.annotation.RequirePermission;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/test")
public class TestController {

    @GetMapping("/public")
    public Result<String> publicEndpoint() {
        return Result.success("This endpoint does not require authentication");
    }

    @RequirePermission("USER:READ")
    @GetMapping("/protected")
    public Result<String> protectedEndpoint() {
        return Result.success("You have USER:READ permission");
    }

    @RequirePermission("USER:DELETE")
    @DeleteMapping("/admin")
    public Result<String> adminEndpoint() {
        return Result.success("You have USER:DELETE permission");
    }
}
