package com.hly.xiaohushu.auth.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Objects;

/**
 * @author: hly
 * @date: 2026-12-24
 * @description: 用户登录类型枚举。
 **/
@Getter
@AllArgsConstructor
public enum LoginTypeEnum {

    /**
     * 手机号验证码登录
     */
    VERIFICATION_CODE(1),

    /**
     * 账号密码登录
     */
    PASSWORD(2);

    /**
     * 登录类型编码
     */
    private final Integer value;

    /**
     * 根据登录类型编码解析对应枚举。
     *
     * @param code 登录类型编码
     * @return 匹配的登录类型枚举，未匹配时返回 null
     */
    public static LoginTypeEnum valueOf(Integer code) {
        for (LoginTypeEnum loginTypeEnum : LoginTypeEnum.values()) {
            if (Objects.equals(code, loginTypeEnum.getValue())) {
                return loginTypeEnum;
            }
        }
        return null;
    }
}
