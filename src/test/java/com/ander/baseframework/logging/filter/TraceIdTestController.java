package com.ander.baseframework.logging.filter;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
class TraceIdTestController {
    @GetMapping("/test/trace")
    public String trace() {
        return "ok";
    }
}
