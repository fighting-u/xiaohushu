package com.hly.xiaohushu.oss.biz.strategy.impl;

import com.hly.xiaohushu.oss.biz.config.MinioProperties;
import com.hly.xiaohushu.oss.biz.strategy.FileStrategy;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

/**
 * @author: hly
 * @date: 2026-12-25
 * @description: MinIO 文件存储策略实现类
 **/
@Slf4j
@RequiredArgsConstructor
public class MinioFileStrategy implements FileStrategy {

    /**
     * MinIO 连接配置属性，用于拼接上传成功后的文件访问地址。
     */
    private final MinioProperties minioProperties;

    /**
     * MinIO 客户端实例，用于执行对象上传操作。
     */
    private final MinioClient minioClient;

    /**
     * 上传文件至 MinIO 存储服务并返回外链访问地址。
     *
     * @param file       待上传的文件对象
     * @param bucketName 目标存储桶名称
     * @return 上传后的文件访问地址
     */
    @Override
    @SneakyThrows
    public String uploadFile(MultipartFile file, String bucketName) {
        log.info("## 上传文件至 MinIO ...");

        // 判断文件是否为空，避免上传空文件占用存储空间
        if (file == null || file.getSize() == 0) {
            log.error("==> 上传文件异常：文件大小为空 ...");
            throw new RuntimeException("文件大小不能为空");
        }

        // 获取文件原始名称与 Content-Type
        String originalFileName = file.getOriginalFilename();
        String contentType = file.getContentType();

        // 生成唯一存储对象名称（去掉 UUID 中的短横线），防止同名文件覆盖
        String key = UUID.randomUUID().toString().replace("-", "");
        // 提取文件后缀（如 .jpg），无后缀时保持空串避免下标越界
        String suffix = (originalFileName != null && originalFileName.contains("."))
                ? originalFileName.substring(originalFileName.lastIndexOf("."))
                : "";
        // 拼接最终存储的对象名称
        String objectName = String.format("%s%s", key, suffix);

        log.info("==> 开始上传文件至 MinIO, ObjectName: {}", objectName);

        // 通过流式方式将文件上传至 MinIO 指定存储桶
        try (var inputStream = file.getInputStream()) {
            minioClient.putObject(PutObjectArgs.builder()
                    .bucket(bucketName)
                    .object(objectName)
                    .stream(inputStream, file.getSize(), -1)
                    .contentType(contentType)
                    .build());
        }

        // 拼接并返回文件的访问链接
        String url = String.format("%s/%s/%s", minioProperties.getEndpoint(), bucketName, objectName);
        log.info("==> 上传文件至 MinIO 成功，访问路径: {}", url);
        return url;
    }
}
