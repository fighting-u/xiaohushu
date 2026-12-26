package com.hly.xiaohushu.user.biz.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Objects;

/**
 * @author: hly
 * @date: 2026-12-26
 * @description: 用户性别枚举。
 **/
@Getter
@AllArgsConstructor
public enum SexEnum {

    /**
     * 女性
     */
    WOMAN(0),

    /**
     * 男性
     */
    MAN(1);

    /**
     * 性别枚举值（0：女，1：男）
     */
    private final Integer value;

    /**
     * 判断传入的性别值是否合法。
     *
     * @param value 性别数值
     * @return 合法返回 true，否则返回 false
     */
    public static boolean isValid(Integer value) {
        for (SexEnum sexEnum : SexEnum.values()) {
            if (Objects.equals(value, sexEnum.getValue())) {
                return true;
            }
        }
        return false;
    }
}
