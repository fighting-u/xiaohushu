package com.hly.xiaohushu.user.biz.service.impl;

import com.google.common.base.Preconditions;
import com.hly.framework.biz.context.holder.LoginUserContextHolder;
import com.hly.framework.common.exception.BizException;
import com.hly.framework.common.response.Response;
import com.hly.framework.common.util.ParamUtils;
import com.hly.xiaohushu.user.biz.domain.dataobject.UserDO;
import com.hly.xiaohushu.user.biz.domain.mapper.UserDOMapper;
import com.hly.xiaohushu.user.biz.enums.ResponseCodeEnum;
import com.hly.xiaohushu.user.biz.enums.SexEnum;
import com.hly.xiaohushu.user.biz.model.vo.UpdateUserInfoReqVO;
import com.hly.xiaohushu.user.biz.rpc.OssRpcService;
import com.hly.xiaohushu.user.biz.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.LocalDateTime;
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
}
