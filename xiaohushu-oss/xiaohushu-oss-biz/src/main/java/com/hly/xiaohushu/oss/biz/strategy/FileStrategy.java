package com.hly.xiaohushu.oss.biz.strategy;

import org.springframework.web.multipart.MultipartFile;

/**
 * @author: hly
 * @date: 2026-12-25
 * @description: 文件策略接口，抽象不同对象存储产品的文件处理能力
 **/
public interface FileStrategy {

    /**
     * 上传文件到指定的存储桶。
     *
     * @param file       待上传的文件对象
     * @param bucketName 目标存储桶名称
     * @return 上传后的文件访问地址
     */
    String uploadFile(MultipartFile file, String bucketName);
}
