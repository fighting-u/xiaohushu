package com.hly.xiaohushu.oss.biz.strategy.impl;

import com.hly.xiaohushu.oss.biz.strategy.FileStrategy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.multipart.MultipartFile;

/**
 * @author: hly
 * @date: 2026-12-25
 * @description: 阿里云 OSS 文件存储策略实现类
 **/
@Slf4j
public class AliyunOSSFileStrategy implements FileStrategy {

    /**
     * 上传文件至阿里云 OSS 存储服务。
     *
     * @param file       待上传的文件对象
     * @param bucketName 目标存储桶名称
     * @return 上传后的文件访问地址
     */
    @Override
    public String uploadFile(MultipartFile file, String bucketName) {
        // 当前阶段仅搭建策略骨架，具体阿里云 OSS 上传逻辑后续接入
        log.info("## 上传文件至阿里云 OSS ...");
        return null;
    }
}
