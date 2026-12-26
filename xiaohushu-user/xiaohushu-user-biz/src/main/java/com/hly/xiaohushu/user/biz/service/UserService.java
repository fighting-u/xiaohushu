package com.hly.xiaohushu.user.biz.service;

import com.hly.framework.common.response.Response;
import com.hly.xiaohushu.user.biz.model.vo.UpdateUserInfoReqVO;
import com.hly.xiaohushu.user.dto.req.FindUserByPhoneReqDTO;
import com.hly.xiaohushu.user.dto.req.RegisterUserReqDTO;
import com.hly.xiaohushu.user.dto.req.UpdateUserPasswordReqDTO;
import com.hly.xiaohushu.user.dto.resp.FindUserByPhoneRspDTO;

/**
 * @author: hly
 * @date: 2026-12-26
 * @description: 用户业务服务接口。
 **/
public interface UserService {

    /**
     * 更新当前登录用户的基本资料信息。
     *
     * @param updateUserInfoReqVO 修改用户信息请求参数
     * @return 统一响应结果
     */
    Response<?> updateUserInfo(UpdateUserInfoReqVO updateUserInfoReqVO);

    /**
     * 用户注册（若手机号已注册则直接返回已有用户 ID）。
     *
     * @param registerUserReqDTO 用户注册请求参数
     * @return 用户 ID 响应结果
     */
    Response<Long> register(RegisterUserReqDTO registerUserReqDTO);

    /**
     * 根据手机号查询用户信息。
     *
     * @param findUserByPhoneReqDTO 手机号查询请求参数
     * @return 包含用户 ID 与密码的响应结果
     */
    Response<FindUserByPhoneRspDTO> findByPhone(FindUserByPhoneReqDTO findUserByPhoneReqDTO);

    /**
     * 更新当前登录用户的加密密码。
     *
     * @param updateUserPasswordReqDTO 密码更新请求参数
     * @return 统一响应结果
     */
    Response<?> updatePassword(UpdateUserPasswordReqDTO updateUserPasswordReqDTO);
}
