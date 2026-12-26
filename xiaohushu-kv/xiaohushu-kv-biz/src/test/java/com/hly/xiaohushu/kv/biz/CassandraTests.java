package com.hly.xiaohushu.kv.biz;

import com.hly.framework.common.util.JsonUtils;
import com.hly.xiaohushu.kv.biz.domain.dataobject.NoteContentDO;
import com.hly.xiaohushu.kv.biz.domain.repository.cassandra.NoteContentRepository;
import com.hly.xiaohushu.kv.biz.strategy.NoteContentStorageStrategy;
import com.hly.xiaohushu.kv.biz.strategy.impl.CassandraNoteContentStorageStrategy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestConstructor;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * @author: hly
 * @date: 2026-12-26
 * @description: Cassandra 笔记内容增删改查单元测试（各用例独立自包含，自动验证并清理测试数据）
 **/
@SpringBootTest(properties = {
        "spring.cloud.nacos.discovery.enabled=false"
})
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@RequiredArgsConstructor
@Slf4j
class CassandraTests {

    /**
     * 笔记内容 Cassandra 数据访问接口。
     */
    private final NoteContentRepository noteContentRepository;

    /**
     * 当前生效的笔记内容存储策略，默认应为 Cassandra 策略。
     */
    private final NoteContentStorageStrategy noteContentStorageStrategy;

    /**
     * 验证默认配置下激活的是 Cassandra 存储策略，且未触发 MongoDB 自动连接。
     */
    @Test
    void testDefaultStrategyIsCassandra() {
        assertTrue(noteContentStorageStrategy instanceof CassandraNoteContentStorageStrategy);
    }

    /**
     * 测试向 Cassandra 插入笔记内容数据，并回查断言与清理测试数据。
     */
    @Test
    void testInsert() {
        UUID id = UUID.randomUUID();
        NoteContentDO note = NoteContentDO.builder()
                .id(id)
                .content("代码测试笔记内容插入")
                .build();

        try {
            // 插入数据
            noteContentRepository.save(note);

            // 回查验证
            NoteContentDO result = noteContentRepository.findById(id)
                    .orElseThrow();
            assertEquals(note.getId(), result.getId());
            assertEquals(note.getContent(), result.getContent());
        } finally {
            // 清理测试数据
            noteContentRepository.deleteById(id);
        }
    }

    /**
     * 测试修改 Cassandra 中的笔记内容数据（主键一致时 save 即更新），并回查断言与清理测试数据。
     */
    @Test
    void testUpdate() {
        UUID id = UUID.randomUUID();
        NoteContentDO initialNote = NoteContentDO.builder()
                .id(id)
                .content("代码测试笔记内容插入")
                .build();
        NoteContentDO updatedNote = NoteContentDO.builder()
                .id(id)
                .content("代码测试笔记内容更新")
                .build();

        try {
            // 先预置一条记录
            noteContentRepository.save(initialNote);

            // 保持主键一致，使用 save 完成更新
            noteContentRepository.save(updatedNote);

            // 回查验证更新结果
            NoteContentDO result = noteContentRepository.findById(id)
                    .orElseThrow();
            assertEquals(updatedNote.getId(), result.getId());
            assertEquals(updatedNote.getContent(), result.getContent());
        } finally {
            // 清理测试数据
            noteContentRepository.deleteById(id);
        }
    }

    /**
     * 测试根据主键查询 Cassandra 中的笔记内容数据，打印 JSON 日志并断言结果。
     */
    @Test
    void testSelect() {
        UUID id = UUID.randomUUID();
        NoteContentDO note = NoteContentDO.builder()
                .id(id)
                .content("代码测试笔记内容查询")
                .build();

        try {
            // 先预置待查询数据
            noteContentRepository.save(note);

            // 按主键查询并断言
            Optional<NoteContentDO> optional = noteContentRepository.findById(id);
            assertTrue(optional.isPresent());
            NoteContentDO result = optional.orElseThrow();
            log.info("查询结果：{}", JsonUtils.toJsonString(result));
            assertEquals(note.getId(), result.getId());
            assertEquals(note.getContent(), result.getContent());
        } finally {
            // 清理测试数据
            noteContentRepository.deleteById(id);
        }
    }

    /**
     * 测试根据主键删除 Cassandra 中的笔记内容数据，并断言记录已被清除。
     */
    @Test
    void testDelete() {
        UUID id = UUID.randomUUID();
        NoteContentDO note = NoteContentDO.builder()
                .id(id)
                .content("代码测试笔记内容删除")
                .build();

        try {
            // 先预置待删除数据
            noteContentRepository.save(note);
            assertTrue(noteContentRepository.findById(id).isPresent());

            // 按主键删除并验证已不存在
            noteContentRepository.deleteById(id);
            assertTrue(noteContentRepository.findById(id).isEmpty());
        } finally {
            // 兜底清理，防止中途断言失败残留测试数据
            noteContentRepository.deleteById(id);
        }
    }
}
