package com.hly.xiaohushu.kv.biz.service.impl;

import com.hly.framework.common.exception.BizException;
import com.hly.framework.common.response.Response;
import com.hly.xiaohushu.kv.biz.domain.dataobject.NoteContentDO;
import com.hly.xiaohushu.kv.biz.domain.repository.NoteContentRepository;
import com.hly.xiaohushu.kv.biz.enums.ResponseCodeEnum;
import com.hly.xiaohushu.kv.dto.req.AddNoteContentReqDTO;
import com.hly.xiaohushu.kv.dto.req.DeleteNoteContentReqDTO;
import com.hly.xiaohushu.kv.dto.req.FindNoteContentReqDTO;
import com.hly.xiaohushu.kv.dto.req.UpdateNoteContentReqDTO;
import com.hly.xiaohushu.kv.dto.resp.FindNoteContentRspDTO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @author: hly
 * @date: 2026-12-26
 * @description: NoteContentServiceImpl 单元测试，覆盖增删改查正常流与业务异常流
 **/
@ExtendWith(MockitoExtension.class)
class NoteContentServiceImplTests {

    /**
     * 模拟的笔记内容 Cassandra 仓库。
     */
    @Mock
    private NoteContentRepository noteContentRepository;

    /**
     * 待测试的笔记内容业务服务实现。
     */
    @InjectMocks
    private NoteContentServiceImpl noteContentService;

    /**
     * 测试新增笔记内容，验证生成 UUID 主键并保存正文内容。
     */
    @Test
    void addNoteContentShouldSaveGeneratedUuidAndContent() {
        AddNoteContentReqDTO reqDTO = AddNoteContentReqDTO.builder()
                .noteId(1L)
                .content("笔记内容测试")
                .build();

        Response<?> response = noteContentService.addNoteContent(reqDTO);

        assertThat(response.isSuccess()).isTrue();
        ArgumentCaptor<NoteContentDO> captor = ArgumentCaptor.forClass(NoteContentDO.class);
        verify(noteContentRepository).save(captor.capture());
        assertThat(captor.getValue().getId()).isNotNull();
        assertThat(captor.getValue().getContent()).isEqualTo("笔记内容测试");
    }

    /**
     * 测试查询已存在的笔记内容，验证返回对应的 noteId 与 content。
     */
    @Test
    void findNoteContentShouldReturnContentWhenFound() {
        UUID uuid = UUID.randomUUID();
        when(noteContentRepository.findById(uuid)).thenReturn(Optional.of(
                NoteContentDO.builder().id(uuid).content("查询测试内容").build()
        ));

        Response<FindNoteContentRspDTO> response = noteContentService.findNoteContent(
                FindNoteContentReqDTO.builder().noteId(uuid.toString()).build()
        );

        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getData()).isNotNull();
        assertThat(response.getData().getNoteId()).isEqualTo(uuid);
        assertThat(response.getData().getContent()).isEqualTo("查询测试内容");
    }

    /**
     * 测试查询不存在的笔记内容，验证抛出 NOTE_CONTENT_NOT_FOUND 业务异常。
     */
    @Test
    void findNoteContentShouldThrowWhenNotFound() {
        UUID uuid = UUID.randomUUID();
        when(noteContentRepository.findById(uuid)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> noteContentService.findNoteContent(
                FindNoteContentReqDTO.builder().noteId(uuid.toString()).build()
        ))
                .isInstanceOf(BizException.class)
                .satisfies(ex -> {
                    BizException bizEx = (BizException) ex;
                    assertThat(bizEx.getErrorCode()).isEqualTo(ResponseCodeEnum.NOTE_CONTENT_NOT_FOUND.getErrorCode());
                    assertThat(bizEx.getErrorMessage()).isEqualTo(ResponseCodeEnum.NOTE_CONTENT_NOT_FOUND.getErrorMessage());
                });
    }

    /**
     * 测试传入非法 UUID 时，验证抛出 PARAM_NOT_VALID 参数异常。
     */
    @Test
    void findNoteContentShouldThrowWhenUuidInvalid() {
        assertThatThrownBy(() -> noteContentService.findNoteContent(
                FindNoteContentReqDTO.builder().noteId("not-a-uuid").build()
        ))
                .isInstanceOf(BizException.class)
                .satisfies(ex -> {
                    BizException bizEx = (BizException) ex;
                    assertThat(bizEx.getErrorCode()).isEqualTo(ResponseCodeEnum.PARAM_NOT_VALID.getErrorCode());
                });
    }

    /**
     * 测试修改已存在的笔记内容，验证按原主键覆写正文。
     */
    @Test
    void updateNoteContentShouldSaveUpdatedContentWhenExists() {
        UUID uuid = UUID.randomUUID();
        when(noteContentRepository.findById(uuid)).thenReturn(Optional.of(
                NoteContentDO.builder().id(uuid).content("旧内容").build()
        ));

        Response<?> response = noteContentService.updateNoteContent(
                UpdateNoteContentReqDTO.builder().noteId(uuid.toString()).content("新内容").build()
        );

        assertThat(response.isSuccess()).isTrue();
        ArgumentCaptor<NoteContentDO> captor = ArgumentCaptor.forClass(NoteContentDO.class);
        verify(noteContentRepository).save(captor.capture());
        assertThat(captor.getValue().getId()).isEqualTo(uuid);
        assertThat(captor.getValue().getContent()).isEqualTo("新内容");
    }

    /**
     * 测试修改不存在的笔记内容，验证抛出 NOTE_CONTENT_NOT_FOUND 业务异常。
     */
    @Test
    void updateNoteContentShouldThrowWhenNotFound() {
        UUID uuid = UUID.randomUUID();
        when(noteContentRepository.findById(uuid)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> noteContentService.updateNoteContent(
                UpdateNoteContentReqDTO.builder().noteId(uuid.toString()).content("新内容").build()
        ))
                .isInstanceOf(BizException.class)
                .satisfies(ex -> {
                    BizException bizEx = (BizException) ex;
                    assertThat(bizEx.getErrorCode()).isEqualTo(ResponseCodeEnum.NOTE_CONTENT_NOT_FOUND.getErrorCode());
                });
    }

    /**
     * 测试删除笔记内容，验证调用 deleteById 并返回成功。
     */
    @Test
    void deleteNoteContentShouldDeleteByUuid() {
        UUID uuid = UUID.randomUUID();

        Response<?> response = noteContentService.deleteNoteContent(
                DeleteNoteContentReqDTO.builder().noteId(uuid.toString()).build()
        );

        assertThat(response.isSuccess()).isTrue();
        verify(noteContentRepository).deleteById(uuid);
    }
}
