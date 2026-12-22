package com.hly.xiaohushu.auth.domain.dataobject;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * @author: hly
 * @date: 2026-12-22
 * @description: 用户表 t_user 对应的数据对象
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserDO {
    /** 用户主键，插入后由 MyBatis 回填 */
    private Long id;

    /** 用户名，对应 t_user.username */
    private String username;

    /** 创建时间，对应 create_time */
    private LocalDateTime createTime;

    /** 最后更新时间，对应 update_time */
    private LocalDateTime updateTime;
}
