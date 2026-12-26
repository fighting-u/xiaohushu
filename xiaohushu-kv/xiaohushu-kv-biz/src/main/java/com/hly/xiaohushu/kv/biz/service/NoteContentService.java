package com.hly.xiaohushu.kv.biz.service;

import com.hly.framework.common.response.Response;
import com.hly.xiaohushu.kv.dto.req.AddNoteContentReqDTO;
import com.hly.xiaohushu.kv.dto.req.DeleteNoteContentReqDTO;
import com.hly.xiaohushu.kv.dto.req.FindNoteContentReqDTO;
import com.hly.xiaohushu.kv.dto.req.UpdateNoteContentReqDTO;
import com.hly.xiaohushu.kv.dto.resp.FindNoteContentRspDTO;

/**
 * @author: hly
 * @date: 2026-12-26
 * @description: 笔记内容存储业务接口
 **/
public interface NoteContentService {

    /**
     * 添加笔记内容。
     *
     * @param addNoteContentReqDTO 新增笔记内容请求参数
     * @return 统一响应结果
     */
    Response<?> addNoteContent(AddNoteContentReqDTO addNoteContentReqDTO);

    /**
     * 查询笔记内容。
     *
     * @param findNoteContentReqDTO 查询笔记内容请求参数
     * @return 笔记内容响应结果
     */
    Response<FindNoteContentRspDTO> findNoteContent(FindNoteContentReqDTO findNoteContentReqDTO);

    /**
     * 修改笔记内容。
     *
     * @param updateNoteContentReqDTO 修改笔记内容请求参数
     * @return 统一响应结果
     */
    Response<?> updateNoteContent(UpdateNoteContentReqDTO updateNoteContentReqDTO);

    /**
     * 删除笔记内容。
     *
     * @param deleteNoteContentReqDTO 删除笔记内容请求参数
     * @return 统一响应结果
     */
    Response<?> deleteNoteContent(DeleteNoteContentReqDTO deleteNoteContentReqDTO);
}
