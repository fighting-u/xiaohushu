package com.hly.xiaohushu.kv.dto.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * @author: hly
 * @date: 2026-12-26
 * @description: 查询笔记内容响应出参 DTO
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FindNoteContentRspDTO {

    /**
     * 笔记内容主键 ID（UUID）。
     */
    private UUID noteId;

    /**
     * 笔记正文内容。
     */
    private String content;
}
