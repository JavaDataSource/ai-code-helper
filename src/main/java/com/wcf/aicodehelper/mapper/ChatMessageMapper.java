package com.wcf.aicodehelper.mapper;

import com.wcf.aicodehelper.model.ChatMessage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 会话消息表 Mapper：SQL 见 resources/mapper/ChatMessageMapper.xml
 */
@Mapper
public interface ChatMessageMapper {

    /**
     * 追加一条消息
     */
    int insert(ChatMessage message);

    /**
     * 按时间正序查询会话的历史消息
     */
    List<ChatMessage> listBySession(@Param("sessionId") long sessionId);

    /**
     * 统计会话消息数量
     */
    int countBySession(@Param("sessionId") long sessionId);

    /**
     * 删除会话下的全部消息
     */
    int deleteBySession(@Param("sessionId") long sessionId);

}
