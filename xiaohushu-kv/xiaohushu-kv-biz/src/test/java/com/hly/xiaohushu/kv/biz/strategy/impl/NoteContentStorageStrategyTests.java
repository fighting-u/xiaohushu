package com.hly.xiaohushu.kv.biz.strategy.impl;

import com.hly.xiaohushu.kv.biz.domain.dataobject.NoteContentDO;
import com.hly.xiaohushu.kv.biz.domain.dataobject.NoteContentMongoDO;
import com.hly.xiaohushu.kv.biz.domain.repository.cassandra.NoteContentRepository;
import com.hly.xiaohushu.kv.biz.domain.repository.mongo.NoteContentMongoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @author: hly
 * @date: 2026-12-26
 * @description: Cassandra 与 MongoDB 存储策略实现单元测试
 **/
@ExtendWith(MockitoExtension.class)
class NoteContentStorageStrategyTests {

    /**
     * 模拟的 Cassandra 笔记内容仓库。
     */
    @Mock
    private NoteContentRepository cassandraRepository;

    /**
     * 模拟的 MongoDB 笔记内容仓库。
     */
    @Mock
    private NoteContentMongoRepository mongoRepository;

    /**
     * 验证 Cassandra 策略的保存、查询、存在性校验与删除委托行为。
     */
    @Test
    void cassandraStrategyShouldDelegateCrudToCassandraRepository() {
        CassandraNoteContentStorageStrategy strategy = new CassandraNoteContentStorageStrategy(cassandraRepository);
        UUID id = UUID.randomUUID();

        strategy.save(id, "cassandra 内容");
        ArgumentCaptor<NoteContentDO> captor = ArgumentCaptor.forClass(NoteContentDO.class);
        verify(cassandraRepository).save(captor.capture());
        assertThat(captor.getValue().getId()).isEqualTo(id);
        assertThat(captor.getValue().getContent()).isEqualTo("cassandra 内容");

        when(cassandraRepository.findById(id)).thenReturn(Optional.of(
                NoteContentDO.builder().id(id).content("cassandra 内容").build()
        ));
        assertThat(strategy.findContentById(id)).contains("cassandra 内容");
        assertThat(strategy.existsById(id)).isTrue();

        strategy.deleteById(id);
        verify(cassandraRepository).deleteById(id);
    }

    /**
     * 验证 MongoDB 策略的保存、查询、存在性校验与删除委托行为。
     */
    @Test
    void mongoStrategyShouldDelegateCrudToMongoRepository() {
        MongoNoteContentStorageStrategy strategy = new MongoNoteContentStorageStrategy(mongoRepository);
        UUID id = UUID.randomUUID();
        String idStr = id.toString();

        strategy.save(id, "mongodb 内容");
        ArgumentCaptor<NoteContentMongoDO> captor = ArgumentCaptor.forClass(NoteContentMongoDO.class);
        verify(mongoRepository).save(captor.capture());
        assertThat(captor.getValue().getId()).isEqualTo(idStr);
        assertThat(captor.getValue().getContent()).isEqualTo("mongodb 内容");

        when(mongoRepository.findById(idStr)).thenReturn(Optional.of(
                NoteContentMongoDO.builder().id(idStr).content("mongodb 内容").build()
        ));
        when(mongoRepository.existsById(idStr)).thenReturn(true);
        assertThat(strategy.findContentById(id)).contains("mongodb 内容");
        assertThat(strategy.existsById(id)).isTrue();

        strategy.deleteById(id);
        verify(mongoRepository).deleteById(idStr);
    }
}
