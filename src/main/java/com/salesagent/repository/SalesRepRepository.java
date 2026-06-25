/*
 * Copyright (c) 2026 sales-agent 智能销售分析agent
 * All rights reserved.
 * Author: 陈斌
 * Create Date: 2026-03-12
 * Description:
 */
package com.salesagent.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.salesagent.entity.SalesRep;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Optional;

/**
 * 销售员仓储层
 */
@Mapper
public interface SalesRepRepository extends BaseMapper<SalesRep> {

    List<SalesRep> findByRegionId(@Param("regionId") Long regionId);

    List<SalesRep> findByRole(@Param("role") String role);

    Optional<SalesRep> findByName(@Param("name") String name);

    List<SalesRep> findByRoleAndRegionId(@Param("role") String role, @Param("regionId") Long filterRegionId);
}