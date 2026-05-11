package com.ander.baseframework.logging.filter;

import org.springframework.web.bind.annotation.*;

@RestController
class AccessLogTestController {

    @GetMapping("/test/access")
    public String getAccess() {
        return "ok";
    }

    @GetMapping("/test/access-with-query")
    public String getWithQuery() {
        return "ok";
    }

    @PostMapping("/test/access-body")
    public String postBody(@RequestBody String body) {
        return "echo: " + body;
    }
}
