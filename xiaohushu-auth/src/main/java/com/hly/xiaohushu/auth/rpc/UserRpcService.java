package com.hly.xiaohushu.auth.rpc;

import com.hly.framework.common.response.Response;
import com.hly.xiaohushu.user.api.UserFeignApi;
import com.hly.xiaohushu.user.dto.req.FindUserByPhoneReqDTO;
import com.hly.xiaohushu.user.dto.req.RegisterUserReqDTO;
import com.hly.xiaohushu.user.dto.req.UpdateUserPasswordReqDTO;
import com.hly.xiaohushu.user.dto.resp.FindUserByPhoneRspDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * @author: hly
 * @date: 2026-12-26
 * @description: 用户服务 RPC 调用封装层。
 **/
@Component
@RequiredArgsConstructor
public class UserRpcService {

    /**
     * 用户服务 OpenFeign 客户端。
     */
    private final UserFeignApi userFeignApi;

    /**
     * 调用用户服务完成新用户注册（若已注册则直接返回已有用户 ID）。
     *
     * @param phone 手机号
     * @return 用户 ID，调用失败时返回 null
     */
    public Long registerUser(String phone) {
        RegisterUserReqDTO registerUserReqDTO = RegisterUserReqDTO.builder()
                .phone(phone)
                .build();

        Response<Long> response = userFeignApi.registerUser(registerUserReqDTO);
        if (response == null || !response.isSuccess()) {
            return null;
        }
        return response.getData();
    }

    /**
     * 调用用户服务，根据手机号查询用户 ID 与密文密码。
     *
     * @param phone 手机号
     * @return 用户信息 DTO，用户不存在或调用失败时返回 null
     */
    public FindUserByPhoneRspDTO findUserByPhone(String phone) {
        FindUserByPhoneReqDTO findUserByPhoneReqDTO = FindUserByPhoneReqDTO.builder()
                .phone(phone)
                .build();

        Response<FindUserByPhoneRspDTO> response = userFeignApi.findByPhone(findUserByPhoneReqDTO);
        if (response == null || !response.isSuccess()) {
            return null;
        }
        return response.getData();
    }

    /**
     * 调用用户服务更新当前登录用户的加密密码。
     *
     * @param encodePassword 加密后的密码
     */
    public void updatePassword(String encodePassword) {
        UpdateUserPasswordReqDTO updateUserPasswordReqDTO = UpdateUserPasswordReqDTO.builder()
                .encodePassword(encodePassword)
                .build();

        userFeignApi.updatePassword(updateUserPasswordReqDTO);
    }
}
