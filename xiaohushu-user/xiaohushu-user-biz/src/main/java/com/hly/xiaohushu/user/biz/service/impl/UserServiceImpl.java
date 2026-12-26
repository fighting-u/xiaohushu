package com.hly.xiaohushu.user.biz.service.impl;

import com.google.common.base.Preconditions;
import com.hly.framework.biz.context.holder.LoginUserContextHolder;
import com.hly.framework.common.enums.DeletedEnum;
import com.hly.framework.common.enums.StatusEnum;
import com.hly.framework.common.exception.BizException;
import com.hly.framework.common.response.Response;
import com.hly.framework.common.util.JsonUtils;
import com.hly.framework.common.util.ParamUtils;
import com.hly.xiaohushu.user.biz.constant.RedisKeyConstants;
import com.hly.xiaohushu.user.biz.constant.RoleConstants;
import com.hly.xiaohushu.user.biz.domain.dataobject.RoleDO;
import com.hly.xiaohushu.user.biz.domain.dataobject.UserDO;
import com.hly.xiaohushu.user.biz.domain.dataobject.UserRoleDO;
import com.hly.xiaohushu.user.biz.domain.mapper.RoleDOMapper;
import com.hly.xiaohushu.user.biz.domain.mapper.UserDOMapper;
import com.hly.xiaohushu.user.biz.domain.mapper.UserRoleDOMapper;
import com.hly.xiaohushu.user.biz.enums.ResponseCodeEnum;
import com.hly.xiaohushu.user.biz.enums.SexEnum;
import com.hly.xiaohushu.user.biz.model.vo.UpdateUserInfoReqVO;
import com.hly.xiaohushu.user.biz.rpc.OssRpcService;
import com.hly.xiaohushu.user.biz.service.UserService;
import com.hly.xiaohushu.user.dto.req.FindUserByPhoneReqDTO;
import com.hly.xiaohushu.user.dto.req.RegisterUserReqDTO;
import com.hly.xiaohushu.user.dto.req.UpdateUserPasswordReqDTO;
import com.hly.xiaohushu.user.dto.resp.FindUserByPhoneRspDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * @author: hly
 * @date: 2026-12-26
 * @description: 用户业务服务实现类。
 **/
