///*
// * Copyright (c) 2026 sales-agent 智能销售分析agent
// * All rights reserved.
// * Author: 陈斌
// * Create Date: 2026-03-12
// * Description:
// */
//package com.salesagent.controller;
//
//import com.salesagent.tools.*;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.web.bind.annotation.*;
//
//@RestController
//@RequestMapping("/test/tool")
//public class ToolTestController {
//
//    @Autowired
//    private SalesQueryTool salesQueryTool;
//
//    @Autowired
//    private SalesSummaryTool salesSummaryTool;
//
//    @Autowired
//    private SalesTrendTool salesTrendTool;
//
//    @Autowired
//    private ChartGeneratorTool chartGeneratorTool;
//
//    @Autowired
//    private AnomalyDetectionTool anomalyDetectionTool;
//
//    record QueryRequest(String startDate, String endDate,
//                        String regionName, String repName, int limit) {}
//
//    /**
//     * 查询工具类测试
//     * @param req
//     * @return
//     */
//    @PostMapping("/query-orders")
//    public String queryOrders(@RequestBody QueryRequest req) {
//        return salesQueryTool.queryOrders(
//                req.startDate(), req.endDate(), req.regionName(), req.repName(), req.limit());
//    }
//
//    // -------- 统计和排名工具类测试 --------
//    record RankRequest(String startDate, String endDate, String regionName, int topN) {}
//    record RangeRequest(String startDate, String endDate) {}
//    record ProductRankRequest(String startDate, String endDate, int topN) {}
//
//    @PostMapping("/top-reps")
//    public String topReps(@RequestBody RankRequest req) {
//        return salesSummaryTool.getTopReps(
//                req.startDate(), req.endDate(), req.regionName(), req.topN());
//    }
//
//    @PostMapping("/region-ranking")
//    public String regionRanking(@RequestBody RangeRequest req) {
//        return salesSummaryTool.getRegionRanking(req.startDate(), req.endDate());
//    }
//
//    @PostMapping("/top-products")
//    public String topProducts(@RequestBody ProductRankRequest req) {
//        return salesSummaryTool.getTopProducts(req.startDate(), req.endDate(), req.topN());
//    }
//
//    // -------- 趋势分析统计测试 --------
//    record MomRequest(String currentStart, String currentEnd,
//                      String prevStart, String prevEnd, String regionName) {}
//    record YoyRequest(String startDate, String endDate, String regionName) {}
//    record TrendRequest(int months, String regionName) {}
//
//    @PostMapping("/month-over-month")
//    public String monthOverMonth(@RequestBody MomRequest req) {
//        return salesTrendTool.calcMonthOverMonth(
//                req.currentStart(), req.currentEnd(),
//                req.prevStart(), req.prevEnd(), req.regionName());
//    }
//
//    @PostMapping("/year-over-year")
//    public String yearOverYear(@RequestBody YoyRequest req) {
//        return salesTrendTool.calcYearOverYear(
//                req.startDate(), req.endDate(), req.regionName());
//    }
//
//    @PostMapping("/monthly-trend")
//    public String monthlyTrend(@RequestBody TrendRequest req) {
//        return salesTrendTool.getMonthlyTrend(req.months(), req.regionName());
//    }
//
//    // -------- 图表数据工具测试 --------
//    record LineChartRequest(int months, String regionName, String title) {}
//    record BarChartRequest(String dimension, String startDate, String endDate, String title) {}
//    record PieChartRequest(String dimension, String startDate, String endDate, String title) {}
//
//    @PostMapping("/line-chart")
//    public String lineChart(@RequestBody LineChartRequest req) {
//        return chartGeneratorTool.generateLineChart(req.months(), req.regionName(), req.title());
//    }
//
//    @PostMapping("/bar-chart")
//    public String barChart(@RequestBody BarChartRequest req) {
//        return chartGeneratorTool.generateBarChart(
//                req.dimension(), req.startDate(), req.endDate(), req.title());
//    }
//
//    @PostMapping("/pie-chart")
//    public String pieChart(@RequestBody PieChartRequest req) {
//        return chartGeneratorTool.generatePieChart(
//                req.dimension(), req.startDate(), req.endDate(), req.title());
//    }
//
//    // -------- 异常检测 --------
//    @PostMapping("/detect-anomalies")
//    public String detectAnomalies() {
//        return anomalyDetectionTool.detectAllAnomalies();
//    }
//}