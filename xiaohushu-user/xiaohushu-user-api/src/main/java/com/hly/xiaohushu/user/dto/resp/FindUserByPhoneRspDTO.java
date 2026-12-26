package com.hly.xiaohushu.user.dto.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author: hly
 * @date: 2026-12-26
 * @description: 根据手机号查询用户信息响应出参 DTO。
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FindUserByPhoneRspDTO {

    /**
     * 用户 ID
     */
    private Long id;

    /**
     * 加密后的登录密码
     */
    private String password;
}
