/*
 * Copyright (c) 2026 sales-agent 智能销售分析agent
 * All rights reserved.
 * Author: 陈斌
 * Create Date: 2026-03-12
 * Description:
 */
package com.salesagent.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record OrderSummaryDTO(
        String orderNo,
        String repName,
        String customerName,
        BigDecimal amount,
        String status,
        LocalDate orderDate
) {}