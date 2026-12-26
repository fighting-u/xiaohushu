package com.hly.xiaohushu.user.dto.req;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author: hly
 * @date: 2026-12-26
 * @description: 密码更新请求入参 DTO。
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UpdateUserPasswordReqDTO {

    /**
     * 加密后的登录密码
     */
    @NotBlank(message = "密码不能为空")
    private String encodePassword;
}