@Service
@Slf4j
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    /**
     * 个人简介允许的最大字符数。
     */
    private static final int INTRODUCTION_MAX_LENGTH = 100;

    /**
     * 用户表数据访问层。
     */
    private final UserDOMapper userDOMapper;

    /**
     * 用户角色关联表数据访问层。
     */
    private final UserRoleDOMapper userRoleDOMapper;

    /**
     * 角色表数据访问层。
     */
    private final RoleDOMapper roleDOMapper;

    /**
     * Redis 操作模板。
     */
    private final RedisTemplate<String, Object> redisTemplate;

    /**
     * 对象存储服务 RPC 调用封装。
     */
    private final OssRpcService ossRpcService;

    /**
     * 按传入的非空字段校验并更新当前登录用户的信息。
     *
     * @param updateUserInfoReqVO 修改用户信息请求参数
     * @return 统一响应结果
     */
    @Override
    public Response<?> updateUserInfo(UpdateUserInfoReqVO updateUserInfoReqVO) {
        UserDO userDO = new UserDO();
        // 从登录上下文获取当前需要更新的用户 ID
        userDO.setId(LoginUserContextHolder.getUserId());
        // 标识位：判断本次请求是否有需要落库的变更
        boolean needUpdate = false;

        // 头像文件上传
        MultipartFile avatarFile = updateUserInfoReqVO.getAvatar();
        if (Objects.nonNull(avatarFile)) {
            String avatar = ossRpcService.uploadFile(avatarFile);
            log.info("==> 调用 oss 服务成功，上传头像，url：{}", avatar);
            // 若上传头像失败，则抛出业务异常
            if (!StringUtils.hasText(avatar)) {
                throw new BizException(ResponseCodeEnum.UPLOAD_AVATAR_FAIL);
            }
            userDO.setAvatar(avatar);
            needUpdate = true;
        }

        // 昵称校验与设置
        String nickname = updateUserInfoReqVO.getNickname();
        if (StringUtils.hasText(nickname)) {
            Preconditions.checkArgument(ParamUtils.checkNickname(nickname),
                    ResponseCodeEnum.NICK_NAME_VALID_FAIL.getErrorMessage());
            userDO.setNickname(nickname);
            needUpdate = true;
        }

        // 小狐书号校验与设置
        String xiaohushuId = updateUserInfoReqVO.getXiaohushuId();
        if (StringUtils.hasText(xiaohushuId)) {
            Preconditions.checkArgument(ParamUtils.checkXiaohushuId(xiaohushuId),
                    ResponseCodeEnum.XIAOHUSHU_ID_VALID_FAIL.getErrorMessage());
            userDO.setXiaohushuId(xiaohushuId);
            needUpdate = true;
        }

        // 性别校验与设置
        Integer sex = updateUserInfoReqVO.getSex();
        if (Objects.nonNull(sex)) {
            Preconditions.checkArgument(SexEnum.isValid(sex),
                    ResponseCodeEnum.SEX_VALID_FAIL.getErrorMessage());
            userDO.setSex(sex);
            needUpdate = true;
        }

        // 出生日期设置
        LocalDate birthday = updateUserInfoReqVO.getBirthday();
        if (Objects.nonNull(birthday)) {
            userDO.setBirthday(birthday);
            needUpdate = true;
        }

        // 个人简介校验与设置
        String introduction = updateUserInfoReqVO.getIntroduction();
        if (StringUtils.hasText(introduction)) {
            Preconditions.checkArgument(ParamUtils.checkLength(introduction, INTRODUCTION_MAX_LENGTH),
                    ResponseCodeEnum.INTRODUCTION_VALID_FAIL.getErrorMessage());
            userDO.setIntroduction(introduction);
            needUpdate = true;
        }

        // 个人主页背景图文件上传
        MultipartFile backgroundImgFile = updateUserInfoReqVO.getBackgroundImg();
        if (Objects.nonNull(backgroundImgFile)) {
            String backgroundImg = ossRpcService.uploadFile(backgroundImgFile);
            log.info("==> 调用 oss 服务成功，上传背景图，url：{}", backgroundImg);
            // 若上传背景图失败，则抛出业务异常
            if (!StringUtils.hasText(backgroundImg)) {
                throw new BizException(ResponseCodeEnum.UPLOAD_BACKGROUND_IMG_FAIL);
            }
            userDO.setBackgroundImg(backgroundImg);
            needUpdate = true;
        }

        // 仅当存在实际更新字段时才执行数据库更新
        if (needUpdate) {
            userDO.setUpdateTime(LocalDateTime.now());
            userDOMapper.updateByPrimaryKeySelective(userDO);
            // TODO: 若本次更新了头像或背景图，需在数据库更新成功后异步清理对象存储中此前保存的旧图片，避免产生孤儿文件占用存储空间
        }

        return Response.success();
    }

    /**
     * 用户注册：若手机号已存在则直接返回已有用户 ID；否则创建新用户、分配默认普通用户角色并写入 Redis 角色缓存。
     *
     * @param registerUserReqDTO 用户注册请求参数
     * @return 用户主键 ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Response<Long> register(RegisterUserReqDTO registerUserReqDTO) {
        String phone = registerUserReqDTO.getPhone();

        // 先判断该手机号是否已被注册
        UserDO existingUser = userDOMapper.selectByPhone(phone);
        log.info("==> 用户是否注册, phone: {}, userDO: {}", phone, JsonUtils.toJsonString(existingUser));

        // 若已注册，则直接返回已有用户 ID
        if (Objects.nonNull(existingUser)) {
            return Response.success(existingUser.getId());
        }

        // 获取全局自增的小狐书号 ID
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
        Long userId = userDO.getId();

        // 给该用户分配默认普通用户角色
        UserRoleDO userRoleDO = UserRoleDO.builder()
                .userId(userId)
                .roleId(RoleConstants.COMMON_USER_ROLE_ID)
                .createTime(LocalDateTime.now())
                .updateTime(LocalDateTime.now())
                .isDeleted(DeletedEnum.NO.getValue())
                .build();
        userRoleDOMapper.insert(userRoleDO);

        // 查询默认角色标识并缓存该用户的角色集合到 Redis，供网关鉴权查询
        RoleDO roleDO = roleDOMapper.selectByPrimaryKey(RoleConstants.COMMON_USER_ROLE_ID);
        List<String> roles = new ArrayList<>(1);
        roles.add(roleDO.getRoleKey());
        String userRolesKey = RedisKeyConstants.buildUserRoleKey(userId);
        redisTemplate.opsForValue().set(userRolesKey, JsonUtils.toJsonString(roles));

        return Response.success(userId);
    }

    /**
     * 根据手机号查询用户 ID 与密文密码。
     *
     * @param findUserByPhoneReqDTO 手机号查询请求参数
     * @return 包含用户 ID 与密文密码的响应结果
     * @throws BizException 用户不存在时抛出 USER_NOT_FOUND
     */
    @Override
    public Response<FindUserByPhoneRspDTO> findByPhone(FindUserByPhoneReqDTO findUserByPhoneReqDTO) {
        String phone = findUserByPhoneReqDTO.getPhone();

        // 根据手机号查询用户信息
        UserDO userDO = userDOMapper.selectByPhone(phone);

        // 判空处理
        if (Objects.isNull(userDO)) {
            throw new BizException(ResponseCodeEnum.USER_NOT_FOUND);
        }

        // 构建返回 DTO
        FindUserByPhoneRspDTO findUserByPhoneRspDTO = FindUserByPhoneRspDTO.builder()
                .id(userDO.getId())
                .password(userDO.getPassword())
                .build();

        return Response.success(findUserByPhoneRspDTO);
    }

    /**
     * 更新当前登录用户的密码密文（通过网关及 Feign 透传的上下文获取当前用户 ID）。
     *
     * @param updateUserPasswordReqDTO 密码更新请求参数
     * @return 统一响应结果
     */
    @Override
    public Response<?> updatePassword(UpdateUserPasswordReqDTO updateUserPasswordReqDTO) {
        // 获取当前请求对应的用户 ID
        Long userId = LoginUserContextHolder.getUserId();

        UserDO userDO = UserDO.builder()
                .id(userId)
                .password(updateUserPasswordReqDTO.getEncodePassword()) // 加密后的密码
                .updateTime(LocalDateTime.now())
                .build();
        // 更新密码
        userDOMapper.updateByPrimaryKeySelective(userDO);

        return Response.success();
    }
}
