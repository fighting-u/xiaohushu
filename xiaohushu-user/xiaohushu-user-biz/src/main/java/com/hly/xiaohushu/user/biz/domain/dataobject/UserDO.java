package com.hly.xiaohushu.user.biz.domain.dataobject;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * @author: hly
 * @date: 2026-12-26
 * @description: 用户表（t_user）对应的数据实体对象。
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserDO {

    /**
     * 主键 ID
     */
    private Long id;

    /**
     * 小狐书号（唯一凭证）
     */
    private String xiaohushuId;

    /**
     * 登录密码
     */
    private String password;

    /**
     * 用户昵称
     */
    private String nickname;

    /**
     * 用户头像 URL
     */
    private String avatar;

    /**
     * 出生日期
     */
    private LocalDate birthday;

    /**
     * 个人主页背景图 URL
     */
    private String backgroundImg;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 性别（0：女，1：男）
     */
    private Integer sex;

    /**
     * 账号状态（0：启用，1：禁用）
     */
    private Integer status;

    /**
     * 个人简介
     */
    private String introduction;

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
