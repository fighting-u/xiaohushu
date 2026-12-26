package com.hly.xiaohushu.user.api;

import com.hly.framework.common.response.Response;
import com.hly.xiaohushu.user.constant.ApiConstants;
import com.hly.xiaohushu.user.dto.req.FindUserByPhoneReqDTO;
import com.hly.xiaohushu.user.dto.req.RegisterUserReqDTO;
import com.hly.xiaohushu.user.dto.req.UpdateUserPasswordReqDTO;
import com.hly.xiaohushu.user.dto.resp.FindUserByPhoneRspDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * @author: hly
 * @date: 2026-12-26
 * @description: 用户服务 OpenFeign 客户端接口。
 **/
@FeignClient(name = ApiConstants.SERVICE_NAME)
public interface UserFeignApi {

    /**
     * 用户控制器统一路径前缀。
     */
    String PREFIX = "/user";

    /**
     * 远程调用用户服务完成新用户注册（若已注册则直接返回已有用户 ID）。
     *
     * @param registerUserReqDTO 用户注册请求参数
     * @return 用户 ID 响应结果
     */
    @PostMapping(value = PREFIX + "/register")
    Response<Long> registerUser(@RequestBody RegisterUserReqDTO registerUserReqDTO);

    /**
     * 远程调用用户服务，根据手机号查询用户信息。
     *
     * @param findUserByPhoneReqDTO 手机号查询请求参数
     * @return 包含用户 ID 与密文密码的响应结果
     */
    @PostMapping(value = PREFIX + "/findByPhone")
    Response<FindUserByPhoneRspDTO> findByPhone(@RequestBody FindUserByPhoneReqDTO findUserByPhoneReqDTO);

    /**
     * 远程调用用户服务，更新当前登录用户的密码密文。
     *
     * @param updateUserPasswordReqDTO 密码更新请求参数
     * @return 统一响应结果
     */
    @PostMapping(value = PREFIX + "/password/update")
    Response<?> updatePassword(@RequestBody UpdateUserPasswordReqDTO updateUserPasswordReqDTO);
}
