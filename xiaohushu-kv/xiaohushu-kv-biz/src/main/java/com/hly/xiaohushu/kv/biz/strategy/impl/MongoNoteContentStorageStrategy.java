package com.hly.xiaohushu.kv.biz.strategy.impl;

import com.hly.xiaohushu.kv.biz.domain.dataobject.NoteContentMongoDO;
import com.hly.xiaohushu.kv.biz.domain.repository.mongo.NoteContentMongoRepository;
import com.hly.xiaohushu.kv.biz.strategy.NoteContentStorageStrategy;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

/**
 * @author: hly
 * @date: 2026-12-26
 * @description: 基于 MongoDB 的笔记内容存储策略实现
 **/
@Component
@ConditionalOnProperty(prefix = "kv.storage", name = "type", havingValue = "mongodb")
@RequiredArgsConstructor
public class MongoNoteContentStorageStrategy implements NoteContentStorageStrategy {

    /**
     * MongoDB 笔记内容仓库。
     */
    private final NoteContentMongoRepository noteContentMongoRepository;

    /**
     * 保存或更新笔记内容到 MongoDB。
     *
     * @param id      笔记内容主键 UUID
     * @param content 笔记正文内容
     */
    @Override
    public void save(UUID id, String content) {
        NoteContentMongoDO noteContent = NoteContentMongoDO.builder()
                .id(id.toString())
                .content(content)
                .build();
        noteContentMongoRepository.save(noteContent);
    }

    /**
     * 从 MongoDB 按主键查询笔记正文内容。
     *
     * @param id 笔记内容主键 UUID
     * @return 笔记正文内容
     */
    @Override
    public Optional<String> findContentById(UUID id) {
        return noteContentMongoRepository.findById(id.toString())
                .map(NoteContentMongoDO::getContent);
    }

    /**
     * 判断 MongoDB 中是否存在指定主键的笔记内容。
     *
     * @param id 笔记内容主键 UUID
     * @return 存在返回 true，否则返回 false
     */
    @Override
    public boolean existsById(UUID id) {
        return noteContentMongoRepository.existsById(id.toString());
    }

    /**
     * 从 MongoDB 按主键删除笔记内容。
     *
     * @param id 笔记内容主键 UUID
     */
    @Override
    public void deleteById(UUID id) {
        noteContentMongoRepository.deleteById(id.toString());
    }
}
