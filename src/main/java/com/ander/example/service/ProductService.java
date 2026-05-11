package com.ander.example.service;

import com.ander.baseframework.common.exception.BusinessException;
import com.ander.baseframework.common.exception.CommonErrorCode;
import com.ander.example.dto.ProductRequest;
import com.ander.example.dto.ProductResponse;
import com.ander.example.entity.Product;
import com.ander.example.mapper.ProductMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductMapper productMapper;

    public IPage<ProductResponse> list(int pageNum, int pageSize, String keyword) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<Product>()
                .like(keyword != null && !keyword.isBlank(), Product::getName, keyword)
                .orderByDesc(Product::getCreateTime);

        return productMapper.selectPage(new Page<>(pageNum, pageSize), wrapper)
                .convert(ProductResponse::from);
    }

    public ProductResponse getById(Long id) {
        Product product = findOrThrow(id);
        return ProductResponse.from(product);
    }

    @Transactional
    public ProductResponse create(ProductRequest request) {
        Product product = new Product();
        product.setName(request.name());
        product.setDescription(request.description());
        product.setPrice(request.price());
        product.setStock(request.stock());
        product.setActive(true);
        productMapper.insert(product);
        return ProductResponse.from(product);
    }

    @Transactional
    public ProductResponse update(Long id, ProductRequest request) {
        Product product = findOrThrow(id);
        product.setName(request.name());
        product.setDescription(request.description());
        product.setPrice(request.price());
        product.setStock(request.stock());
        productMapper.updateById(product);
        return ProductResponse.from(product);
    }

    @Transactional
    public void delete(Long id) {
        findOrThrow(id);
        productMapper.deleteById(id);
    }

    @Transactional
    public void toggleActive(Long id) {
        Product product = findOrThrow(id);
        product.setActive(!Boolean.TRUE.equals(product.getActive()));
        productMapper.updateById(product);
    }

    private Product findOrThrow(Long id) {
        Product product = productMapper.selectById(id);
        if (product == null) {
            throw new BusinessException(CommonErrorCode.NOT_FOUND, "Product not found: id=" + id);
        }
        return product;
    }
}
