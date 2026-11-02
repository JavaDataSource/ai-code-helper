package com.wcf.aicodehelper.mapper;

import com.wcf.aicodehelper.model.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 用户表 Mapper：SQL 见 resources/mapper/UserMapper.xml
 */
@Mapper
public interface UserMapper {

    /**
     * 新增用户，自增主键回写到 user.id
     */
    int insert(User user);

    /**
     * 按用户名查询用户（含凭据信息），不存在返回 null
     */
    User findByUsername(@Param("username") String username);

    /**
     * 统计同名用户数量
     */
    int countByUsername(@Param("username") String username);

}
