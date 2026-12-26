package com.hly.xiaohushu.user.biz.domain.dataobject;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * @author: hly
 * @date: 2026-12-26
 * @description: 用户角色关联表（t_user_role_rel）对应的数据实体对象。
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserRoleDO {

    /**
     * 主键 ID
     */
    private Long id;

    /**
     * 用户 ID
     */
    private Long userId;

    /**
     * 角色 ID
     */
    private Long roleId;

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
