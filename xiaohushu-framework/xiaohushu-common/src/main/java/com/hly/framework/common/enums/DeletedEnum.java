package com.hly.framework.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author: hly
 * @date: 2026-12-24
 * @description: 逻辑删除状态枚举。
 **/
@Getter
@AllArgsConstructor
public enum DeletedEnum {

    /**
     * 已删除
     */
    YES(true),

    /**
     * 未删除
     */
    NO(false);

    /**
     * 逻辑删除布尔值
     */
    private final Boolean value;
}
