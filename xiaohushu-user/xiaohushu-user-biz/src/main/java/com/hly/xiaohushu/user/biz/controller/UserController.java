package com.hly.xiaohushu.user.biz.controller;

import com.hly.framework.common.response.Response;
import com.hly.xiaohushu.user.biz.model.vo.UpdateUserInfoReqVO;
import com.hly.xiaohushu.user.biz.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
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
}
