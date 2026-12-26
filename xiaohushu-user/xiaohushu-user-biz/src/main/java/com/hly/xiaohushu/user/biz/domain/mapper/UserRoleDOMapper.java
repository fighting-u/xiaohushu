package com.hly.xiaohushu.user.biz.domain.mapper;

import com.hly.xiaohushu.user.biz.domain.dataobject.UserRoleDO;

/**
 * @author: hly
 * @date: 2026-12-26
 * @description: 用户角色关联表（t_user_role_rel）数据访问层接口。
 **/
public interface UserRoleDOMapper {

    /**
     * 根据主键删除用户角色关联记录。
     *
     * @param id 主键 ID
     * @return 受影响的行数
     */
    int deleteByPrimaryKey(Long id);

    /**
     * 插入完整用户角色关联记录。
     *
     * @param record 用户角色关联实体
     * @return 受影响的行数
     */
    int insert(UserRoleDO record);

    /**
     * 按非空字段选择性插入用户角色关联记录。
     *
     * @param record 用户角色关联实体
     * @return 受影响的行数
     */
    int insertSelective(UserRoleDO record);

    /**
     * 根据主键查询用户角色关联记录。
     *
     * @param id 主键 ID
     * @return 用户角色关联实体，不存在时返回 null
     */
    UserRoleDO selectByPrimaryKey(Long id);

    /**
     * 根据主键按非空字段选择性更新用户角色关联记录。
     *
     * @param record 用户角色关联实体
     * @return 受影响的行数
     */
    int updateByPrimaryKeySelective(UserRoleDO record);

    /**
     * 根据主键更新完整用户角色关联记录。
     *
     * @param record 用户角色关联实体
     * @return 受影响的行数
     */
    int updateByPrimaryKey(UserRoleDO record);
}
