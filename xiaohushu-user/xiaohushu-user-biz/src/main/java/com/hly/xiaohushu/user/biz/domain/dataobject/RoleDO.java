package com.hly.xiaohushu.user.biz.domain.dataobject;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * @author: hly
 * @date: 2026-12-26
 * @description: 角色表（t_role）对应的数据实体对象。
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RoleDO {

    /**
     * 主键 ID
     */
    private Long id;

    /**
     * 角色名称
     */
    private String roleName;

    /**
     * 角色唯一标识
     */
    private String roleKey;

    /**
     * 状态（0：启用，1：禁用）
     */
    private Integer status;

    /**
     * 展示顺序
     */
    private Integer sort;

    /**
     * 备注说明
     */
    private String remark;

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
