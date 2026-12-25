package com.hly.xiaohushu.oss.biz.strategy.impl;

import com.aliyun.oss.OSS;
import com.hly.xiaohushu.oss.biz.config.AliyunOSSProperties;
import com.hly.xiaohushu.oss.biz.strategy.FileStrategy;
import jakarta.annotation.Resource;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

/**
 * @author: hly
 * @date: 2026-12-25
 * @description: 阿里云 OSS 文件存储策略实现类
 **/
@Slf4j
public class AliyunOSSFileStrategy implements FileStrategy {

    /**
     * 阿里云 OSS 连接配置属性，用于拼接上传成功后的文件访问地址。
     */
    @Resource
    private AliyunOSSProperties aliyunOSSProperties;

    /**
     * 阿里云 OSS 客户端实例，懒加载注入以适配未配置凭证时的非阿里云模式。
     */
    @Lazy
    @Resource
    private OSS ossClient;

    /**
     * 上传文件至阿里云 OSS 存储服务并返回外链访问地址。
     *
     * @param file       待上传的文件对象
     * @param bucketName 目标存储桶名称
     * @return 上传后的文件访问地址
     */
    @Override
    @SneakyThrows
    public String uploadFile(MultipartFile file, String bucketName) {
        log.info("## 上传文件至阿里云 OSS ...");

        // 判断文件是否为空，避免上传空文件占用存储空间
        if (file == null || file.getSize() == 0) {
            log.error("==> 上传文件异常：文件大小为空 ...");
            throw new RuntimeException("文件大小不能为空");
        }

        // 获取文件原始名称
        String originalFileName = file.getOriginalFilename();

        // 生成唯一存储对象名称（去掉 UUID 中的短横线），防止同名文件覆盖
        String key = UUID.randomUUID().toString().replace("-", "");
        // 提取文件后缀（如 .jpg），无后缀时保持空串避免下标越界
        String suffix = (originalFileName != null && originalFileName.contains("."))
                ? originalFileName.substring(originalFileName.lastIndexOf("."))
                : "";
        // 拼接最终存储的对象名称
        String objectName = String.format("%s%s", key, suffix);

        log.info("==> 开始上传文件至阿里云 OSS, ObjectName: {}", objectName);

        // 通过流式方式上传文件至阿里云 OSS，避免大文件一次性读入内存
        try (var inputStream = file.getInputStream()) {
            ossClient.putObject(bucketName, objectName, inputStream);
        }

        // 拼接并返回文件的访问链接（格式：https://<bucket>.<endpoint>/<objectName>）
        String url = String.format("https://%s.%s/%s", bucketName, aliyunOSSProperties.getEndpoint(), objectName);
        log.info("==> 上传文件至阿里云 OSS 成功，访问路径: {}", url);
        return url;
    }
}
