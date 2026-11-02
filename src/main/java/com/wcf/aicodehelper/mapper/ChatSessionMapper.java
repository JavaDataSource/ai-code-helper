package com.wcf.aicodehelper.mapper;

import com.wcf.aicodehelper.model.ChatSession;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 会话表 Mapper：SQL 见 resources/mapper/ChatSessionMapper.xml
 */
@Mapper
public interface ChatSessionMapper {

    /**
     * 新建会话，自增主键回写到 session.id
     */
    int insert(ChatSession session);

    /**
     * 查询用户全部会话，最近更新的在前
     */
    List<ChatSession> listByUser(@Param("userId") long userId);

    /**
     * 按 ID 查询会话，不存在返回 null
     */
    ChatSession findById(@Param("id") long id);

    /**
     * 首条消息到达时补全会话标题（仅当标题为空时更新）
     */
    int initTitle(@Param("id") long id, @Param("title") String title);

    /**
     * 重命名会话
     */
    int rename(@Param("id") long id, @Param("title") String title);

    /**
     * 刷新会话更新时间
     */
    int touch(@Param("id") long id);

    /**
     * 删除会话
     */
    int deleteById(@Param("id") long id);

}
