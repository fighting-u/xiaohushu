package com.hly.xiaohushu.user.biz.domain.dataobject;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * @author: hly
 * @date: 2026-12-26
 * @description: 权限表（t_permission）对应的数据实体对象。
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PermissionDO {

    /**
     * 主键 ID
     */
    private Long id;

    /**
     * 父级权限 ID
     */
    private Long parentId;

    /**
     * 权限名称
     */
    private String name;

    /**
     * 权限类型（1：目录，2：菜单，3：按钮）
     */
    private Integer type;

    /**
     * 菜单路由 URL
     */
    private String menuUrl;

    /**
     * 菜单图标
     */
    private String menuIcon;

    /**
     * 展示顺序
     */
    private Integer sort;

    /**
     * 权限唯一标识
     */
    private String permissionKey;

    /**
     * 状态（0：启用，1：禁用）
     */
    private Integer status;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

    /**
     * 逻辑删除标记（0：未删除，1：已删除）
     */
    private Boolean isDeleted;
}
