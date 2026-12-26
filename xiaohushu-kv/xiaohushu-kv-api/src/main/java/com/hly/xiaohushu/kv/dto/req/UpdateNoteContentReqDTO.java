package com.hly.xiaohushu.kv.dto.req;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author: hly
 * @date: 2026-12-26
 * @description: 修改笔记内容请求入参 DTO
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UpdateNoteContentReqDTO {

    /**
     * 笔记内容主键 ID（UUID 字符串）。
     */
    @NotBlank(message = "笔记 ID 不能为空")
    private String noteId;

    /**
     * 更新后的笔记正文内容。
     */
    @NotBlank(message = "笔记内容不能为空")
    private String content;
}
