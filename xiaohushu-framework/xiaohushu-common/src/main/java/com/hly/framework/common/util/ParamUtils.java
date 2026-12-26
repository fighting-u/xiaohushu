package com.hly.framework.common.util;

import java.util.regex.Pattern;

/**
 * @author: hly
 * @date: 2026-12-26
 * @description: 通用参数条件校验工具类。
 **/
public final class ParamUtils {

    /**
     * 昵称最小长度。
     */
    private static final int NICK_NAME_MIN_LENGTH = 2;

    /**
     * 昵称最大长度。
     */
    private static final int NICK_NAME_MAX_LENGTH = 24;

    /**
     * 昵称不允许包含的特殊字符正则。
     */
    private static final Pattern NICK_NAME_SPECIAL_CHAR_PATTERN = Pattern.compile("[!@#$%^&*(),.?\":{}|<>]");

    /**
     * 小狐书号最小长度。
     */
    private static final int ID_MIN_LENGTH = 6;

    /**
     * 小狐书号最大长度。
     */
    private static final int ID_MAX_LENGTH = 15;

    /**
     * 小狐书号格式正则（仅允许英文、数字、下划线）。
     */
    private static final Pattern ID_PATTERN = Pattern.compile("^[a-zA-Z0-9_]+$");

    /**
     * 工具类禁止实例化。
     */
    private ParamUtils() {
    }

    /**
     * 校验用户昵称长度及是否包含非法特殊字符。
     *
     * @param nickname 用户昵称
     * @return 校验通过返回 true，否则返回 false
     */
    public static boolean checkNickname(String nickname) {
        if (nickname == null) {
            return false;
        }
        // 检查长度范围
        if (nickname.length() < NICK_NAME_MIN_LENGTH || nickname.length() > NICK_NAME_MAX_LENGTH) {
            return false;
        }
        // 检查是否含有特殊字符
        return !NICK_NAME_SPECIAL_CHAR_PATTERN.matcher(nickname).find();
    }

    /**
     * 校验小狐书号长度及字符格式。
     *
     * @param xiaohushuId 小狐书号
     * @return 校验通过返回 true，否则返回 false
     */
    public static boolean checkXiaohushuId(String xiaohushuId) {
        if (xiaohushuId == null) {
            return false;
        }
        // 检查长度范围
        if (xiaohushuId.length() < ID_MIN_LENGTH || xiaohushuId.length() > ID_MAX_LENGTH) {
            return false;
        }
        // 检查格式是否仅包含英文、数字、下划线
        return ID_PATTERN.matcher(xiaohushuId).matches();
    }

    /**
     * 校验非空字符串长度不超过指定上限。
     *
     * @param str    待校验字符串
     * @param length 允许的最大长度
     * @return 校验通过返回 true，否则返回 false
     */
    public static boolean checkLength(String str, int length) {
        if (str == null || str.isEmpty() || str.length() > length) {
            return false;
        }
        return true;
    }
}
