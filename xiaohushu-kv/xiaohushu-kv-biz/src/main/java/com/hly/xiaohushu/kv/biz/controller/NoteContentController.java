package com.hly.xiaohushu.kv.biz.controller;

import com.hly.framework.common.response.Response;
import com.hly.xiaohushu.kv.biz.service.NoteContentService;
import com.hly.xiaohushu.kv.dto.req.AddNoteContentReqDTO;
import com.hly.xiaohushu.kv.dto.req.DeleteNoteContentReqDTO;
import com.hly.xiaohushu.kv.dto.req.FindNoteContentReqDTO;
import com.hly.xiaohushu.kv.dto.req.UpdateNoteContentReqDTO;
import com.hly.xiaohushu.kv.dto.resp.FindNoteContentRspDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author: hly
 * @date: 2026-12-26
 * @description: 笔记内容 KV 存储控制器
 **/
@RestController
@RequestMapping("/kv")
@RequiredArgsConstructor
@Slf4j
public class NoteContentController {

    /**
     * 笔记内容存储业务服务。
     */
    private final NoteContentService noteContentService;

    /**
     * 新增笔记内容接口。
     *
     * @param addNoteContentReqDTO 新增笔记内容请求参数
     * @return 统一响应结果
     */
    @PostMapping(value = "/note/content/add")
    public Response<?> addNoteContent(@Validated @RequestBody AddNoteContentReqDTO addNoteContentReqDTO) {
        return noteContentService.addNoteContent(addNoteContentReqDTO);
    }

    /**
     * 查询笔记内容接口。
     *
     * @param findNoteContentReqDTO 查询笔记内容请求参数
     * @return 笔记内容响应结果
     */
    @PostMapping(value = "/note/content/find")
    public Response<FindNoteContentRspDTO> findNoteContent(@Validated @RequestBody FindNoteContentReqDTO findNoteContentReqDTO) {
        return noteContentService.findNoteContent(findNoteContentReqDTO);
    }

    /**
     * 修改笔记内容接口。
     *
     * @param updateNoteContentReqDTO 修改笔记内容请求参数
     * @return 统一响应结果
     */
    @PostMapping(value = "/note/content/update")
    public Response<?> updateNoteContent(@Validated @RequestBody UpdateNoteContentReqDTO updateNoteContentReqDTO) {
        return noteContentService.updateNoteContent(updateNoteContentReqDTO);
    }

    /**
     * 删除笔记内容接口。
     *
     * @param deleteNoteContentReqDTO 删除笔记内容请求参数
     * @return 统一响应结果
     */
    @PostMapping(value = "/note/content/delete")
    public Response<?> deleteNoteContent(@Validated @RequestBody DeleteNoteContentReqDTO deleteNoteContentReqDTO) {
        return noteContentService.deleteNoteContent(deleteNoteContentReqDTO);
    }
}
