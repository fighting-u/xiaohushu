package com.hly.xiaohushu.user.biz.service;

import com.hly.framework.common.response.Response;
import com.hly.xiaohushu.user.biz.model.vo.UpdateUserInfoReqVO;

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
}
