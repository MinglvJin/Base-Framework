package com.ander.baseframework.web.handler;

import com.ander.baseframework.common.exception.BusinessException;
import com.ander.baseframework.common.exception.CommonErrorCode;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/test/exception")
public class TestExceptionController {

    @GetMapping("/business")
    public String throwBusiness() {
        throw new BusinessException(CommonErrorCode.UNAUTHORIZED, "test detail");
    }

    @GetMapping("/business-no-detail")
    public String throwBusinessNoDetail() {
        throw new BusinessException(CommonErrorCode.FORBIDDEN);
    }

    @PostMapping("/validation")
    public String validation(@Valid @RequestBody TestBody body) {
        return body.name();
    }

    @GetMapping("/missing-param")
    public String missingParam(@RequestParam("required") String required) {
        return required;
    }

    @GetMapping("/type-mismatch")
    public String typeMismatch(@RequestParam("num") Integer num) {
        return String.valueOf(num);
    }

    @GetMapping("/unknown")
    public String throwUnknown() {
        throw new RuntimeException("Something went wrong");
    }

    public record TestBody(
        @NotBlank(message = "name is required") String name,
        @NotNull(message = "age is required") Integer age
    ) {}
}
