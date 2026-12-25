package com.hly.xiaohushu.auth.service;

import com.hly.framework.common.response.Response;
import com.hly.xiaohushu.auth.model.vo.user.UpdatePasswordReqVO;
import com.hly.xiaohushu.auth.model.vo.user.UserLoginReqVO;

/**
 * @author: hly
 * @date: 2026-12-24
 * @description: 用户认证业务接口。
 **/
public interface UserService {

    /**
     * 处理用户登录与自动注册。
     *
     * @param userLoginReqVO 用户登录请求参数
     * @return 登录成功后返回 Token 令牌
     */
    Response<String> loginAndRegister(UserLoginReqVO userLoginReqVO);

    /**
     * 退出登录。
     *
     * @return 登出结果
     */
    Response<Void> logout();

    /**
     * 修改当前登录用户的密码。
     *
     * @param updatePasswordReqVO 修改密码请求参数
     * @return 修改结果
     */
    Response<Void> updatePassword(UpdatePasswordReqVO updatePasswordReqVO);
}
