/*
 * Copyright (c) 2026 sales-agent 智能销售分析agent
 * All rights reserved.
 * Author: 陈斌
 * Create Date: 2026-03-12
 * Description:
 */
package com.salesagent.dto;

public record AnomalyDTO(
        String type,          // 异常类型
        String severity,      // HIGH / MEDIUM / LOW
        String subject,       // 异常主体（大区名/产品名/销售员名）
        String description,   // 异常描述
        String suggestion     // 处理建议
) {}