package com.hly.xiaohushu.kv.biz.domain.dataobject;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.cassandra.core.mapping.PrimaryKey;
import org.springframework.data.cassandra.core.mapping.Table;

import java.util.UUID;

/**
 * @author: hly
 * @date: 2026-12-26
 * @description: 笔记内容实体类（映射 Cassandra note_content 表）
 **/
@Table("note_content")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NoteContentDO {

    /**
     * 笔记内容主键 ID（UUID）。
     */
    @PrimaryKey("id")
    private UUID id;

    /**
     * 笔记正文内容。
     */
    private String content;
}
