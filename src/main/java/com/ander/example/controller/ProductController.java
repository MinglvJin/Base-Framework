package com.ander.example.controller;

import com.ander.baseframework.common.result.Result;
import com.ander.baseframework.logging.annotation.OperationLog;
import com.ander.baseframework.security.annotation.RequirePermission;
import com.ander.example.dto.ProductRequest;
import com.ander.example.dto.ProductResponse;
import com.ander.example.service.ProductService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @RequirePermission("PRODUCT:READ")
    @OperationLog(module = "Product", operation = "Query list")
    @GetMapping
    public Result<IPage<ProductResponse>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword) {
        return Result.success(productService.list(page, size, keyword));
    }

    @RequirePermission("PRODUCT:READ")
    @OperationLog(module = "Product", operation = "Query by ID")
    @GetMapping("/{id}")
    public Result<ProductResponse> getById(@PathVariable Long id) {
        return Result.success(productService.getById(id));
    }

    @RequirePermission("PRODUCT:CREATE")
    @OperationLog(module = "Product", operation = "Create")
    @PostMapping
    public Result<ProductResponse> create(@Valid @RequestBody ProductRequest request) {
        return Result.success(productService.create(request));
    }

    @RequirePermission("PRODUCT:UPDATE")
    @OperationLog(module = "Product", operation = "Update")
    @PutMapping("/{id}")
    public Result<ProductResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody ProductRequest request) {
        return Result.success(productService.update(id, request));
    }

    @RequirePermission("PRODUCT:DELETE")
    @OperationLog(module = "Product", operation = "Delete")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        productService.delete(id);
        return Result.success();
    }

    @RequirePermission("PRODUCT:UPDATE")
    @OperationLog(module = "Product", operation = "Toggle active")
    @PutMapping("/{id}/toggle-active")
    public Result<Void> toggleActive(@PathVariable Long id) {
        productService.toggleActive(id);
        return Result.success();
    }
}
