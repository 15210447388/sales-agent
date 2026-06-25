/*
 * Copyright (c) 2026 sales-agent 智能销售分析agent
 * All rights reserved.
 * Author: 陈斌
 * Create Date: 2026-03-13
 * Description:
 */
package com.salesagent.entity;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class SelectObject {

    private Long repId;
    private Long regionId;
    private Long productId;
    private Long refunded;
    private Long countTotal;
    private BigDecimal total;
    private Integer qty;
    private String month;
    private Integer orderCount;

}
