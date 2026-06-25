/*
 * Copyright (c) 2026 sales-agent 智能销售分析agent
 * All rights reserved.
 * Author: 陈斌
 * Create Date: 2026-03-12
 * Description:
 */
package com.salesagent.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.salesagent.entity.Product;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Optional;

/**
 * 产品仓储层
 */
@Mapper
public interface ProductRepository extends BaseMapper<Product> {

    Optional<Product> findBySkuCode(@Param("skuCode") String skuCode);

    List<Product> findByCategory(@Param("category")String category);

    List<Product> findByStatus(@Param("status")String status);
}