package com.ander.example.dto;

import com.ander.example.entity.Product;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ProductResponse(
    Long id,
    String name,
    String description,
    BigDecimal price,
    Integer stock,
    Boolean active,
    LocalDateTime createTime,
    LocalDateTime updateTime
) {
    public static ProductResponse from(Product p) {
        return new ProductResponse(
            p.getId(), p.getName(), p.getDescription(),
            p.getPrice(), p.getStock(), p.getActive(),
            p.getCreateTime(), p.getUpdateTime()
        );
    }
}
