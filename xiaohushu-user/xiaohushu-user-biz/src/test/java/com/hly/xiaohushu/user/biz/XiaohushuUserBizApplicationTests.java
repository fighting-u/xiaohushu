package com.hly.xiaohushu.user.biz;

import com.alibaba.druid.pool.DruidDataSource;
import com.hly.framework.biz.context.holder.LoginUserContextHolder;
import com.hly.framework.biz.context.interceptor.FeignRequestInterceptor;
import com.hly.framework.common.constant.GlobalConstants;
import com.hly.framework.web.config.WebExceptionProperties;
import com.hly.framework.web.config.XiaohushuWebAutoConfiguration;
import com.hly.framework.web.exception.GlobalExceptionHandler;
import com.hly.xiaohushu.oss.api.FileFeignApi;
import com.hly.xiaohushu.user.biz.domain.mapper.UserDOMapper;
import com.hly.xiaohushu.user.biz.rpc.OssRpcService;
import feign.RequestTemplate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;

import javax.sql.DataSource;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author: hly
 * @date: 2026-12-26
 * @description: 用户服务启动验证测试
 **/
@SpringBootTest(properties = {
        "spring.cloud.nacos.discovery.enabled=false"
})
class XiaohushuUserBizApplicationTests {

    /**
     * Spring 环境对象，用于校验公共日志配置与服务名是否加载。
     */
    @Autowired
    private Environment environment;

    /**
     * 公共全局异常处理器，用于验证统一 Web Starter 自动装配生效。
     */
    @Autowired
    private GlobalExceptionHandler globalExceptionHandler;

    /**
     * Web 异常处理配置属性。
     */
    @Autowired
    private WebExceptionProperties webExceptionProperties;

    /**
     * 数据源实例，用于验证 Druid 连接池配置生效。
     */
    @Autowired
    private DataSource dataSource;

    /**
     * 用户表 Mapper，用于验证 MyBatis 扫描与 XML 映射加载成功。
     */
    @Autowired
    private UserDOMapper userDOMapper;

    /**
     * 对象存储服务 OpenFeign 客户端，用于验证 @EnableFeignClients 扫描生效。
     */
    @Autowired
    private FileFeignApi fileFeignApi;

    /**
     * 对象存储 RPC 封装服务。
     */
    @Autowired
    private OssRpcService ossRpcService;

    /**
     * Feign 请求拦截器，用于验证 userId 服务间透传拦截器已自动装配。
     */
    @Autowired
    private FeignRequestInterceptor feignRequestInterceptor;

    /**
     * 验证 Spring 应用上下文能够正常加载，且统一日志、全局异常处理、Druid 连接池、MyBatis 与 OpenFeign 均正确生效。
     */
    @Test
    void contextLoads() {
        assertThat(environment.getProperty("logging.config"))
                .isEqualTo("classpath:xiaohushu-logback-spring.xml");
        assertThat(globalExceptionHandler).isNotNull();
        assertThat(XiaohushuWebAutoConfiguration.resolveServiceCode(webExceptionProperties, environment))
                .isEqualTo("USER");
        assertThat(dataSource).isInstanceOf(DruidDataSource.class);
        DruidDataSource pool = (DruidDataSource) dataSource;
        assertThat(pool.getInitialSize()).isEqualTo(5);
        assertThat(pool.getMaxActive()).isEqualTo(20);
        assertThat(userDOMapper).isNotNull();
        assertThat(fileFeignApi).isNotNull();
        assertThat(ossRpcService).isNotNull();
        assertThat(feignRequestInterceptor).isNotNull();

        // 验证 Feign 拦截器能够将当前线程上下文中的 userId 透传到请求头
        try {
            LoginUserContextHolder.setUserId(2026L);
            RequestTemplate template = new RequestTemplate();
            feignRequestInterceptor.apply(template);
            assertThat(template.headers().get(GlobalConstants.USER_ID)).containsExactly("2026");
        } finally {
            LoginUserContextHolder.remove();
        }
    }
}
