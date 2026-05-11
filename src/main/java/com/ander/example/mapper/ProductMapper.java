package com.ander.example.mapper;

import com.ander.example.entity.Product;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ProductMapper extends BaseMapper<Product> {
    // BaseMapper 自带 CRUD、分页、Lambda 查询，无需写任何 SQL
}
