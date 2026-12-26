package com.hly.xiaohushu.auth.service.impl;

import cn.dev33.satoken.stp.SaTokenInfo;
import cn.dev33.satoken.stp.StpUtil;
import com.hly.framework.biz.context.holder.LoginUserContextHolder;
import com.hly.framework.common.exception.BizException;
import com.hly.framework.common.response.Response;
import com.hly.xiaohushu.auth.constant.RedisKeyConstants;
import com.hly.xiaohushu.auth.enums.LoginTypeEnum;
import com.hly.xiaohushu.auth.enums.ResponseCodeEnum;
import com.hly.xiaohushu.auth.model.vo.user.UpdatePasswordReqVO;
import com.hly.xiaohushu.auth.model.vo.user.UserLoginReqVO;
import com.hly.xiaohushu.auth.rpc.UserRpcService;
import com.hly.xiaohushu.user.dto.resp.FindUserByPhoneRspDTO;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @author: hly
 * @date: 2026-12-26
 * @description: 验证认证服务的密码修改（BCrypt 加密 + RPC 更新）、验证码登录（RPC 注册）与账号密码登录（RPC 查询）逻辑。
 **/
@ExtendWith(MockitoExtension.class)
class AuthServiceImplTests {

    /**
     * 模拟 Redis 操作模板
     */
    @Mock
    private RedisTemplate<String, Object> redisTemplate;

    /**
     * 模拟 Redis 字符串值操作对象
     */
    @Mock
    private ValueOperations<String, Object> valueOperations;

    /**
     * 模拟用户服务 RPC 调用封装
     */
    @Mock
    private UserRpcService userRpcService;

    /**
     * 真实 BCrypt 密码编码器
     */
    private PasswordEncoder passwordEncoder;

    /**
     * 待测认证业务实现类
     */
    private AuthServiceImpl authService;

    /**
     * 每个测试方法前初始化密码编码器与业务实现。
     */
    @BeforeEach
    void setUp() {
        passwordEncoder = new BCryptPasswordEncoder();
        authService = new AuthServiceImpl(
                redisTemplate,
                passwordEncoder,
                userRpcService
        );
    }

    /**
     * 每个测试方法后清理线程上下文，避免污染其他测试。
     */
    @AfterEach
    void tearDown() {
        LoginUserContextHolder.remove();
    }

    /**
     * 验证修改密码会使用 BCrypt 随机盐加密并通过 RPC 委托用户服务更新密码。
     */
    @Test
    void updatesPasswordWithBCryptHashViaRpc() {
        Response<Void> response = authService.updatePassword(
                UpdatePasswordReqVO.builder().newPassword("123456").build()
        );

        assertThat(response.isSuccess()).isTrue();

        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        verify(userRpcService).updatePassword(captor.capture());

        String encodedPassword = captor.getValue();
        assertThat(encodedPassword).isNotBlank().isNotEqualTo("123456");
        assertThat(passwordEncoder.matches("123456", encodedPassword)).isTrue();
    }

    /**
     * 验证非法登录类型抛出 LOGIN_TYPE_ERROR 业务异常。
     */
    @Test
    void rejectsUnknownLoginType() {
        UserLoginReqVO reqVO = UserLoginReqVO.builder()
                .phone("18019939111")
                .type(99)
                .build();

        assertThatThrownBy(() -> authService.loginAndRegister(reqVO))
                .isInstanceOf(BizException.class)
                .extracting("errorCode")
                .isEqualTo(ResponseCodeEnum.LOGIN_TYPE_ERROR.getErrorCode());
    }

