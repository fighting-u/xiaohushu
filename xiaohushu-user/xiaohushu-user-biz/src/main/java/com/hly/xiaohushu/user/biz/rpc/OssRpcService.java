package com.hly.xiaohushu.user.biz.rpc;

import com.hly.framework.common.response.Response;
import com.hly.xiaohushu.oss.api.FileFeignApi;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

/**
 * @author: hly
 * @date: 2026-12-26
 * @description: 对象存储服务 RPC 调用封装层。
 **/
@Component
@RequiredArgsConstructor
public class OssRpcService {

    /**
     * 对象存储服务文件上传 OpenFeign 客户端。
     */
    private final FileFeignApi fileFeignApi;

    /**
     * 调用对象存储服务上传文件并返回访问链接。
     *
     * @param file 待上传的文件对象
     * @return 上传成功返回文件访问 URL，失败或响应异常时返回 null
     */
    public String uploadFile(MultipartFile file) {
        Response<String> response = fileFeignApi.uploadFile(file);
        if (response == null || !response.isSuccess()) {
            return null;
        }
        return response.getData();
    }
}
