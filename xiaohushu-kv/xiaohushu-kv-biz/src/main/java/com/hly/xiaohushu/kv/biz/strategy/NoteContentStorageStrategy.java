package com.hly.xiaohushu.kv.biz.strategy;

import java.util.Optional;
import java.util.UUID;

/**
 * @author: hly
 * @date: 2026-12-26
 * @description: 笔记内容键值存储策略接口，支持按配置切换不同底层存储引擎（如 Cassandra、MongoDB）
 **/
public interface NoteContentStorageStrategy {

    /**
     * 保存或更新笔记内容。
     *
     * @param id      笔记内容主键 UUID
     * @param content 笔记正文内容
     */
    void save(UUID id, String content);

    /**
     * 根据主键查询笔记正文内容。
     *
     * @param id 笔记内容主键 UUID
     * @return 笔记正文内容（不存在时返回 Optional.empty()）
     */
    Optional<String> findContentById(UUID id);

    /**
     * 判断指定主键的笔记内容是否存在。
     *
     * @param id 笔记内容主键 UUID
     * @return 存在返回 true，否则返回 false
     */
    boolean existsById(UUID id);

    /**
     * 根据主键删除笔记内容。
     *
     * @param id 笔记内容主键 UUID
     */
    void deleteById(UUID id);
}
