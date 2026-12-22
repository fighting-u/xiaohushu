package com.hly.xiaohushu.auth;

import com.hly.xiaohushu.auth.domain.dataobject.UserDO;
import com.hly.xiaohushu.auth.domain.mapper.UserDOMapper;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author: hly
 * @date: 2026-12-22
 * @description: 使用开发环境的 MySQL 数据库验证用户 Mapper 的增删改查
 **/
@SpringBootTest
// 加载 application-dev.yml，从 .env 读取 MySQL 连接信息
@ActiveProfiles("dev")
// 每个测试结束后回滚当前事务，避免测试数据相互影响
// @Transactional
class XiaohushuAuthApplicationTests {

    @Resource
    private UserDOMapper userDOMapper;

    /**
     * 为当前测试插入一条用户记录。
     *
     * @return 已回填主键的用户
     */
    private UserDO insertUser() {
        // 对齐表中 DATETIME 的秒级精度，便于比较写入前后的时间
        LocalDateTime now = LocalDateTime.now().withNano(0);
        UserDO user = UserDO.builder()
                .username("测试用户")
                .createTime(now)
                .updateTime(now)
                .build();
        assertThat(userDOMapper.insert(user)).isEqualTo(1);
        return user;
    }

    /** 验证插入后回填自增主键。 */
    @Test
    void testInsert() {
        assertThat(insertUser().getId()).isPositive();
    }

    /** 验证按主键查询时所有字段均正确映射。 */
    @Test
    void testSelect() {
        UserDO user = insertUser();
        // 重新查询数据库，核对持久化后的全部字段
        assertThat(userDOMapper.selectByPrimaryKey(user.getId())).isEqualTo(user);
    }

    /** 验证更新用户名和更新时间时保留原创建时间。 */
    @Test
    void testUpdate() {
        UserDO user = insertUser();
        user.setUsername("新用户名");
        // 显式增加一秒，确保能检测出更新时间未写入的情况
        user.setUpdateTime(user.getCreateTime().plusSeconds(1));
        assertThat(userDOMapper.updateByPrimaryKey(user)).isEqualTo(1);
        assertThat(userDOMapper.selectByPrimaryKey(user.getId())).isEqualTo(user);
    }

    /** 验证删除后无法再按主键查询用户。 */
    @Test
    void testDelete() {
        // 仅删除本次测试插入的记录，不依赖固定主键
        Long id = insertUser().getId();
        assertThat(userDOMapper.deleteByPrimaryKey(id)).isEqualTo(1);
        assertThat(userDOMapper.selectByPrimaryKey(id)).isNull();
    }
}
