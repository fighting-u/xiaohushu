package com.hly.xiaohushu.kv.biz.domain.repository.mongo;

import com.hly.xiaohushu.kv.biz.domain.dataobject.NoteContentMongoDO;
import org.springframework.data.mongodb.repository.MongoRepository;

/**
 * @author: hly
 * @date: 2026-12-26
 * @description: 笔记内容 MongoDB 数据访问层接口
 **/
public interface NoteContentMongoRepository extends MongoRepository<NoteContentMongoDO, String> {
}
