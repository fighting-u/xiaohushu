package com.hly.framework.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author: hly
 * @date: 2026-12-24
 * @description: 通用启用/禁用状态枚举。
 **/
@Getter
@AllArgsConstructor
public enum StatusEnum {

    /**
     * 启用
     */
    ENABLE(0),

    /**
     * 禁用
     */
    DISABLED(1);

    /**
     * 状态编码
     */
    private final Integer value;
}
