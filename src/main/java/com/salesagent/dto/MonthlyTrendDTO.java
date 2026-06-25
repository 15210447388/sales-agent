/*
 * Copyright (c) 2026 sales-agent 智能销售分析agent
 * All rights reserved.
 * Author: 陈斌
 * Create Date: 2026-03-12
 * Description:
 */
package com.salesagent.dto;

import java.math.BigDecimal;

public record MonthlyTrendDTO(
        String month,           // 格式：2024-11
        BigDecimal totalAmount,
        Integer orderCount
) {
}