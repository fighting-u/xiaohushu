package com.hly.xiaohushu.auth.service.impl;

import cn.dev33.satoken.stp.SaTokenInfo;
import cn.dev33.satoken.stp.StpUtil;
import com.google.common.base.Preconditions;
import com.hly.framework.biz.context.holder.LoginUserContextHolder;
import com.hly.framework.common.exception.BizException;
import com.hly.framework.common.response.Response;
import com.hly.xiaohushu.auth.constant.RedisKeyConstants;
import com.hly.xiaohushu.auth.enums.LoginTypeEnum;
import com.hly.xiaohushu.auth.enums.ResponseCodeEnum;
import com.hly.xiaohushu.auth.model.vo.user.UpdatePasswordReqVO;
import com.hly.xiaohushu.auth.model.vo.user.UserLoginReqVO;
import com.hly.xiaohushu.auth.rpc.UserRpcService;
import com.hly.xiaohushu.auth.service.AuthService;
import com.hly.xiaohushu.user.dto.resp.FindUserByPhoneRspDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Objects;

/**
 * @author: hly
 * @date: 2026-12-26
 * @description: 认证业务服务实现类（负责登录、登出、密码加密与校验，用户数据读写通过 RPC 委托用户服务）。
 **/
@Service
@Slf4j
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    /**
     * Redis 操作模板
     */
    private final RedisTemplate<String, Object> redisTemplate;

    /**
     * 密码编码器（BCrypt 随机盐加密与校验）
     */
    private final PasswordEncoder passwordEncoder;

    /**
     * 用户服务 RPC 调用封装
     */
    private final UserRpcService userRpcService;

    /**
     * 处理用户登录与自动注册。
     *
     * @param userLoginReqVO 用户登录请求参数
     * @return 登录成功后返回 Token 令牌
     * @throws BizException 登录类型非法、验证码错误、用户不存在或密码错误时抛出
     */
    @Override
    public Response<String> loginAndRegister(UserLoginReqVO userLoginReqVO) {
        String phone = userLoginReqVO.getPhone();
        Integer type = userLoginReqVO.getType();

        // 根据登录类型编码解析枚举，避免非法类型导致空指针
        LoginTypeEnum loginTypeEnum = LoginTypeEnum.valueOf(type);
        if (Objects.isNull(loginTypeEnum)) {
            throw new BizException(ResponseCodeEnum.LOGIN_TYPE_ERROR);
        }

        Long userId = null;

        // 按登录类型分别处理校验逻辑
        switch (loginTypeEnum) {
            case VERIFICATION_CODE: // 手机号验证码登录
                String verificationCode = userLoginReqVO.getCode();

                // 校验入参验证码是否为空
                Preconditions.checkArgument(StringUtils.hasText(verificationCode), "验证码不能为空");

                // 构建验证码 Redis Key 并查询已发送的验证码
                String key = RedisKeyConstants.buildVerificationCodeKey(phone);
                String sentCode = (String) redisTemplate.opsForValue().get(key);

                // 比对用户提交的验证码与 Redis 中的验证码是否一致
                if (!Objects.equals(verificationCode, sentCode)) {
                    throw new BizException(ResponseCodeEnum.VERIFICATION_CODE_ERROR);
                }

                // RPC: 调用用户服务注册用户（已注册时直接返回已有用户 ID）
                Long userIdTmp = userRpcService.registerUser(phone);

                // 若调用用户服务返回的用户 ID 为空，则提示登录失败
                if (Objects.isNull(userIdTmp)) {
                    throw new BizException(ResponseCodeEnum.LOGIN_FAIL);
                }

                userId = userIdTmp;
                break;
            case PASSWORD: // 账号密码登录
                String password = userLoginReqVO.getPassword();

                // 校验入参密码是否为空
                Preconditions.checkArgument(StringUtils.hasText(password), "密码不能为空");

                // RPC: 调用用户服务，通过手机号查询用户信息
                FindUserByPhoneRspDTO findUserByPhoneRspDTO = userRpcService.findUserByPhone(phone);

                // 判断该手机号是否已注册
                if (Objects.isNull(findUserByPhoneRspDTO)) {
                    throw new BizException(ResponseCodeEnum.USER_NOT_FOUND);
                }

                // 获取数据库中存储的密文密码
                String encodePassword = findUserByPhoneRspDTO.getPassword();

                // 若用户尚未设置密码或明文密码与密文不匹配，则提示手机号或密码错误
                boolean isPasswordCorrect = StringUtils.hasText(encodePassword)
                        && passwordEncoder.matches(password, encodePassword);
                if (!isPasswordCorrect) {
                    throw new BizException(ResponseCodeEnum.PHONE_OR_PASSWORD_ERROR);
                }

                userId = findUserByPhoneRspDTO.getId();
                break;
            default:
                break;
        }

        // Sa-Token 登录用户，入参为用户 ID
        StpUtil.login(userId);

        // 获取 Token 令牌并返回
        SaTokenInfo tokenInfo = StpUtil.getTokenInfo();
        return Response.success(tokenInfo.tokenValue);
    }

    /**
     * 退出登录。
     *
     * @return 登出结果
     */
    @Override
    public Response<Void> logout() {
        Long userId = LoginUserContextHolder.getUserId();
        log.info("==> 用户退出登录, userId: {}", userId);

        // 退出指定用户 ID 的登录会话（删除 Redis 中对应的 Token 与会话信息）
        StpUtil.logout(userId);
        return Response.success();
    }

    /**
     * 修改当前登录用户的密码。
     *
     * @param updatePasswordReqVO 修改密码请求参数
     * @return 修改结果
     */
    @Override
    public Response<Void> updatePassword(UpdatePasswordReqVO updatePasswordReqVO) {
        // TODO: 后续可在修改密码前增加手机号短信验证码校验，因此密码修改入口保留在认证服务而非直接放到用户服务
        // 获取新密码明文
        String newPassword = updatePasswordReqVO.getNewPassword();
        // 使用 BCrypt 随机盐算法加密密码
        String encodePassword = passwordEncoder.encode(newPassword);

        // RPC: 调用用户服务更新密文密码（当前 userId 通过 Feign 拦截器自动透传）
        userRpcService.updatePassword(encodePassword);

        return Response.success();
    }
}
