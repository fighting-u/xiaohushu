package com.hly.xiaohushu.user.biz.model.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;

/**
 * @author: hly
 * @date: 2026-12-26
 * @description: 修改用户信息请求入参 VO。
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UpdateUserInfoReqVO {

    /**
     * 用户头像文件
     */
    private MultipartFile avatar;

    /**
     * 用户昵称
     */
    private String nickname;

    /**
     * 小狐书号
     */
    private String xiaohushuId;

    /**
     * 性别（0：女，1：男）
     */
    private Integer sex;

    /**
     * 出生日期
     */
    private LocalDate birthday;

    /**
     * 个人简介
     */
    private String introduction;

    /**
     * 个人主页背景图文件
     */
    private MultipartFile backgroundImg;
}
