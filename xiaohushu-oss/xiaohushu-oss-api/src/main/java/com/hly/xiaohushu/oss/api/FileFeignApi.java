package com.hly.xiaohushu.oss.api;

import com.hly.framework.common.response.Response;
import com.hly.xiaohushu.oss.config.FeignFormConfig;
import com.hly.xiaohushu.oss.constant.ApiConstants;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;

/**
 * @author: hly
 * @date: 2026-12-26
 * @description: 对象存储服务文件上传 OpenFeign 客户端接口。
 **/
@FeignClient(name = ApiConstants.SERVICE_NAME, configuration = FeignFormConfig.class)
public interface FileFeignApi {

    /**
     * 对象存储文件控制器统一路径前缀。
     */
    String PREFIX = "/file";

    /**
     * 通过 multipart/form-data 远程调用对象存储服务上传文件。
     *
     * @param file 待上传的文件
     * @return 包含文件访问 URL 的统一响应结果
     */
    @PostMapping(value = PREFIX + "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    Response<String> uploadFile(@RequestPart(value = "file") MultipartFile file);
}
