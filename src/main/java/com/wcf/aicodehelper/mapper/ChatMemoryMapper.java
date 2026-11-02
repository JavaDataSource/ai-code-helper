package com.wcf.aicodehelper.mapper;

import com.wcf.aicodehelper.model.ChatMemory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 会话记忆表 Mapper：SQL 见 resources/mapper/ChatMemoryMapper.xml
 */
@Mapper
public interface ChatMemoryMapper {

    /**
     * 查询会话记忆 JSON，不存在返回 null
     */
    String findContent(@Param("memoryId") long memoryId);

    /**
     * 幂等保存（存在则更新）
     */
    int upsert(ChatMemory memory);

    /**
     * 删除会话记忆
     */
    int deleteById(@Param("memoryId") long memoryId);

}
