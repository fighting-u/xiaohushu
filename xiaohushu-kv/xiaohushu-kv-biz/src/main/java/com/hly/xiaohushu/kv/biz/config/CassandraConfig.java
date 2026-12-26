package com.hly.xiaohushu.kv.biz.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.cassandra.config.AbstractCassandraConfiguration;
import org.springframework.data.cassandra.repository.config.EnableCassandraRepositories;

/**
 * @author: hly
 * @date: 2026-12-26
 * @description: Cassandra 数据源条件配置类（仅当 kv.storage.type=cassandra 或未配置时生效）
 **/
@Configuration
@ConditionalOnProperty(prefix = "kv.storage", name = "type", havingValue = "cassandra", matchIfMissing = true)
@EnableCassandraRepositories(basePackages = "com.hly.xiaohushu.kv.biz.domain.repository.cassandra")
public class CassandraConfig extends AbstractCassandraConfiguration {

    /**
     * Cassandra 键空间名称。
     */
    @Value("${spring.cassandra.keyspace-name}")
    private String keySpace;

    /**
     * Cassandra 节点连接地址。
     */
    @Value("${spring.cassandra.contact-points}")
    private String contactPoints;

    /**
     * Cassandra CQL 协议端口号。
     */
    @Value("${spring.cassandra.port}")
    private int port;

    /**
     * Cassandra 本地数据中心名称。
     */
    @Value("${spring.cassandra.local-datacenter:datacenter1}")
    private String localDataCenter;

    /**
     * 获取 Cassandra 键空间名称。
     *
     * @return 键空间名称
     */
    @Override
    protected String getKeyspaceName() {
        return keySpace;
    }

    /**
     * 获取 Cassandra 节点连接地址。
     *
     * @return 节点连接地址
     */
    @Override
    protected String getContactPoints() {
        return contactPoints;
    }

    /**
     * 获取 Cassandra 端口号。
     *
     * @return 端口号
     */
    @Override
    protected int getPort() {
        return port;
    }

    /**
     * 获取 Cassandra 本地数据中心名称。
     *
     * @return 本地数据中心名称
     */
    @Override
    protected String getLocalDataCenter() {
        return localDataCenter;
    }
}
