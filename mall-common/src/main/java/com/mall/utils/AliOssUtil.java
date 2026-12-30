package com.mall.utils;

import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import java.io.ByteArrayInputStream;

/**
 * 阿里云 OSS 文件上传工具类
 */
@Data
@AllArgsConstructor
@Slf4j
public class AliOssUtil {

    private String endpoint;
    private String accessKeyId;
    private String accessKeySecret;
    private String bucketName;

    /**
     * 判断是否已配置完整的 OSS 凭证
     */
    public boolean isConfigured() {
        return endpoint != null && !endpoint.isBlank()
                && accessKeyId != null && !accessKeyId.isBlank()
                && accessKeySecret != null && !accessKeySecret.isBlank()
                && bucketName != null && !bucketName.isBlank();
    }

    /**
     * 上传文件字节数组至阿里云 OSS
     *
     * @param bytes      文件二进制内容
     * @param objectName 存储对象路径（如 2026/12/uuid.png）
     * @return 公网可访问的 HTTPS URL
     */
    public String upload(byte[] bytes, String objectName) {
        OSS ossClient = new OSSClientBuilder().build(endpoint, accessKeyId, accessKeySecret);
        try {
            ossClient.putObject(bucketName, objectName, new ByteArrayInputStream(bytes));
        } finally {
            ossClient.shutdown();
        }
        String cleanEndpoint = endpoint.replaceFirst("^https?://", "");
        String url = "https://" + bucketName + "." + cleanEndpoint + "/" + objectName;
        log.info("文件已上传至阿里云 OSS：{}", url);
        return url;
    }
}
