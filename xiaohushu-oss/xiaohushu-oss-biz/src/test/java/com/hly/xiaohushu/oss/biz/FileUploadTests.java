package com.hly.xiaohushu.oss.biz;

import com.aliyun.oss.OSS;
import com.hly.xiaohushu.oss.biz.config.AliyunOSSProperties;
import com.hly.xiaohushu.oss.biz.config.MinioProperties;
import com.hly.xiaohushu.oss.biz.enums.ResponseCodeEnum;
import com.hly.xiaohushu.oss.biz.factory.FileStrategyFactory;
import com.hly.xiaohushu.oss.biz.strategy.FileStrategy;
import com.hly.xiaohushu.oss.biz.strategy.impl.AliyunOSSFileStrategy;
import com.hly.xiaohushu.oss.biz.strategy.impl.MinioFileStrategy;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.matchesPattern;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * @author: hly
 * @date: 2026-12-25
 * @description: 文件策略工厂、MinIO 上传接口与全局异常捕获测试
 **/
@SpringBootTest(properties = {
        "spring.cloud.nacos.discovery.enabled=false",
        "spring.cloud.nacos.config.enabled=false"
})
@AutoConfigureMockMvc
class FileUploadTests {

    /**
     * Spring MVC 模拟测试客户端。
     */
    @Autowired
    private MockMvc mockMvc;

    /**
     * 当前容器中生效的文件策略 Bean（带 @RefreshScope 代理）。
     */
    @Autowired
    private FileStrategy fileStrategy;

    /**
     * MinIO 连接配置属性，用于动态校验返回的外链前缀。
     */
    @Autowired
    private MinioProperties minioProperties;

    /**
     * 模拟 MinIO 客户端，避免单元测试依赖外部 MinIO 服务。
     */
    @MockitoBean
    private MinioClient minioClient;

    /**
     * 验证默认配置 storage.type=minio 时，调用上传接口会执行 MinIO 上传并返回正确的访问链接。
     *
     * @throws Exception MockMvc 或 MinIO 客户端执行异常
     */
    @Test
    void shouldUploadFileWithMinioStrategyAndReturnUrl() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "avatar.png",
                "image/png",
                "mock-image-content".getBytes()
        );

        String expectedUrlPattern = "^" + Pattern.quote(minioProperties.getEndpoint())
                + "/xiaohushu/[0-9a-f]{32}\\.png$";

        mockMvc.perform(multipart("/file/upload").file(file))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data", matchesPattern(expectedUrlPattern)));

        // 验证确实调用了 MinIO 客户端上传方法
        verify(minioClient).putObject(any(PutObjectArgs.class));
    }

    /**
     * 验证上传空文件时抛出异常并被全局异常捕获器转换为 OSS-10000 统一失败响应。
     *
     * @throws Exception MockMvc 执行异常
     */
    @Test
    void shouldHandleEmptyFileWithGlobalExceptionHandler() throws Exception {
        MockMultipartFile emptyFile = new MockMultipartFile(
                "file",
                "empty.png",
                "image/png",
                new byte[0]
        );

        mockMvc.perform(multipart("/file/upload").file(emptyFile))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.errorCode").value(ResponseCodeEnum.SYSTEM_ERROR.getErrorCode()));
    }

    /**
     * 验证工厂方法能够根据不同 storage.type 返回对应策略，并在非法类型时抛出异常。
     */
    @Test
    @SuppressWarnings("unchecked")
    void shouldCreateStrategyByTypeAndRejectInvalidType() {
        ObjectProvider<MinioClient> minioProvider = Mockito.mock(ObjectProvider.class);
        ObjectProvider<OSS> ossProvider = Mockito.mock(ObjectProvider.class);
        FileStrategyFactory factory = new FileStrategyFactory(
                new MinioProperties(),
                minioProvider,
                new AliyunOSSProperties(),
                ossProvider
        );

        // 验证 minio 策略创建
        ReflectionTestUtils.setField(factory, "strategyType", "minio");
        assertThat(factory.getFileStrategy()).isInstanceOf(MinioFileStrategy.class);

        // 验证 aliyun 策略创建
        ReflectionTestUtils.setField(factory, "strategyType", "aliyun");
        assertThat(factory.getFileStrategy()).isInstanceOf(AliyunOSSFileStrategy.class);

        // 验证不支持的存储类型抛出异常
        ReflectionTestUtils.setField(factory, "strategyType", "qiniu");
        assertThatThrownBy(factory::getFileStrategy)
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("不可用的存储类型");
    }
}
