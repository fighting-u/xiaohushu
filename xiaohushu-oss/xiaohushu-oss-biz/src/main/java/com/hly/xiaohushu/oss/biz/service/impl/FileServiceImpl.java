package com.hly.xiaohushu.oss.biz.service.impl;

import com.hly.framework.common.response.Response;
import com.hly.xiaohushu.oss.biz.service.FileService;
import com.hly.xiaohushu.oss.biz.strategy.FileStrategy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

/**
 * @author: hly
 * @date: 2026-12-25
 * @description: 文件上传业务实现类
 **/
@Service
@Slf4j
@RequiredArgsConstructor
public class FileServiceImpl implements FileService {

    /**
     * 小狐书默认对象存储桶名称。
     */
    private static final String BUCKET_NAME = "xiaohushu";

    /**
     * 文件存储策略，由策略工厂根据配置按需注入。
     */
    private final FileStrategy fileStrategy;

    /**
     * 调用当前启用的文件策略执行文件上传，并返回文件访问链接。
     *
     * @param file 待上传的文件对象
     * @return 包含文件访问链接的统一成功响应
     */
    @Override
    public Response<?> uploadFile(MultipartFile file) {
        // 面向 FileStrategy 接口调用，屏蔽底层对象存储实现差异
        String url = fileStrategy.uploadFile(file, BUCKET_NAME);
        return Response.success(url);
    }
}
