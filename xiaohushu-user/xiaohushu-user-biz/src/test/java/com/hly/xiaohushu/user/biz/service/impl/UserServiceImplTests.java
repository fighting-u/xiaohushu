package com.hly.xiaohushu.user.biz.service.impl;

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
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @author: hly
 * @date: 2026-12-26
 * @description: 用户信息修改业务与参数校验单元测试。
 **/
@ExtendWith(MockitoExtension.class)
class UserServiceImplTests {

    /**
     * 模拟用户表 Mapper。
     */
    @Mock
    private UserDOMapper userDOMapper;

    /**
     * 模拟对象存储 RPC 调用封装服务。
     */
    @Mock
    private OssRpcService ossRpcService;

    /**
     * 被测的用户业务实现类。
     */
    @InjectMocks
    private UserServiceImpl userService;

    /**
     * 清理测试线程中的登录用户上下文，避免用例间相互影响。
     */
    @AfterEach
    void tearDown() {
        LoginUserContextHolder.remove();
    }

    /**
     * 验证合法参数能够正确组装 UserDO 并调用选择性更新接口。
     */
    @Test
    void testUpdateUserInfoSuccess() {
        LoginUserContextHolder.setUserId(1001L);

        UpdateUserInfoReqVO reqVO = UpdateUserInfoReqVO.builder()
                .nickname("小狐狸同学")
                .xiaohushuId("fox_user_01")
                .sex(SexEnum.MAN.getValue())
                .birthday(LocalDate.of(2000, 5, 20))
                .introduction("热爱分享生活与技术")
                .build();

        Response<?> response = userService.updateUserInfo(reqVO);

        assertThat(response.isSuccess()).isTrue();
        ArgumentCaptor<UserDO> captor = ArgumentCaptor.forClass(UserDO.class);
        verify(userDOMapper).updateByPrimaryKeySelective(captor.capture());

        UserDO saved = captor.getValue();
        assertThat(saved.getId()).isEqualTo(1001L);
        assertThat(saved.getNickname()).isEqualTo("小狐狸同学");
        assertThat(saved.getXiaohushuId()).isEqualTo("fox_user_01");
        assertThat(saved.getSex()).isEqualTo(1);
        assertThat(saved.getBirthday()).isEqualTo(LocalDate.of(2000, 5, 20));
        assertThat(saved.getIntroduction()).isEqualTo("热爱分享生活与技术");
        assertThat(saved.getUpdateTime()).isNotNull();
    }

    /**
     * 验证未传入任何有效更新字段时，不触发数据库更新操作。
     */
    @Test
    void testUpdateUserInfoNoFieldsChanged() {
        LoginUserContextHolder.setUserId(1002L);

        UpdateUserInfoReqVO reqVO = UpdateUserInfoReqVO.builder()
                .nickname("   ")
                .introduction("")
                .build();

        Response<?> response = userService.updateUserInfo(reqVO);

        assertThat(response.isSuccess()).isTrue();
        verify(userDOMapper, never()).updateByPrimaryKeySelective(any());
    }

