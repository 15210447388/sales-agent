/*
 * Copyright (c) 2026 sales-agent 智能销售分析agent
 * All rights reserved.
 * Author: 陈斌
 * Create Date: 2026-03-12
 * Description:
 */
package com.salesagent.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.salesagent.entity.SalesOrder;
import com.salesagent.entity.SelectObject;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 销售订单仓储层
 */
@Mapper
public interface SalesOrderRepository extends BaseMapper<SalesOrder> {

    // 按销售员查
    List<SalesOrder> findByRepIdAndOrderDateBetween(@Param("repId") Long repId,
                                                    @Param("start") LocalDate start,
                                                    @Param("end") LocalDate end);

    // 按大区查
    List<SalesOrder> findByRegionIdAndOrderDateBetween(@Param("regionId") Long regionId,
                                                       @Param("start") LocalDate start,
                                                       @Param("end") LocalDate end);

    // 按产品查
    List<SalesOrder> findByProductIdAndOrderDateBetween(@Param("productId") Long productId,
                                                        @Param("start") LocalDate start,
                                                        @Param("end") LocalDate end);

    // 某大区某时段的完成订单总金额
    BigDecimal sumAmountByRegion(@Param("regionId") Long regionId,
                                 @Param("start") LocalDate start,
                                 @Param("end") LocalDate end);

    // 某销售员某时段的完成订单总金额
    BigDecimal sumAmountByRep(@Param("repId") Long repId,
                              @Param("start") LocalDate start,
                              @Param("end") LocalDate end);

    // 各销售员业绩排名
    List<SelectObject> findRepRanking(@Param("start") LocalDate start,
                                  @Param("end") LocalDate end);

    // 各大区业绩排名
    List<SelectObject> findRegionRanking(@Param("start") LocalDate start,
                                         @Param("end") LocalDate end);

    // 各产品销售排名
    List<SelectObject> findProductRanking(@Param("start") LocalDate start,
                                      @Param("end") LocalDate end);

    // 月度汇总（用于趋势分析）
    List<SelectObject> findMonthlyTrend(@Param("regionId") Long regionId,
                                    @Param("start") LocalDate start,
                                    @Param("end") LocalDate end);

    // 产品最近一次出单日期（用于预警）
    LocalDate findLastOrderDateByProduct(@Param("productId") Long productId);

    // 某销售员的退单率统计
    List<SelectObject> findRefundRateByRep(@Param("start") LocalDate start,
                                       @Param("end") LocalDate end);

    // 某大区某时段的订单数（用于异常检测）
    Long countCompletedByRegion(@Param("regionId") Long regionId,
                                @Param("start") LocalDate start,
                                @Param("end") LocalDate end);

    /**
     * 按大区过滤的退单率统计
     * @param productId
     * @param regionId
     * @return
     */
    LocalDate findLastOrderDateByProductAndRegion(@Param("productId") Long productId, @Param("regionId") Long regionId);

    /**
     * 按大区过滤的产品最后出单日期
     * @param start
     * @param end
     * @param regionId
     * @return
     */
    List<SelectObject> findRefundRateByRepAndRegion(@Param("start") LocalDate start, @Param("end") LocalDate end, @Param("regionId") Long regionId);

    /**
     * 单个销售员的退单数
     * @param repId
     * @param start
     * @param end
     * @return
     */
    long countRefundedByRep(@Param("repId") Long repId, @Param("start") LocalDate start, @Param("end") LocalDate end);

    /**
     * 单个销售员的订单总数
     * @param repId
     * @param start
     * @param end
     * @return
     */
    long countByRepId(@Param("repId") Long repId, @Param("start") LocalDate start, @Param("end") LocalDate end);

}