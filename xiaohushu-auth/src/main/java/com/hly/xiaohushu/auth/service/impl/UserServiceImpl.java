package com.hly.xiaohushu.auth.service.impl;

import cn.dev33.satoken.stp.SaTokenInfo;
import cn.dev33.satoken.stp.StpUtil;
import com.google.common.base.Preconditions;
import com.hly.framework.biz.context.holder.LoginUserContextHolder;
import com.hly.framework.common.enums.DeletedEnum;
import com.hly.framework.common.enums.StatusEnum;
import com.hly.framework.common.exception.BizException;
import com.hly.framework.common.response.Response;
import com.hly.framework.common.util.JsonUtils;
import com.hly.xiaohushu.auth.constant.RedisKeyConstants;
import com.hly.xiaohushu.auth.constant.RoleConstants;
import com.hly.xiaohushu.auth.domain.dataobject.RoleDO;
import com.hly.xiaohushu.auth.domain.dataobject.UserDO;
import com.hly.xiaohushu.auth.domain.dataobject.UserRoleDO;
import com.hly.xiaohushu.auth.domain.mapper.RoleDOMapper;
import com.hly.xiaohushu.auth.domain.mapper.UserDOMapper;
import com.hly.xiaohushu.auth.domain.mapper.UserRoleDOMapper;
import com.hly.xiaohushu.auth.enums.LoginTypeEnum;
import com.hly.xiaohushu.auth.enums.ResponseCodeEnum;
import com.hly.xiaohushu.auth.model.vo.user.UpdatePasswordReqVO;
import com.hly.xiaohushu.auth.model.vo.user.UserLoginReqVO;
import com.hly.xiaohushu.auth.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * @author: hly
 * @date: 2026-12-24
 * @description: 用户登录与自动注册业务实现类。
 **/
