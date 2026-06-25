/*
 * Copyright (c) 2026 sales-agent 智能销售分析agent
 * All rights reserved.
 * Author: 陈斌
 * Create Date: 2026-03-12
 * Description:
 */
package com.salesagent.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.salesagent.dto.MonthlyTrendDTO;
import com.salesagent.dto.ProductSalesDTO;
import com.salesagent.dto.RegionSalesDTO;
import com.salesagent.dto.RepSalesDTO;
import com.salesagent.entity.*;
import com.salesagent.repository.ProductRepository;
import com.salesagent.repository.SalesOrderRepository;
import com.salesagent.repository.SalesRegionRepository;
import com.salesagent.repository.SalesRepRepository;
import com.salesagent.security.UserContext;
import com.salesagent.service.ISalesQueryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class SalesQueryServiceImpl implements ISalesQueryService {

    // 产品reposity
    @Autowired
    private ProductRepository productRepository;
    // 销售订单reposity
    @Autowired
    private SalesOrderRepository salesOrderRepository;
    // 区域信息reposity
    @Autowired
    private SalesRegionRepository salesRegionRepository;

    // 销售员信息reposity
    @Autowired
    private SalesRepRepository salesRepRepository;

    //=====================================
    // 基础查询
    //=====================================

    /**
     * 查询指定时段的订单列表
     * 权限过滤由调用方（工具层）传入 regionId / repId 参数决定
     */
    @Override
    public List<SalesOrder> queryOrders(Long repId, Long regionId, LocalDate start, LocalDate end) {
        UserContext.UserInfo currentUser = UserContext.get();

        if (currentUser != null) {
            if ("SALES_REP".equals(currentUser.role())) {
                // 普通销售员只能查自己的订单
                repId = currentUser.repId();
            } else if ("SALES_MANAGER".equals(currentUser.role())) {
                // 主管只能查本大区（若传入的 regionId 不是自己管辖的大区，强制覆盖）
                if (regionId == null || !regionId.equals(currentUser.regionId())) {
                    regionId = currentUser.regionId();
                }
            }
            // SALES_DIRECTOR：不限制，查询范围由传入参数决定
        }
        // 根据区域ID 或者销售员ID查询订单
        if (repId != null) {
            return salesOrderRepository.findByRepIdAndOrderDateBetween(repId, start, end);
        }
        if (regionId != null) {
            return salesOrderRepository.findByRegionIdAndOrderDateBetween(regionId, start, end);
        }
        // 全量查询(只有SALES_DEIRECTOR) 才会走这里老总最大权限
        QueryWrapper<SalesOrder> wrapper = new QueryWrapper<>();
        // valid_start 是数据库datetime字段
        wrapper.ge("order_date", start) // >= 开始时间
                .le("order_date", end);    // <= 结束时间
        return salesOrderRepository.selectList(wrapper);
    }

    /**
     * 查询销售总额
     */
    @Override
    public BigDecimal queryTotalAmount(Long regionId, LocalDate start, LocalDate end) {
        if (regionId != null) {
            return salesOrderRepository.sumAmountByRegion(regionId, start, end);
        }

        // 全量查询(只有SALES_DEIRECTOR) 才会走这里老总最大权限
        QueryWrapper<SalesOrder> wrapper = new QueryWrapper<>();
        // valid_start 是数据库datetime字段
        wrapper.ge("order_date", start) // >= 开始时间
                .le("order_date", end);    // <= 结束时间
        wrapper.eq("status", "COMPLETED");
        return salesOrderRepository.selectList(wrapper).stream().map(SalesOrder::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    // ============================
    // 排名查询
    //=============================

    /**
     * 销售员业绩排名
     * @param start
     * @param end
     * @param topN
     * @return
     */
    @Override
    // 排名数据缓存 5 分钟
    @Cacheable(value = "rep-ranking",
            key = "#start.toString() + '_' + #end.toString() + '_' + #topN")
    public List<RepSalesDTO> queryRepRanking(LocalDate start, LocalDate end, int topN) {
        // 各销售员业绩排名
        List<SelectObject> raw = salesOrderRepository.findRepRanking(start,end);

        Map<Long, SalesRep> repMap = salesRepRepository.selectList(null).stream()
                .collect(Collectors.toMap(SalesRep::getId, r -> r));

        Map<Long, String> regionNameMap = salesRegionRepository.selectList(null).stream()
                .collect(Collectors.toMap(r -> r.getId(), r -> r.getName()));

        List<RepSalesDTO> result = new ArrayList<>();
        for (SelectObject row : raw) {
            Long repId = row.getRepId();
            BigDecimal total = row.getTotal();
            SalesRep rep = repMap.get(repId);
            if (rep == null) continue;

            String regionName = regionNameMap.getOrDefault(rep.getRegionId(), "未知");
            result.add(new RepSalesDTO(repId, rep.getName(), rep.getRegionId(),
                    regionName, total, 0));

            if (result.size() >= topN) break;
        }
        return result;
    }

    @Override
    @Cacheable(value = "region-ranking",
            key = "#start.toString() + '_' + #end.toString()")
    public List<RegionSalesDTO> queryRegionRanking(LocalDate start, LocalDate end) {
        List<SelectObject> raw = salesOrderRepository.findRegionRanking(start, end);
        Map<Long, String> regionNameMap = salesRegionRepository.selectList(null).stream()
                .collect(Collectors.toMap(r -> r.getId(), r -> r.getName()));

        return raw.stream().map(row -> {
            Long regionId = row.getRegionId();
            BigDecimal total = row.getTotal();
            String regionName = regionNameMap.getOrDefault(regionId, "未知");
            return new RegionSalesDTO(regionId, regionName, total, 0, BigDecimal.ZERO);
        }).collect(Collectors.toList());
    }

    /**
     * 产品销售排名
     * @param start
     * @param end
     * @param topN
     * @return
     */
    @Override
    public List<ProductSalesDTO> queryProductRanking(LocalDate start, LocalDate end, int topN) {
        List<SelectObject> raw = salesOrderRepository.findProductRanking(start, end);

        Map<Long, Product> productMap = productRepository.selectList(null).stream()
                .collect(Collectors.toMap(p -> p.getId(), p -> p));

        List<ProductSalesDTO> result = new ArrayList<>();
        for (SelectObject row : raw) {
            Long productId = row.getProductId();
            BigDecimal total = row.getTotal();
            Integer qty = row.getQty();
            Product p = productMap.get(productId);
            if (p == null) continue;
            result.add(new ProductSalesDTO(productId, p.getSkuCode(), p.getName(),
                    p.getCategory(), total, qty));
            if (result.size() >= topN) break;
        }
        return result;
    }



    // ============================================================
    // 趋势分析
    // ============================================================

    /**
     * 月度趋势数据（近 N 个月）
     */
    @Override
    @Cacheable(value = "monthly-trend",
            key = "(#regionId == null ? 'all' : #regionId.toString()) + '_' + #months")
    public List<MonthlyTrendDTO> queryMonthlyTrend(Long regionId, int months) {
        LocalDate end = LocalDate.now();
        LocalDate start = end.minusMonths(months).withDayOfMonth(1);

        List<SelectObject> raw = salesOrderRepository.findMonthlyTrend(regionId, start, end);
        return raw.stream().map(row -> new MonthlyTrendDTO(
                row.getMonth(),
                row.getTotal(),
                row.getOrderCount()
        )).collect(Collectors.toList());
    }

    /**
     * 计算环比增长率（当期 vs 上期）
     */
    @Override
    public BigDecimal calcGrowthRate(BigDecimal current, BigDecimal previous) {
        if (previous == null || previous.compareTo(BigDecimal.ZERO) == 0) {
            return null; // 上期为零，无法计算
        }
        return current.subtract(previous)
                .divide(previous, 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100))
                .setScale(2, RoundingMode.HALF_UP);
    }

    // ============================================================
    // 异常检测辅助
    // ============================================================

    /**
     * 查询产品最后一次出单日期
     */
    @Override
    public LocalDate queryLastOrderDate(Long productId) {
        return salesOrderRepository.findLastOrderDateByProduct(productId);
    }

    /**
     * 查询大区在指定时段内的订单数
     */
    @Override
    public Long queryOrderCount(Long regionId, LocalDate start, LocalDate end) {
        return salesOrderRepository.countCompletedByRegion(regionId, start, end);

    }

    /**
     * 查询所有销售员退单率
     */
    @Override
    public List<SelectObject> queryRefundRates(LocalDate start, LocalDate end) {
        return salesOrderRepository.findRefundRateByRep(start, end);
    }

    // ============================================================
    // 辅助查询（名称解析）
    // ============================================================

    @Override
    public String getRepName(Long repId) {
        QueryWrapper<SalesRep> wrapper = new QueryWrapper<>();
        wrapper.ge("id", repId);
        SalesRep salesRep =  salesRepRepository.selectOne(wrapper);
        if(Objects.isNull(salesRep)) {
            return "未知销售员";
        }
        return salesRep.getName();
    }

    @Override
    public String getRegionName(Long regionId) {
        QueryWrapper<SalesRegion> wrapper = new QueryWrapper<>();
        wrapper.ge("id", regionId);
       SalesRegion salesRegion =  salesRegionRepository.selectOne(wrapper);
       if(Objects.isNull(salesRegion)) {
           return "未知大区";
       }
        return salesRegion.getName();
    }

    @Override
    @Cacheable(value = "region-meta", key = "#regionName")
    public Long getRegionIdByName(String regionName) {
        return salesRegionRepository.findByName(regionName)
                .map(r -> r.getId())
                .orElse(null);
    }

    @Override
    public Long getRepIdByName(String repName) {
        return salesRepRepository.findByName(repName)
                .map(SalesRep::getId)
                .orElse(null);
    }

    @Override
    public LocalDate queryLastOrderDateByRegion(Long productId, Long regionId) {
        return salesOrderRepository.findLastOrderDateByProductAndRegion(productId, regionId);

    }

    @Override
    public List<SelectObject> queryRefundRatesByRegion(LocalDate start, LocalDate end, Long regionId) {
        return salesOrderRepository.findRefundRateByRepAndRegion(start, end, regionId);

    }

    @Override
    public BigDecimal queryTotalAmountByRep(Long repId, LocalDate start, LocalDate today) {
        return salesOrderRepository.sumAmountByRep(repId, start, today);

    }

    /**
     * 单个销售员的退单数
     */
    public long queryRefundCountByRep(Long repId, LocalDate start, LocalDate end) {
        return salesOrderRepository.countRefundedByRep(repId, start, end);
    }

    /**
     * 单个销售员的订单总数
     */
    public long queryOrderCountByRep(Long repId, LocalDate start, LocalDate end) {
        return salesOrderRepository.countByRepId(repId, start, end);
    }



}
