package com.hly.xiaohushu.auth.service.impl;

import cn.dev33.satoken.stp.SaTokenInfo;
import cn.dev33.satoken.stp.StpUtil;
import com.hly.framework.biz.context.holder.LoginUserContextHolder;
import com.hly.framework.common.exception.BizException;
import com.hly.framework.common.response.Response;
import com.hly.xiaohushu.auth.domain.dataobject.UserDO;
import com.hly.xiaohushu.auth.domain.mapper.RoleDOMapper;
import com.hly.xiaohushu.auth.domain.mapper.UserDOMapper;
import com.hly.xiaohushu.auth.domain.mapper.UserRoleDOMapper;
import com.hly.xiaohushu.auth.enums.LoginTypeEnum;
import com.hly.xiaohushu.auth.enums.ResponseCodeEnum;
import com.hly.xiaohushu.auth.model.vo.user.UpdatePasswordReqVO;
import com.hly.xiaohushu.auth.model.vo.user.UserLoginReqVO;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.support.TransactionTemplate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @author: hly
 * @date: 2026-12-25
 * @description: 验证用户修改密码（BCrypt 随机盐加密）与账号密码登录逻辑。
 **/
@ExtendWith(MockitoExtension.class)
class UserServiceImplTests {

    /**
     * 模拟用户表 Mapper
     */
    @Mock
    private UserDOMapper userDOMapper;

    /**
     * 模拟用户角色关联表 Mapper
     */
    @Mock
    private UserRoleDOMapper userRoleDOMapper;

    /**
     * 模拟角色表 Mapper
     */
    @Mock
    private RoleDOMapper roleDOMapper;

    /**
     * 模拟 Redis 操作模板
     */
    @Mock
    private RedisTemplate<String, Object> redisTemplate;

    /**
     * 模拟编程式事务模板
     */
    @Mock
    private TransactionTemplate transactionTemplate;

    /**
     * 真实 BCrypt 密码编码器
     */
    private PasswordEncoder passwordEncoder;

    /**
     * 待测用户业务实现类
     */
    private UserServiceImpl userService;

    /**
     * 每个测试方法前初始化密码编码器与业务实现。
     */
    @BeforeEach
    void setUp() {
        passwordEncoder = new BCryptPasswordEncoder();
        userService = new UserServiceImpl(
                userDOMapper,
                userRoleDOMapper,
                roleDOMapper,
                redisTemplate,
                transactionTemplate,
                passwordEncoder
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
     * 验证修改密码会使用 BCrypt 随机盐加密并更新当前登录用户的密码。
     */
    @Test
    void updatesPasswordWithBCryptHash() {
        // 模拟网关透传的当前登录用户 ID
        LoginUserContextHolder.setUserId(1001L);

        Response<Void> response = userService.updatePassword(
                UpdatePasswordReqVO.builder().newPassword("123456").build()
        );

        assertThat(response.isSuccess()).isTrue();

        ArgumentCaptor<UserDO> captor = ArgumentCaptor.forClass(UserDO.class);
        verify(userDOMapper).updateByPrimaryKeySelective(captor.capture());

        UserDO updatedUser = captor.getValue();
        assertThat(updatedUser.getId()).isEqualTo(1001L);
        assertThat(updatedUser.getPassword()).isNotBlank().isNotEqualTo("123456");
        assertThat(passwordEncoder.matches("123456", updatedUser.getPassword())).isTrue();
        assertThat(updatedUser.getUpdateTime()).isNotNull();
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

        assertThatThrownBy(() -> userService.loginAndRegister(reqVO))
                .isInstanceOf(BizException.class)
                .extracting("errorCode")
                .isEqualTo(ResponseCodeEnum.LOGIN_TYPE_ERROR.getErrorCode());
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

        assertThatThrownBy(() -> userService.loginAndRegister(reqVO))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("密码不能为空");
    }

    /**
     * 验证账号密码登录时用户不存在抛出 USER_NOT_FOUND 业务异常。
     */
    @Test
    void rejectsUnregisteredPhoneOnPasswordLogin() {
        when(userDOMapper.selectByPhone("18019939111")).thenReturn(null);

        UserLoginReqVO reqVO = UserLoginReqVO.builder()
                .phone("18019939111")
                .password("123456")
                .type(LoginTypeEnum.PASSWORD.getValue())
                .build();

        assertThatThrownBy(() -> userService.loginAndRegister(reqVO))
                .isInstanceOf(BizException.class)
                .extracting("errorCode")
                .isEqualTo(ResponseCodeEnum.USER_NOT_FOUND.getErrorCode());
    }

    /**
     * 验证账号密码登录时密码不匹配或用户尚未设置密码抛出 PHONE_OR_PASSWORD_ERROR 业务异常。
     */
    @Test
    void rejectsWrongOrUnsetPasswordOnPasswordLogin() {
        // 场景一：密码错误
        UserDO userWithPassword = UserDO.builder()
                .id(1001L)
                .phone("18019939111")
                .password(passwordEncoder.encode("123456"))
                .build();
        when(userDOMapper.selectByPhone("18019939111")).thenReturn(userWithPassword);

        UserLoginReqVO wrongPasswordReq = UserLoginReqVO.builder()
                .phone("18019939111")
                .password("wrong-password")
                .type(LoginTypeEnum.PASSWORD.getValue())
                .build();

        assertThatThrownBy(() -> userService.loginAndRegister(wrongPasswordReq))
                .isInstanceOf(BizException.class)
                .extracting("errorCode")
                .isEqualTo(ResponseCodeEnum.PHONE_OR_PASSWORD_ERROR.getErrorCode());

        // 场景二：仅通过验证码注册、尚未设置密码
        UserDO userWithoutPassword = UserDO.builder()
                .id(1002L)
                .phone("18019939112")
                .password(null)
                .build();
        when(userDOMapper.selectByPhone("18019939112")).thenReturn(userWithoutPassword);

        UserLoginReqVO unsetPasswordReq = UserLoginReqVO.builder()
                .phone("18019939112")
                .password("123456")
                .type(LoginTypeEnum.PASSWORD.getValue())
                .build();

        assertThatThrownBy(() -> userService.loginAndRegister(unsetPasswordReq))
                .isInstanceOf(BizException.class)
                .extracting("errorCode")
                .isEqualTo(ResponseCodeEnum.PHONE_OR_PASSWORD_ERROR.getErrorCode());
    }

    /**
     * 验证账号密码校验通过后能正确执行 Sa-Token 登录并返回 Token 令牌。
     */
    @Test
    void returnsTokenWhenPasswordMatches() {
        UserDO existingUser = UserDO.builder()
                .id(1001L)
                .phone("18019939111")
                .password(passwordEncoder.encode("123456"))
                .build();
        when(userDOMapper.selectByPhone("18019939111")).thenReturn(existingUser);

        SaTokenInfo tokenInfo = new SaTokenInfo();
        tokenInfo.setTokenValue("mock-jwt-token-value");

        try (MockedStatic<StpUtil> stpUtilMock = mockStatic(StpUtil.class)) {
            stpUtilMock.when(StpUtil::getTokenInfo).thenReturn(tokenInfo);

            UserLoginReqVO reqVO = UserLoginReqVO.builder()
                    .phone("18019939111")
                    .password("123456")
                    .type(LoginTypeEnum.PASSWORD.getValue())
                    .build();

            Response<String> response = userService.loginAndRegister(reqVO);

            assertThat(response.isSuccess()).isTrue();
            assertThat(response.getData()).isEqualTo("mock-jwt-token-value");
            stpUtilMock.verify(() -> StpUtil.login(1001L));
        }
    }
}
