package com.hly.xiaohushu.kv.biz.domain.repository.cassandra;

import com.hly.xiaohushu.kv.biz.domain.dataobject.NoteContentDO;
import org.springframework.data.cassandra.repository.CassandraRepository;

import java.util.UUID;

/**
 * @author: hly
 * @date: 2026-12-26
 * @description: 笔记内容 Cassandra 数据访问层接口
 **/
public interface NoteContentRepository extends CassandraRepository<NoteContentDO, UUID> {
}