    /**
     * 验证验证码登录校验通过后通过 RPC 注册/获取用户 ID 并完成登录。
     */
    @Test
    void logsInWithVerificationCodeViaUserRpc() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get(RedisKeyConstants.buildVerificationCodeKey("18019939111"))).thenReturn("123456");
        when(userRpcService.registerUser("18019939111")).thenReturn(2001L);

        SaTokenInfo tokenInfo = new SaTokenInfo();
        tokenInfo.setTokenValue("mock-code-token");

        try (MockedStatic<StpUtil> stpUtilMock = mockStatic(StpUtil.class)) {
            stpUtilMock.when(StpUtil::getTokenInfo).thenReturn(tokenInfo);

            UserLoginReqVO reqVO = UserLoginReqVO.builder()
                    .phone("18019939111")
                    .code("123456")
                    .type(LoginTypeEnum.VERIFICATION_CODE.getValue())
                    .build();

            Response<String> response = authService.loginAndRegister(reqVO);

            assertThat(response.isSuccess()).isTrue();
            assertThat(response.getData()).isEqualTo("mock-code-token");
            stpUtilMock.verify(() -> StpUtil.login(2001L));
        }
    }

    /**
     * 验证验证码登录时若用户服务 RPC 注册返回 null，则抛出 LOGIN_FAIL 业务异常。
     */
    @Test
    void rejectsWhenRegisterRpcReturnsNull() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get(RedisKeyConstants.buildVerificationCodeKey("18019939111"))).thenReturn("123456");
        when(userRpcService.registerUser("18019939111")).thenReturn(null);

        UserLoginReqVO reqVO = UserLoginReqVO.builder()
                .phone("18019939111")
                .code("123456")
                .type(LoginTypeEnum.VERIFICATION_CODE.getValue())
                .build();

        assertThatThrownBy(() -> authService.loginAndRegister(reqVO))
                .isInstanceOf(BizException.class)
                .extracting("errorCode")
                .isEqualTo(ResponseCodeEnum.LOGIN_FAIL.getErrorCode());
    }

    /**
     * 验证账号密码登录时密码为空会抛出非法参数异常。
     */
    @Test
    void rejectsBlankPasswordOnPasswordLogin() {
        UserLoginReqVO reqVO = UserLoginReqVO.builder()
                .phone("18019939111")
                .password("   ")
                .type(LoginTypeEnum.PASSWORD.getValue())
                .build();

        assertThatThrownBy(() -> authService.loginAndRegister(reqVO))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("密码不能为空");
    }

    /**
     * 验证账号密码登录时 RPC 查询用户不存在抛出 USER_NOT_FOUND 业务异常。
     */
    @Test
    void rejectsUnregisteredPhoneOnPasswordLogin() {
        when(userRpcService.findUserByPhone("18019939111")).thenReturn(null);

        UserLoginReqVO reqVO = UserLoginReqVO.builder()
                .phone("18019939111")
                .password("123456")
                .type(LoginTypeEnum.PASSWORD.getValue())
                .build();

        assertThatThrownBy(() -> authService.loginAndRegister(reqVO))
                .isInstanceOf(BizException.class)
                .extracting("errorCode")
                .isEqualTo(ResponseCodeEnum.USER_NOT_FOUND.getErrorCode());
    }

    /**
     * 验证账号密码登录时密码不匹配或用户尚未设置密码抛出 PHONE_OR_PASSWORD_ERROR 业务异常。
     */
    @Test
    void rejectsWrongOrUnsetPasswordOnPasswordLogin() {
        FindUserByPhoneRspDTO userWithPassword = FindUserByPhoneRspDTO.builder()
                .id(1001L)
                .password(passwordEncoder.encode("123456"))
                .build();
        when(userRpcService.findUserByPhone("18019939111")).thenReturn(userWithPassword);

        UserLoginReqVO wrongPasswordReq = UserLoginReqVO.builder()
                .phone("18019939111")
                .password("wrong-password")
                .type(LoginTypeEnum.PASSWORD.getValue())
                .build();

        assertThatThrownBy(() -> authService.loginAndRegister(wrongPasswordReq))
                .isInstanceOf(BizException.class)
                .extracting("errorCode")
                .isEqualTo(ResponseCodeEnum.PHONE_OR_PASSWORD_ERROR.getErrorCode());

        FindUserByPhoneRspDTO userWithoutPassword = FindUserByPhoneRspDTO.builder()
                .id(1002L)
                .password(null)
                .build();
        when(userRpcService.findUserByPhone("18019939112")).thenReturn(userWithoutPassword);

        UserLoginReqVO unsetPasswordReq = UserLoginReqVO.builder()
                .phone("18019939112")
                .password("123456")
                .type(LoginTypeEnum.PASSWORD.getValue())
                .build();

        assertThatThrownBy(() -> authService.loginAndRegister(unsetPasswordReq))
                .isInstanceOf(BizException.class)
                .extracting("errorCode")
                .isEqualTo(ResponseCodeEnum.PHONE_OR_PASSWORD_ERROR.getErrorCode());
    }

    /**
     * 验证账号密码校验通过后能正确执行 Sa-Token 登录并返回 Token 令牌。
     */
    @Test
    void returnsTokenWhenPasswordMatches() {
        FindUserByPhoneRspDTO existingUser = FindUserByPhoneRspDTO.builder()
                .id(1001L)
                .password(passwordEncoder.encode("123456"))
                .build();
        when(userRpcService.findUserByPhone("18019939111")).thenReturn(existingUser);

        SaTokenInfo tokenInfo = new SaTokenInfo();
        tokenInfo.setTokenValue("mock-jwt-token-value");

        try (MockedStatic<StpUtil> stpUtilMock = mockStatic(StpUtil.class)) {
            stpUtilMock.when(StpUtil::getTokenInfo).thenReturn(tokenInfo);

            UserLoginReqVO reqVO = UserLoginReqVO.builder()
                    .phone("18019939111")
                    .password("123456")
                    .type(LoginTypeEnum.PASSWORD.getValue())
                    .build();

            Response<String> response = authService.loginAndRegister(reqVO);

            assertThat(response.isSuccess()).isTrue();
            assertThat(response.getData()).isEqualTo("mock-jwt-token-value");
            stpUtilMock.verify(() -> StpUtil.login(1001L));
        }
    }
}
