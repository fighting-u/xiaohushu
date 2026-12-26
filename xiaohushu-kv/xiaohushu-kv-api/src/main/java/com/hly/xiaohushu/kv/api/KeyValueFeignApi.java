package com.hly.xiaohushu.kv.api;

import com.hly.framework.common.response.Response;
import com.hly.xiaohushu.kv.constant.ApiConstants;
import com.hly.xiaohushu.kv.dto.req.AddNoteContentReqDTO;
import com.hly.xiaohushu.kv.dto.req.DeleteNoteContentReqDTO;
import com.hly.xiaohushu.kv.dto.req.FindNoteContentReqDTO;
import com.hly.xiaohushu.kv.dto.req.UpdateNoteContentReqDTO;
import com.hly.xiaohushu.kv.dto.resp.FindNoteContentRspDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * @author: hly
 * @date: 2026-12-26
 * @description: KV 键值存储服务 OpenFeign 客户端接口
 **/
@FeignClient(name = ApiConstants.SERVICE_NAME)
public interface KeyValueFeignApi {

    /**
     * KV 控制器统一路径前缀。
     */
    String PREFIX = "/kv";

    /**
     * 远程调用 KV 服务新增笔记内容。
     *
     * @param addNoteContentReqDTO 新增笔记内容请求参数
     * @return 统一响应结果
     */
    @PostMapping(value = PREFIX + "/note/content/add")
    Response<?> addNoteContent(@RequestBody AddNoteContentReqDTO addNoteContentReqDTO);

    /**
     * 远程调用 KV 服务查询笔记内容。
     *
     * @param findNoteContentReqDTO 查询笔记内容请求参数
     * @return 笔记内容响应结果
     */
    @PostMapping(value = PREFIX + "/note/content/find")
    Response<FindNoteContentRspDTO> findNoteContent(@RequestBody FindNoteContentReqDTO findNoteContentReqDTO);

    /**
     * 远程调用 KV 服务修改笔记内容。
     *
     * @param updateNoteContentReqDTO 修改笔记内容请求参数
     * @return 统一响应结果
     */
    @PostMapping(value = PREFIX + "/note/content/update")
    Response<?> updateNoteContent(@RequestBody UpdateNoteContentReqDTO updateNoteContentReqDTO);

    /**
     * 远程调用 KV 服务删除笔记内容。
     *
     * @param deleteNoteContentReqDTO 删除笔记内容请求参数
     * @return 统一响应结果
     */
    @PostMapping(value = PREFIX + "/note/content/delete")
    Response<?> deleteNoteContent(@RequestBody DeleteNoteContentReqDTO deleteNoteContentReqDTO);
}
