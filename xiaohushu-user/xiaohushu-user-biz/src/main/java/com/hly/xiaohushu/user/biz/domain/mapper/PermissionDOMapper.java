package com.hly.xiaohushu.user.biz.domain.mapper;

import com.hly.xiaohushu.user.biz.domain.dataobject.PermissionDO;

import java.util.List;

/**
 * @author: hly
 * @date: 2026-12-26
 * @description: 权限表（t_permission）数据访问层接口。
 **/
public interface PermissionDOMapper {

    /**
     * 根据主键删除权限记录。
     *
     * @param id 主键 ID
     * @return 受影响的行数
     */
    int deleteByPrimaryKey(Long id);

    /**
     * 插入完整权限记录。
     *
     * @param record 权限实体
     * @return 受影响的行数
     */
    int insert(PermissionDO record);

    /**
     * 按非空字段选择性插入权限记录。
     *
     * @param record 权限实体
     * @return 受影响的行数
     */
    int insertSelective(PermissionDO record);

    /**
     * 根据主键查询权限记录。
     *
     * @param id 主键 ID
     * @return 权限实体，不存在时返回 null
     */
    PermissionDO selectByPrimaryKey(Long id);

    /**
     * 根据主键按非空字段选择性更新权限记录。
     *
     * @param record 权限实体
     * @return 受影响的行数
     */
    int updateByPrimaryKeySelective(PermissionDO record);

    /**
     * 根据主键更新完整权限记录。
     *
     * @param record 权限实体
     * @return 受影响的行数
     */
    int updateByPrimaryKey(PermissionDO record);

    /**
     * 查询 APP 端所有被启用的按钮权限。
     *
     * @return 已启用的 APP 端权限列表
     */
    List<PermissionDO> selectAppEnabledList();
}
