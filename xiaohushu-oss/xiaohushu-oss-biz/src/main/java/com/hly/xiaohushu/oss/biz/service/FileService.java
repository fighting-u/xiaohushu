package com.hly.xiaohushu.oss.biz.service;

import com.hly.framework.common.response.Response;
import org.springframework.web.multipart.MultipartFile;

/**
 * @author: hly
 * @date: 2026-12-25
 * @description: 文件上传业务接口
 **/
public interface FileService {

    /**
     * 上传文件。
     *
     * @param file 待上传的文件对象
     * @return 统一响应结果
     */
    Response<?> uploadFile(MultipartFile file);
}
