package com.hly.xiaohushu.oss.biz.controller;

import com.hly.framework.biz.context.holder.LoginUserContextHolder;
import com.hly.framework.common.response.Response;
import com.hly.xiaohushu.oss.biz.service.FileService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * @author: hly
 * @date: 2026-12-25
 * @description: 文件管理控制器
 **/
@RestController
@RequestMapping("/file")
@Slf4j
@RequiredArgsConstructor
public class FileController {

    /**
     * 文件上传业务服务。
     */
    private final FileService fileService;

    /**
     * 接收 multipart/form-data 表单提交的文件并执行上传。
     *
     * @param file 表单中名为 file 的上传文件
     * @return 统一响应结果
     */
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Response<?> uploadFile(@RequestPart(value = "file") MultipartFile file) {
        log.info("当前用户 ID: {}", LoginUserContextHolder.getUserId());
        // 委托给业务层处理文件上传
        return fileService.uploadFile(file);
    }
}
