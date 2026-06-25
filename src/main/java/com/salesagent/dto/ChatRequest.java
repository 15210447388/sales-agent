/*
 * Copyright (c) 2026 sales-agent 智能销售分析agent
 * All rights reserved.
 * Author: 陈斌
 * Create Date: 2026-03-13
 * Description:
 */
package com.salesagent.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChatRequest(
        @NotBlank(message = "sessionId 不能为空")
        @Size(max = 100)
        String sessionId,

        @NotBlank(message = "message 不能为空")
        @Size(max = 2000, message = "消息不能超过 2000 字")
        String message
) {}
