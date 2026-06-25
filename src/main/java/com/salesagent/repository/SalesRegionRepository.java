/*
 * Copyright (c) 2026 sales-agent 智能销售分析agent
 * All rights reserved.
 * Author: 陈斌
 * Create Date: 2026-03-12
 * Description:
 */
package com.salesagent.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.salesagent.entity.SalesRegion;
import org.apache.ibatis.annotations.Mapper;

import java.util.Optional;

/**
 * 区域仓储层
 */
@Mapper
public interface SalesRegionRepository extends BaseMapper<SalesRegion> {

    Optional<SalesRegion> findByName(String name);
}