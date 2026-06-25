/*
 * Copyright (c) 2026 sales-agent 智能销售分析agent
 * All rights reserved.
 * Author: 陈斌
 * Create Date: 2026-03-12
 * Description:
 */
package com.salesagent.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.salesagent.entity.ChatMemory;
import org.apache.ibatis.annotations.Mapper;

import java.util.Optional;

@Mapper
public interface ChatMemoryRepository extends BaseMapper<ChatMemory> {

    /**
     * 查询会话
     * @param sessionId
     * @return
     */
    Optional<ChatMemory> findBySessionId(String sessionId);

    /**
     * 删除会话
     * @param sessionId
     */
    void deleteBySessionId(String sessionId);
}