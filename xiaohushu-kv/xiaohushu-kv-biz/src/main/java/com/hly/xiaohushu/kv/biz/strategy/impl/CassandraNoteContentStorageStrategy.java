package com.hly.xiaohushu.kv.biz.strategy.impl;

import com.hly.xiaohushu.kv.biz.domain.dataobject.NoteContentDO;
import com.hly.xiaohushu.kv.biz.domain.repository.cassandra.NoteContentRepository;
import com.hly.xiaohushu.kv.biz.strategy.NoteContentStorageStrategy;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

/**
 * @author: hly
 * @date: 2026-12-26
 * @description: 基于 Cassandra 的笔记内容存储策略实现
 **/
@Component
@ConditionalOnProperty(prefix = "kv.storage", name = "type", havingValue = "cassandra", matchIfMissing = true)
@RequiredArgsConstructor
public class CassandraNoteContentStorageStrategy implements NoteContentStorageStrategy {

    /**
     * Cassandra 笔记内容仓库。
     */
    private final NoteContentRepository noteContentRepository;

    /**
     * 保存或更新笔记内容到 Cassandra。
     *
     * @param id      笔记内容主键 UUID
     * @param content 笔记正文内容
     */
    @Override
    public void save(UUID id, String content) {
        NoteContentDO noteContent = NoteContentDO.builder()
                .id(id)
                .content(content)
                .build();
        noteContentRepository.save(noteContent);
    }

    /**
     * 从 Cassandra 按主键查询笔记正文内容。
     *
     * @param id 笔记内容主键 UUID
     * @return 笔记正文内容
     */
    @Override
    public Optional<String> findContentById(UUID id) {
        return noteContentRepository.findById(id)
                .map(NoteContentDO::getContent);
    }

    /**
     * 判断 Cassandra 中是否存在指定主键的笔记内容。
     *
     * @param id 笔记内容主键 UUID
     * @return 存在返回 true，否则返回 false
     */
    @Override
    public boolean existsById(UUID id) {
        return noteContentRepository.findById(id).isPresent();
    }

    /**
     * 从 Cassandra 按主键删除笔记内容。
     *
     * @param id 笔记内容主键 UUID
     */
    @Override
    public void deleteById(UUID id) {
        noteContentRepository.deleteById(id);
    }
}
