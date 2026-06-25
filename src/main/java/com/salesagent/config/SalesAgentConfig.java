/*
 * Copyright (c) 2026 sales-agent 智能销售分析agent
 * All rights reserved.
 * Author: 陈斌
 * Create Date: 2026-03-13
 * Description:
 */
package com.salesagent.config;

import com.salesagent.agent.SalesAgent;
import com.salesagent.tools.SalesQueryTool;
import com.salesagent.tools.SalesSummaryTool;
import com.salesagent.tools.SalesTrendTool;
import com.salesagent.tools.AnomalyDetectionTool;
import com.salesagent.tools.ChartGeneratorTool;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.StreamingChatModel;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.store.memory.chat.ChatMemoryStore;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class SalesAgentConfig {

    /**
     * 同步输出
     */
    @Autowired
    private ChatModel chatLanguageModel;

    /**
     * 流式输出-sse
     */
    @Autowired
    private StreamingChatModel streamingChatModel;

    /**
     * 数据查询工具
     */
    @Autowired
    private SalesQueryTool salesQueryTool;

    /**
     * 统计和排名工具
     */
    @Autowired
    private SalesSummaryTool salesSummaryTool;

    /**
     * 同比环和趋势分析工具
     */
    @Autowired
    private SalesTrendTool salesTrendTool;

    /**
     * 图标生成工具
     */
    @Autowired
    private ChartGeneratorTool chartGeneratorTool;

    /**
     * 异常检测工具
     */
    @Autowired
    private AnomalyDetectionTool anomalyDetectionTool;

    @Autowired
    private ChatMemoryStore chatMemoryStore;

    @Bean
    public SalesAgent salesAgent() {
        return AiServices.builder(SalesAgent.class)
                .chatModel(chatLanguageModel)
                .streamingChatModel(streamingChatModel)
                .tools(salesQueryTool,
                        salesSummaryTool,
                        salesTrendTool,
                        chartGeneratorTool,
                        anomalyDetectionTool)
                .beforeToolExecution(exec-> log.info("工具调用开始|工具：{} 参数{}",exec.request().name(),exec.request().arguments()))
                .afterToolExecution(exec-> log.info("◀ 工具调用完成 | 工具：{} | 结果长度：{} 字符",
                        exec.request().name(),
                        exec.result() != null ? exec.result().length() : 0))
                .chatMemoryProvider(memoryId ->
                        MessageWindowChatMemory.builder()
                                .id(memoryId)
                                .maxMessages(20)         // 保留最近 20 条消息
                                .chatMemoryStore(chatMemoryStore)
                                .build())
                .build();
    }
}
