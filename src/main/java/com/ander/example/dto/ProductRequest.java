package com.ander.example.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record ProductRequest(
    @NotBlank(message = "商品名称不能为空")
    @Size(max = 100, message = "商品名称不能超过100字")
    String name,

    @Size(max = 500, message = "描述不能超过500字")
    String description,

    @NotNull(message = "价格不能为空")
    @DecimalMin(value = "0.01", message = "价格必须大于0")
    BigDecimal price,

    @NotNull(message = "库存不能为空")
    @Min(value = 0, message = "库存不能为负数")
    Integer stock
) {}