    /**
     * 验证非法昵称、小狐书号、性别与个人简介会触发参数校验异常。
     */
    @Test
    void testUpdateUserInfoValidationFailures() {
        LoginUserContextHolder.setUserId(1003L);

        assertThatThrownBy(() -> userService.updateUserInfo(
                UpdateUserInfoReqVO.builder().nickname("bad@name").build()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage(ResponseCodeEnum.NICK_NAME_VALID_FAIL.getErrorMessage());

        assertThatThrownBy(() -> userService.updateUserInfo(
                UpdateUserInfoReqVO.builder().xiaohushuId("abc").build()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage(ResponseCodeEnum.XIAOHUSHU_ID_VALID_FAIL.getErrorMessage());

        assertThatThrownBy(() -> userService.updateUserInfo(
                UpdateUserInfoReqVO.builder().sex(9).build()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage(ResponseCodeEnum.SEX_VALID_FAIL.getErrorMessage());

        assertThatThrownBy(() -> userService.updateUserInfo(
                UpdateUserInfoReqVO.builder().introduction("a".repeat(101)).build()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage(ResponseCodeEnum.INTRODUCTION_VALID_FAIL.getErrorMessage());

        verify(userDOMapper, never()).updateByPrimaryKeySelective(any());
    }

    /**
     * 验证 ParamUtils 工具类的边界条件校验逻辑。
     */
    @Test
    void testParamUtilsBoundaryConditions() {
        assertThat(ParamUtils.checkNickname("ab")).isTrue();
        assertThat(ParamUtils.checkNickname("a")).isFalse();
        assertThat(ParamUtils.checkNickname("a".repeat(25))).isFalse();
        assertThat(ParamUtils.checkNickname("hello!")).isFalse();

        assertThat(ParamUtils.checkXiaohushuId("user_1")).isTrue();
        assertThat(ParamUtils.checkXiaohushuId("short")).isFalse();
        assertThat(ParamUtils.checkXiaohushuId("invalid-id")).isFalse();

        assertThat(ParamUtils.checkLength("简介", 100)).isTrue();
        assertThat(ParamUtils.checkLength("", 100)).isFalse();
        assertThat(ParamUtils.checkLength("a".repeat(101), 100)).isFalse();
    }

    /**
     * 验证头像与背景图 RPC 上传成功后能写入 UserDO 并更新数据库。
     */
    @Test
    void testUpdateUserInfoWithAvatarAndBackgroundImgSuccess() {
        LoginUserContextHolder.setUserId(1004L);
        MockMultipartFile avatarFile = new MockMultipartFile("avatar", "avatar.png", "image/png", "img".getBytes());
        MockMultipartFile bgFile = new MockMultipartFile("backgroundImg", "bg.png", "image/png", "bg".getBytes());
        when(ossRpcService.uploadFile(avatarFile)).thenReturn("http://oss.test/avatar.png");
        when(ossRpcService.uploadFile(bgFile)).thenReturn("http://oss.test/bg.png");

        UpdateUserInfoReqVO reqVO = UpdateUserInfoReqVO.builder()
                .avatar(avatarFile)
                .backgroundImg(bgFile)
                .build();

        Response<?> response = userService.updateUserInfo(reqVO);

        assertThat(response.isSuccess()).isTrue();
        ArgumentCaptor<UserDO> captor = ArgumentCaptor.forClass(UserDO.class);
        verify(userDOMapper).updateByPrimaryKeySelective(captor.capture());
        assertThat(captor.getValue().getAvatar()).isEqualTo("http://oss.test/avatar.png");
        assertThat(captor.getValue().getBackgroundImg()).isEqualTo("http://oss.test/bg.png");
    }

    /**
     * 验证头像上传失败时抛出 UPLOAD_AVATAR_FAIL 业务异常。
     */
    @Test
    void testUpdateUserInfoAvatarUploadFail() {
        LoginUserContextHolder.setUserId(1005L);
        MockMultipartFile avatarFile = new MockMultipartFile("avatar", "avatar.png", "image/png", "img".getBytes());
        when(ossRpcService.uploadFile(avatarFile)).thenReturn(null);

        assertThatThrownBy(() -> userService.updateUserInfo(
                UpdateUserInfoReqVO.builder().avatar(avatarFile).build()))
                .isInstanceOf(BizException.class)
                .extracting("errorCode", "errorMessage")
                .containsExactly(
                        ResponseCodeEnum.UPLOAD_AVATAR_FAIL.getErrorCode(),
                        ResponseCodeEnum.UPLOAD_AVATAR_FAIL.getErrorMessage()
                );

        verify(userDOMapper, never()).updateByPrimaryKeySelective(any());
    }

    /**
     * 验证背景图上传失败时抛出 UPLOAD_BACKGROUND_IMG_FAIL 业务异常。
     */
    @Test
    void testUpdateUserInfoBackgroundImgUploadFail() {
        LoginUserContextHolder.setUserId(1006L);
        MockMultipartFile bgFile = new MockMultipartFile("backgroundImg", "bg.png", "image/png", "bg".getBytes());
        when(ossRpcService.uploadFile(bgFile)).thenReturn("");

        assertThatThrownBy(() -> userService.updateUserInfo(
                UpdateUserInfoReqVO.builder().backgroundImg(bgFile).build()))
                .isInstanceOf(BizException.class)
                .extracting("errorCode", "errorMessage")
                .containsExactly(
                        ResponseCodeEnum.UPLOAD_BACKGROUND_IMG_FAIL.getErrorCode(),
                        ResponseCodeEnum.UPLOAD_BACKGROUND_IMG_FAIL.getErrorMessage()
                );

        verify(userDOMapper, never()).updateByPrimaryKeySelective(any());
    }
}
