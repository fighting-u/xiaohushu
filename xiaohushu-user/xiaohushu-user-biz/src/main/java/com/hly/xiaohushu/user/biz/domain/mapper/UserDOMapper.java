package com.hly.xiaohushu.user.biz.domain.mapper;

import com.hly.xiaohushu.user.biz.domain.dataobject.UserDO;

/**
 * @author: hly
 * @date: 2026-12-26
 * @description: 用户表（t_user）数据访问层接口。
 **/
public interface UserDOMapper {

    /**
     * 根据主键删除用户记录。
     *
     * @param id 主键 ID
     * @return 受影响的行数
     */
    int deleteByPrimaryKey(Long id);

    /**
     * 插入完整用户记录。
     *
     * @param record 用户实体
     * @return 受影响的行数
     */
    int insert(UserDO record);

    /**
     * 按非空字段选择性插入用户记录。
     *
     * @param record 用户实体
     * @return 受影响的行数
     */
    int insertSelective(UserDO record);

    /**
     * 根据主键查询用户记录。
     *
     * @param id 主键 ID
     * @return 用户实体，不存在时返回 null
     */
    UserDO selectByPrimaryKey(Long id);

    /**
     * 根据手机号查询用户记录。
     *
     * @param phone 手机号
     * @return 用户实体，不存在时返回 null
     */
    UserDO selectByPhone(String phone);

    /**
     * 根据主键按非空字段选择性更新用户记录。
     *
     * @param record 用户实体
     * @return 受影响的行数
     */
    int updateByPrimaryKeySelective(UserDO record);

    /**
     * 根据主键更新完整用户记录。
     *
     * @param record 用户实体
     * @return 受影响的行数
     */
    int updateByPrimaryKey(UserDO record);
}
