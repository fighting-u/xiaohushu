package com.hly.xiaohushu.kv.dto.req;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author: hly
 * @date: 2026-12-26
 * @description: 新增笔记内容请求入参 DTO
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AddNoteContentReqDTO {

    /**
     * 笔记 ID，由上游笔记服务生成并传入。
     */
    @NotNull(message = "笔记 ID 不能为空")
    private Long noteId;

    /**
     * 笔记正文内容。
     */
    @NotBlank(message = "笔记内容不能为空")
    private String content;
}