@Service
@Slf4j
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    /**
     * 用户数据访问层
     */
    private final UserDOMapper userDOMapper;

    /**
     * 用户角色关联数据访问层
     */
    private final UserRoleDOMapper userRoleDOMapper;

    /**
     * 角色表数据访问层
     */
    private final RoleDOMapper roleDOMapper;

    /**
     * Redis 操作模板
     */
    private final RedisTemplate<String, Object> redisTemplate;

    /**
     * 编程式事务模板
     */
    private final TransactionTemplate transactionTemplate;

    /**
     * 密码编码器（BCrypt 随机盐加密与校验）
     */
    private final PasswordEncoder passwordEncoder;

    /**
     * 处理用户登录与自动注册。
     *
     * @param userLoginReqVO 用户登录请求参数
     * @return 登录成功后返回 Token 令牌
     * @throws BizException 登录类型非法或验证码错误时抛出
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
                Preconditions.checkArgument(StringUtils.isNotBlank(verificationCode), "验证码不能为空");

                // 构建验证码 Redis Key 并查询已发送的验证码
                String key = RedisKeyConstants.buildVerificationCodeKey(phone);
                String sentCode = (String) redisTemplate.opsForValue().get(key);

                // 比对用户提交的验证码与 Redis 中的验证码是否一致
                if (!Objects.equals(verificationCode, sentCode)) {
                    throw new BizException(ResponseCodeEnum.VERIFICATION_CODE_ERROR);
                }

                // 通过手机号查询用户记录，判断是否已注册
                UserDO userDO = userDOMapper.selectByPhone(phone);

                log.info("==> 用户是否注册, phone: {}, userDO: {}", phone, JsonUtils.toJsonString(userDO));

                if (Objects.isNull(userDO)) {
                    // 若此用户尚未注册，系统自动注册该用户
                    userId = registerUser(phone);
                } else {
                    // 已注册用户直接获取其用户 ID
                    userId = userDO.getId();
                }
                break;
            case PASSWORD: // 账号密码登录
                String password = userLoginReqVO.getPassword();

                // 校验入参密码是否为空
                Preconditions.checkArgument(StringUtils.isNotBlank(password), "密码不能为空");

                // 根据手机号查询用户信息
                UserDO userDO1 = userDOMapper.selectByPhone(phone);

                // 判断该手机号是否已注册
                if (Objects.isNull(userDO1)) {
                    throw new BizException(ResponseCodeEnum.USER_NOT_FOUND);
                }

                // 获取数据库中存储的密文密码
                String encodePassword = userDO1.getPassword();

                // 若用户尚未设置密码或明文密码与密文不匹配，则提示手机号或密码错误
                boolean isPasswordCorrect = StringUtils.isNotBlank(encodePassword)
                        && passwordEncoder.matches(password, encodePassword);
                if (!isPasswordCorrect) {
                    throw new BizException(ResponseCodeEnum.PHONE_OR_PASSWORD_ERROR);
                }

                userId = userDO1.getId();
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
        // 获取新密码明文
        String newPassword = updatePasswordReqVO.getNewPassword();
        // 使用 BCrypt 随机盐算法加密密码
        String encodePassword = passwordEncoder.encode(newPassword);

        // 从线程上下文获取当前登录用户 ID
        Long userId = LoginUserContextHolder.getUserId();

        UserDO userDO = UserDO.builder()
                .id(userId)
                .password(encodePassword)
                .updateTime(LocalDateTime.now())
                .build();
        // 选择性更新数据库中的密码密文与更新时间
        userDOMapper.updateByPrimaryKeySelective(userDO);

        return Response.success();
    }

    /**
     * 系统自动注册新用户，通过编程式事务保证建号与分配默认角色的原子性，并缓存角色信息至 Redis。
     *
     * @param phone 手机号
     * @return 新注册用户的主键 ID，注册异常回滚时返回 null
     */
    private Long registerUser(String phone) {
        return transactionTemplate.execute(status -> {
            try {
                // 获取全局自增的小狐书 ID
                Long xiaohushuId = redisTemplate.opsForValue().increment(RedisKeyConstants.XIAOHUSHU_ID_GENERATOR_KEY);

                UserDO userDO = UserDO.builder()
                        .phone(phone)
                        .xiaohushuId(String.valueOf(xiaohushuId)) // 自动生成小狐书号 ID
                        .nickname("小红薯" + xiaohushuId) // 自动生成默认昵称，如：小红薯10000
                        .status(StatusEnum.ENABLE.getValue()) // 状态为启用
                        .createTime(LocalDateTime.now())
                        .updateTime(LocalDateTime.now())
                        .isDeleted(DeletedEnum.NO.getValue()) // 逻辑未删除
                        .build();

                // 新增用户入库，MyBatis 自动回填自增主键 ID
                userDOMapper.insert(userDO);

                // 获取刚刚添加入库的用户 ID
                Long userId = userDO.getId();

                // 给该用户分配默认普通用户角色并入库
                UserRoleDO userRoleDO = UserRoleDO.builder()
                        .userId(userId)
                        .roleId(RoleConstants.COMMON_USER_ROLE_ID)
                        .createTime(LocalDateTime.now())
                        .updateTime(LocalDateTime.now())
                        .isDeleted(DeletedEnum.NO.getValue())
                        .build();
                userRoleDOMapper.insert(userRoleDO);

                // 查询默认普通用户角色信息，提取角色唯一标识
                RoleDO roleDO = roleDOMapper.selectByPrimaryKey(RoleConstants.COMMON_USER_ROLE_ID);

                // 将该用户的角色标识列表存入 Redis，指定初始容量为 1 减少扩容开销，供网关鉴权查询
                List<String> roles = new ArrayList<>(1);
                roles.add(roleDO.getRoleKey());
                String userRolesKey = RedisKeyConstants.buildUserRoleKey(userId);
                redisTemplate.opsForValue().set(userRolesKey, JsonUtils.toJsonString(roles));

                return userId;
            } catch (Exception e) {
                // 发生异常时标记事务回滚
                status.setRollbackOnly();
                log.error("==> 系统注册用户异常: ", e);
                return null;
            }
        });
    }
}
