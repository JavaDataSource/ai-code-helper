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

    /**
     * 未标注 @MemoryId 的对话方法，LangChain4j 会使用固定的字符串 "default" 作为 memoryId。
     * 数据库主键是 BIGINT，这里映射为一个不会与自增会话 id（从 1 开始）冲突的保留值。
     */
    private static final long DEFAULT_MEMORY_ID = 0L;

    /**
     * LangChain4j 传入的 memoryId 可能是 int/long 装箱后的 Integer/Long，
     * 也可能是未指定 @MemoryId 时的字符串 "default"（或数字字符串），统一转换成 long。
     */
    private static long asLong(Object memoryId) {
        if (memoryId instanceof Number number) {
            return number.longValue();
        }
        if (memoryId instanceof String text) {
            if ("default".equals(text)) {
                return DEFAULT_MEMORY_ID;
            }
            try {
                return Long.parseLong(text);
            } catch (NumberFormatException ignored) {
                // 继续走下面的异常，给出明确的错误信息
            }
        }
        throw new IllegalArgumentException("不支持的 memoryId 类型：" + memoryId);
    }

}
