package com.hly.xiaohushu.kv.biz.service.impl;

import com.hly.framework.common.exception.BizException;
import com.hly.framework.common.response.Response;
import com.hly.xiaohushu.kv.biz.enums.ResponseCodeEnum;
import com.hly.xiaohushu.kv.biz.service.NoteContentService;
import com.hly.xiaohushu.kv.biz.strategy.NoteContentStorageStrategy;
import com.hly.xiaohushu.kv.dto.req.AddNoteContentReqDTO;
import com.hly.xiaohushu.kv.dto.req.DeleteNoteContentReqDTO;
import com.hly.xiaohushu.kv.dto.req.FindNoteContentReqDTO;
import com.hly.xiaohushu.kv.dto.req.UpdateNoteContentReqDTO;
import com.hly.xiaohushu.kv.dto.resp.FindNoteContentRspDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

/**
 * @author: hly
 * @date: 2026-12-26
 * @description: Key-Value 笔记内容存储业务实现类（通过存储策略解耦 Cassandra 与 MongoDB）
 **/
@Service
@RequiredArgsConstructor
@Slf4j
public class NoteContentServiceImpl implements NoteContentService {

    /**
     * 当前生效的笔记内容存储策略（由 kv.storage.type 决定）。
     */
    private final NoteContentStorageStrategy noteContentStorageStrategy;

    /**
     * 添加笔记内容。
     *
     * @param addNoteContentReqDTO 新增笔记内容请求参数
     * @return 统一响应结果
     */
    @Override
    public Response<?> addNoteContent(AddNoteContentReqDTO addNoteContentReqDTO) {
        // 笔记 ID（后续接入笔记服务时使用）
        Long noteId = addNoteContentReqDTO.getNoteId();
        // 笔记内容
        String content = addNoteContentReqDTO.getContent();

        // TODO: 暂时用 UUID，目的是为了下一章讲解压测，不用动态传笔记 ID；后续改为笔记服务传过来的笔记 ID
        UUID contentUuid = UUID.randomUUID();
        noteContentStorageStrategy.save(contentUuid, content);
        log.debug("==> 新增笔记内容成功，请求 noteId: {}, 存储 UUID: {}", noteId, contentUuid);
        return Response.success();
    }

    /**
     * 查询笔记内容。
     *
     * @param findNoteContentReqDTO 查询笔记内容请求参数
     * @return 笔记内容响应结果
     * @throws BizException 参数 UUID 非法或笔记内容不存在时抛出
     */
    @Override
    public Response<FindNoteContentRspDTO> findNoteContent(FindNoteContentReqDTO findNoteContentReqDTO) {
        UUID noteId = parseNoteUuid(findNoteContentReqDTO.getNoteId());

        // 通过当前存储策略按主键查询笔记内容
        Optional<String> contentOptional = noteContentStorageStrategy.findContentById(noteId);

        // 若笔记内容不存在，抛出业务异常
        if (contentOptional.isEmpty()) {
            throw new BizException(ResponseCodeEnum.NOTE_CONTENT_NOT_FOUND);
        }

        // 构建返回 DTO
        FindNoteContentRspDTO findNoteContentRspDTO = FindNoteContentRspDTO.builder()
                .noteId(noteId)
                .content(contentOptional.get())
                .build();

        return Response.success(findNoteContentRspDTO);
    }

    /**
     * 修改笔记内容。
     *
     * @param updateNoteContentReqDTO 修改笔记内容请求参数
     * @return 统一响应结果
     * @throws BizException 参数 UUID 非法或笔记内容不存在时抛出
     */
    @Override
    public Response<?> updateNoteContent(UpdateNoteContentReqDTO updateNoteContentReqDTO) {
        UUID noteId = parseNoteUuid(updateNoteContentReqDTO.getNoteId());

        // 先校验原笔记内容是否存在，避免误将修改操作变为新增
        if (!noteContentStorageStrategy.existsById(noteId)) {
            throw new BizException(ResponseCodeEnum.NOTE_CONTENT_NOT_FOUND);
        }

        // 保持主键一致，覆盖更新正文内容
        noteContentStorageStrategy.save(noteId, updateNoteContentReqDTO.getContent());

        return Response.success();
    }

    /**
     * 删除笔记内容。
     *
     * @param deleteNoteContentReqDTO 删除笔记内容请求参数
     * @return 统一响应结果
     * @throws BizException 参数 UUID 非法时抛出
     */
    @Override
    public Response<?> deleteNoteContent(DeleteNoteContentReqDTO deleteNoteContentReqDTO) {
        UUID noteId = parseNoteUuid(deleteNoteContentReqDTO.getNoteId());

        // 通过当前存储策略按主键删除笔记内容
        noteContentStorageStrategy.deleteById(noteId);

        return Response.success();
    }

    /**
     * 将字符串形式的笔记 ID 解析为 UUID。
     *
     * @param noteIdStr 笔记 ID 字符串
     * @return 解析后的 UUID
     * @throws BizException 字符串格式不符合 UUID 规范时抛出参数错误异常
     */
    private UUID parseNoteUuid(String noteIdStr) {
        try {
            return UUID.fromString(noteIdStr);
        } catch (IllegalArgumentException e) {
            log.warn("==> 非法的笔记 UUID 参数: {}", noteIdStr);
            throw new BizException(ResponseCodeEnum.PARAM_NOT_VALID);
        }
    }
}
