package com.hly.xiaohushu.kv.biz.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.data.mongo.MongoDataAutoConfiguration;
import org.springframework.boot.autoconfigure.mongo.MongoAutoConfiguration;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

/**
 * @author: hly
 * @date: 2026-12-26
 * @description: MongoDB 数据源条件配置类（仅当 kv.storage.type=mongodb 时生效）
 **/
@Configuration
@ConditionalOnProperty(prefix = "kv.storage", name = "type", havingValue = "mongodb")
@Import({MongoAutoConfiguration.class, MongoDataAutoConfiguration.class})
@EnableMongoRepositories(basePackages = "com.hly.xiaohushu.kv.biz.domain.repository.mongo")
public class MongoConfig {
}
