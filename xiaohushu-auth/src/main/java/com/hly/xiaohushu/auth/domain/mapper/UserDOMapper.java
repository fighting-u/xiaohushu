package com.hly.xiaohushu.auth.domain.mapper;

import com.hly.xiaohushu.auth.domain.dataobject.UserDO;

/**
 * @author: hly
 * @date: 2026-12-22
 * @description: 用户表数据访问接口
 **/
public interface UserDOMapper {

    /**
     * 根据主键查询用户。
     *
     * @param id 用户 ID
     * @return 用户记录，未找到时返回 null
     */
    UserDO selectByPrimaryKey(Long id);

    /**
     * 插入用户并将自增主键写回用户对象。
     *
     * @param record 用户记录
     * @return 插入行数
     */
    int insert(UserDO record);

    /**
     * 根据主键更新用户名和更新时间。
     *
     * @param record 包含用户 ID 的记录
     * @return 更新行数
     */
    int updateByPrimaryKey(UserDO record);

    /**
     * 根据主键删除用户。
     *
     * @param id 用户 ID
     * @return 删除行数
     */
    int deleteByPrimaryKey(Long id);
}
