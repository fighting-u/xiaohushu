package com.hly.xiaohushu.oss.biz;

import com.aliyun.oss.OSS;
import com.hly.xiaohushu.oss.biz.config.AliyunOSSProperties;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.io.InputStream;
import java.util.regex.Pattern;

import static org.hamcrest.Matchers.matchesPattern;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * @author: hly
 * @date: 2026-12-25
 * @description: 阿里云 OSS 文件上传策略集成测试
 **/
@SpringBootTest(properties = {
        "storage.type=aliyun",
        "spring.cloud.nacos.discovery.enabled=false",
        "spring.cloud.nacos.config.enabled=false"
})
@AutoConfigureMockMvc
class AliyunOSSFileUploadTests {

    /**
     * Spring MVC 模拟测试客户端。
     */
    @Autowired
    private MockMvc mockMvc;

    /**
     * 阿里云 OSS 配置属性，用于动态校验返回的外链格式。
     */
    @Autowired
    private AliyunOSSProperties aliyunOSSProperties;

    /**
     * 模拟阿里云 OSS 客户端，避免单元测试依赖外部云服务。
     */
    @MockitoBean
    private OSS ossClient;

    /**
     * 验证切换 storage.type=aliyun 时，调用上传接口会执行阿里云 OSS 上传并返回正确的 HTTPS 外链。
     *
     * @throws Exception MockMvc 执行异常
     */
    @Test
    void shouldUploadFileWithAliyunOssStrategyAndReturnUrl() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "cover.jpg",
                "image/jpeg",
                "mock-aliyun-image".getBytes()
        );

        String expectedUrlPattern = "^https://xiaohushu\\."
                + Pattern.quote(aliyunOSSProperties.getEndpoint())
                + "/[0-9a-f]{32}\\.jpg$";

        mockMvc.perform(multipart("/file/upload").file(file))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data", matchesPattern(expectedUrlPattern)));

        // 验证确实调用了阿里云 OSS 客户端的 putObject 方法
        verify(ossClient).putObject(eq("xiaohushu"), any(String.class), any(InputStream.class));
    }
}
