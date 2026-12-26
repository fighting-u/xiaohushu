package com.hly.xiaohushu.kv.biz.domain.dataobject;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * @author: hly
 * @date: 2026-12-26
 * @description: 笔记内容文档实体类（映射 MongoDB note_content 集合）
 **/
@Document(collection = "note_content")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NoteContentMongoDO {

    /**
     * 笔记内容主键 ID（使用 UUID 字符串存储，便于跨工具查看和索引）。
     */
    @Id
    private String id;

    /**
     * 笔记正文内容。
     */
    private String content;
}
