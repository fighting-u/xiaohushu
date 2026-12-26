package com.hly.xiaohushu.user.biz.controller;

import com.hly.framework.biz.operationlog.aspect.ApiOperationLog;
import com.hly.framework.common.response.Response;
import com.hly.xiaohushu.user.biz.model.vo.UpdateUserInfoReqVO;
import com.hly.xiaohushu.user.biz.service.UserService;
import com.hly.xiaohushu.user.dto.req.FindUserByPhoneReqDTO;
import com.hly.xiaohushu.user.dto.req.RegisterUserReqDTO;
import com.hly.xiaohushu.user.dto.req.UpdateUserPasswordReqDTO;
import com.hly.xiaohushu.user.dto.resp.FindUserByPhoneRspDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author: hly
 * @date: 2026-12-26
 * @description: 用户信息接口控制器。
 **/
@RestController
@RequestMapping("/user")
@Slf4j
@RequiredArgsConstructor
public class UserController {

    /**
     * 用户业务服务。
     */
    private final UserService userService;

    /**
     * 修改当前登录用户的资料信息（使用 multipart/form-data 表单提交以支持文件上传；
     * 注意不要添加 @ApiOperationLog 注解，避免 Jackson 序列化 MultipartFile 文件流出错）。
     *
     * @param updateUserInfoReqVO 修改用户信息请求参数
     * @return 统一响应结果
     */
    @PostMapping(value = "/update", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Response<?> updateUserInfo(@Validated UpdateUserInfoReqVO updateUserInfoReqVO) {
        return userService.updateUserInfo(updateUserInfoReqVO);
    }

    // ===================================== 对其他服务提供的接口 =====================================

    /**
     * 用户注册内部接口（供认证服务通过 OpenFeign 调用）。
     *
     * @param registerUserReqDTO 用户注册请求参数
     * @return 用户 ID 响应结果
     */
    @PostMapping("/register")
    @ApiOperationLog(description = "用户注册")
    public Response<Long> register(@Validated @RequestBody RegisterUserReqDTO registerUserReqDTO) {
        return userService.register(registerUserReqDTO);
    }

    /**
     * 根据手机号查询用户信息内部接口（供认证服务通过 OpenFeign 调用）。
     *
     * @param findUserByPhoneReqDTO 手机号查询请求参数
     * @return 包含用户 ID 与密文密码的响应结果
     */
    @PostMapping("/findByPhone")
    @ApiOperationLog(description = "手机号查询用户信息")
    public Response<FindUserByPhoneRspDTO> findByPhone(@Validated @RequestBody FindUserByPhoneReqDTO findUserByPhoneReqDTO) {
        return userService.findByPhone(findUserByPhoneReqDTO);
    }

    /**
     * 更新当前登录用户密码内部接口（供认证服务通过 OpenFeign 调用）。
     *
     * @param updateUserPasswordReqDTO 密码更新请求参数
     * @return 统一响应结果
     */
    @PostMapping("/password/update")
    @ApiOperationLog(description = "密码更新")
    public Response<?> updatePassword(@Validated @RequestBody UpdateUserPasswordReqDTO updateUserPasswordReqDTO) {
        return userService.updatePassword(updateUserPasswordReqDTO);
    }
}
