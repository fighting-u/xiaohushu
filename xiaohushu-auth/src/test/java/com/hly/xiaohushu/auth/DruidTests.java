package com.hly.xiaohushu.auth;

import com.alibaba.druid.filter.config.ConfigTools;
import com.alibaba.druid.pool.DruidDataSource;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import javax.sql.DataSource;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author: hly
 * @date: 2026-12-22
 * @description: 验证开发环境的 Druid 连接池和密码加解密
 **/
@SpringBootTest
@ActiveProfiles("dev")
class DruidTests {

    @Resource
    private DataSource dataSource;

    /**
     * 验证 Spring 使用 Druid，并通过连接池执行只读查询。
     */
    @Test
    void testConnectionPool() {
        assertThat(dataSource).isInstanceOf(DruidDataSource.class);
        DruidDataSource pool = (DruidDataSource) dataSource;
        assertThat(pool.getInitialSize()).isEqualTo(5);
        assertThat(pool.getMinIdle()).isEqualTo(5);
        assertThat(pool.getMaxActive()).isEqualTo(20);
        assertThat(pool.getFilterClassNames()).contains(
                "com.alibaba.druid.filter.stat.StatFilter", "com.alibaba.druid.wall.WallFilter");
        assertThat(new JdbcTemplate(pool).queryForObject("SELECT 1", Integer.class)).isEqualTo(1);
    }

    /**
     * 使用示例密码验证 Druid 的密文格式，避免将真实密码或密钥写入日志。
     *
     * @throws Exception 密钥生成或密码加解密失败时抛出
     */
    @Test
    void testEncodePassword() throws Exception {
        String password = "example-password";
        // 第一个元素为加密用的私钥，第二个元素为配置解密用的公钥
        String[] keys = ConfigTools.genKeyPair(2048);
        String encrypted = ConfigTools.encrypt(keys[0], password);
        assertThat(ConfigTools.decrypt(keys[1], encrypted)).isEqualTo(password);
    }
}
