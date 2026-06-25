/*
 * Copyright (c) 2026 sales-agent 智能销售分析agent
 * All rights reserved.
 * Author: 陈斌
 * Create Date: 2026-03-12
 * Description:
 */
package com.salesagent.service;


import com.salesagent.dto.MonthlyTrendDTO;
import com.salesagent.dto.ProductSalesDTO;
import com.salesagent.dto.RegionSalesDTO;
import com.salesagent.dto.RepSalesDTO;
import com.salesagent.entity.SalesOrder;
import com.salesagent.entity.SelectObject;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface ISalesQueryService {

    /**
     * 查询指定时段的订单列表
     * 权限过滤由调用方（工具层）传入 regionId / repId 参数决定
     */
    public List<SalesOrder> queryOrders(Long repId, Long regionId,
                                        LocalDate start, LocalDate end);

    /**
     * 查询销售总额
     */
    public BigDecimal queryTotalAmount(Long regionId, LocalDate start, LocalDate end);


    /**
     * 销售员业绩排名
     *
     * @param start
     * @param end
     * @param topN
     * @return
     */
    public List<RepSalesDTO> queryRepRanking(LocalDate start, LocalDate end, int topN);

    /**
     * 大区业绩排名
     *
     * @param start
     * @param end
     * @return
     */
    public List<RegionSalesDTO> queryRegionRanking(LocalDate start, LocalDate end);

    /**
     * 产品销售排名
     *
     * @param start
     * @param end
     * @param topN
     * @return
     */
    public List<ProductSalesDTO> queryProductRanking(LocalDate start, LocalDate end, int topN);

    /**
     * 月度趋势数据（近 N 个月）
     */
    public List<MonthlyTrendDTO> queryMonthlyTrend(Long regionId, int months);

    /**
     * 计算环比增长率（当期 vs 上期）
     */
    public BigDecimal calcGrowthRate(BigDecimal current, BigDecimal previous);

    /**
     * 查询产品最后一次出单日期
     */
    public LocalDate queryLastOrderDate(Long productId);

    /**
     * 查询大区在指定时段内的订单数
     */
    public Long queryOrderCount(Long regionId, LocalDate start, LocalDate end);

    /**
     * 查询所有销售员退单率
     */
    public List<SelectObject> queryRefundRates(LocalDate start, LocalDate end);

    String getRepName(Long repId);

    String getRegionName(Long regionId);

    Long getRegionIdByName(String regionName);

    Long getRepIdByName(String repName);

    LocalDate queryLastOrderDateByRegion(Long id, Long filterRegionId);

    List<SelectObject> queryRefundRatesByRegion(LocalDate start, LocalDate end, Long filterRegionId);

    BigDecimal queryTotalAmountByRep(Long id, LocalDate curStart, LocalDate today);

    long queryRefundCountByRep(Long repId, LocalDate start, LocalDate end);

    long queryOrderCountByRep(Long repId, LocalDate start, LocalDate end);
}
