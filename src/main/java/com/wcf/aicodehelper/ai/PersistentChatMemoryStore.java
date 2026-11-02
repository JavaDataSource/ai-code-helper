package com.wcf.aicodehelper.ai;

import com.wcf.aicodehelper.mapper.ChatMemoryMapper;
import com.wcf.aicodehelper.model.ChatMemory;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.ChatMessageDeserializer;
import dev.langchain4j.store.memory.chat.ChatMemoryStore;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 会话记忆持久化实现（原 TODO 空实现已落地）：
 * 在 chat_memory 表中按 memoryId 保存 LangChain4j 序列化后的消息 JSON，
 * 服务重启后 AI 仍记得每个会话最近 10 条消息的上下文。
 */
@Service
public class PersistentChatMemoryStore implements ChatMemoryStore {

    @Resource
    private ChatMemoryMapper chatMemoryMapper;

    @Override
    public List<ChatMessage> getMessages(Object memoryId) {
        String json = chatMemoryMapper.findContent(asLong(memoryId));
        if (json == null) {
            return List.of();
        }
        return ChatMessageDeserializer.messagesFromJson(json);
    }

    @Override
    public void updateMessages(Object memoryId, List<ChatMessage> messages) {
        ChatMemory memory = new ChatMemory();
        memory.setMemoryId(asLong(memoryId));
        memory.setContent(dev.langchain4j.data.message.ChatMessageSerializer.messagesToJson(messages));
        chatMemoryMapper.upsert(memory);
    }

    @Override
    public void deleteMessages(Object memoryId) {
        chatMemoryMapper.deleteById(asLong(memoryId));
    }

    /** LangChain4j 传入的 memoryId 可能是 int 或 long 装箱后的 Integer/Long，统一按 Number 处理 */
    private static long asLong(Object memoryId) {
        if (memoryId instanceof Number number) {
            return number.longValue();
        }
        throw new IllegalArgumentException("不支持的 memoryId 类型：" + memoryId);
    }

}
