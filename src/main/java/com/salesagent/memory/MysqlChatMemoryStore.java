/*
 * Copyright (c) 2026 sales-agent 智能销售分析agent
 * All rights reserved.
 * Author: 陈斌
 * Create Date: 2026-03-13
 * Description:
 */
package com.salesagent.memory;

import com.salesagent.entity.ChatMemory;
import com.salesagent.repository.ChatMemoryRepository;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.ChatMessageDeserializer;
import dev.langchain4j.data.message.ChatMessageSerializer;
import dev.langchain4j.store.memory.chat.ChatMemoryStore;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
@Slf4j
public class MysqlChatMemoryStore implements ChatMemoryStore {
    @Autowired
    private ChatMemoryRepository chatMemoryRepository;

    @Override
    public List<ChatMessage> getMessages(Object memoryId) {
        String sessionId = memoryId.toString();
        // 查询会话
        return chatMemoryRepository.findBySessionId(sessionId)
                .map(entity -> {
                    try {
                        // 将会话信息转换成message json
                        return ChatMessageDeserializer.messagesFromJson(entity.getMessages());
                    } catch (Exception e) {
                        log.warn("反序列化对话记忆失败，sessionId={}", sessionId, e);
                        return Collections.<ChatMessage>emptyList();
                    }
                })
                .orElse(Collections.emptyList());
    }

    @Override
    public void updateMessages(Object memoryId, List<ChatMessage> messages) {
        String sessionId = memoryId.toString();
        try {
            String json = ChatMessageSerializer.messagesToJson(messages);
            ChatMemory entity = chatMemoryRepository.findBySessionId(sessionId)
                    .orElseGet(() -> {
                        ChatMemory e = new ChatMemory();
                        e.setSessionId(sessionId);
                        return e;
                    });
            entity.setMessages(json);
            chatMemoryRepository.insertOrUpdate(entity);
        } catch (Exception e) {
            log.error("保存对话记忆失败，sessionId={}", sessionId, e);
        }
    }

    @Override
    public void deleteMessages(Object memoryId) {
        chatMemoryRepository.deleteBySessionId(memoryId.toString());
    }
}
