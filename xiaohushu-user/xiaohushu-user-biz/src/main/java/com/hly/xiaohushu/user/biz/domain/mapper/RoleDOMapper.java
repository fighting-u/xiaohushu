package com.hly.xiaohushu.user.biz.domain.mapper;

import com.hly.xiaohushu.user.biz.domain.dataobject.RoleDO;

import java.util.List;

/**
 * @author: hly
 * @date: 2026-12-26
 * @description: 角色表（t_role）数据访问层接口。
 **/
public interface RoleDOMapper {

    /**
     * 根据主键删除角色记录。
     *
     * @param id 主键 ID
     * @return 受影响的行数
     */
    int deleteByPrimaryKey(Long id);

    /**
     * 插入完整角色记录。
     *
     * @param record 角色实体
     * @return 受影响的行数
     */
    int insert(RoleDO record);

    /**
     * 按非空字段选择性插入角色记录。
     *
     * @param record 角色实体
     * @return 受影响的行数
     */
    int insertSelective(RoleDO record);

    /**
     * 根据主键查询角色记录。
     *
     * @param id 主键 ID
     * @return 角色实体，不存在时返回 null
     */
    RoleDO selectByPrimaryKey(Long id);

    /**
     * 根据主键按非空字段选择性更新角色记录。
     *
     * @param record 角色实体
     * @return 受影响的行数
     */
    int updateByPrimaryKeySelective(RoleDO record);

    /**
     * 根据主键更新完整角色记录。
     *
     * @param record 角色实体
     * @return 受影响的行数
     */
    int updateByPrimaryKey(RoleDO record);

    /**
     * 查询所有被启用的角色。
     *
     * @return 已启用的角色列表
     */
    List<RoleDO> selectEnabledList();
}
