package com.hly.xiaohushu.user.biz.domain.mapper;

import com.hly.xiaohushu.user.biz.domain.dataobject.RolePermissionDO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author: hly
 * @date: 2026-12-26
 * @description: 角色权限关联表（t_role_permission_rel）数据访问层接口。
 **/
public interface RolePermissionDOMapper {

    /**
     * 根据主键删除角色权限关联记录。
     *
     * @param id 主键 ID
     * @return 受影响的行数
     */
    int deleteByPrimaryKey(Long id);

    /**
     * 插入完整角色权限关联记录。
     *
     * @param record 角色权限关联实体
     * @return 受影响的行数
     */
    int insert(RolePermissionDO record);

    /**
     * 按非空字段选择性插入角色权限关联记录。
     *
     * @param record 角色权限关联实体
     * @return 受影响的行数
     */
    int insertSelective(RolePermissionDO record);

    /**
     * 根据主键查询角色权限关联记录。
     *
     * @param id 主键 ID
     * @return 角色权限关联实体，不存在时返回 null
     */
    RolePermissionDO selectByPrimaryKey(Long id);

    /**
     * 根据主键按非空字段选择性更新角色权限关联记录。
     *
     * @param record 角色权限关联实体
     * @return 受影响的行数
     */
    int updateByPrimaryKeySelective(RolePermissionDO record);

    /**
     * 根据主键更新完整角色权限关联记录。
     *
     * @param record 角色权限关联实体
     * @return 受影响的行数
     */
    int updateByPrimaryKey(RolePermissionDO record);

    /**
     * 根据角色 ID 集合批量查询角色权限关联记录。
     *
     * @param roleIds 角色 ID 集合
     * @return 角色权限关联列表
     */
    List<RolePermissionDO> selectByRoleIds(@Param("roleIds") List<Long> roleIds);
}
