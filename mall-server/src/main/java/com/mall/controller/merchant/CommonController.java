package com.mall.controller.merchant;

import com.mall.constant.MessageConstant;
import com.mall.result.Result;
import com.mall.utils.AliOssUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.UUID;

/**
 * 商家端 - 公共文件上传接口（阿里云 OSS）
 */
@RestController
@RequestMapping("/merchant/common")
@Tag(name = "商家端-通用文件服务")
@RequiredArgsConstructor
@Slf4j
public class CommonController {

    private final AliOssUtil aliOssUtil;

    @PostMapping("/upload")
    @Operation(summary = "上传商品/套装图片至阿里云 OSS")
    public Result<String> upload(@RequestPart("file") MultipartFile file) {
        try {
            String originalFilename = file.getOriginalFilename();
            String extension = (originalFilename != null && originalFilename.contains("."))
                    ? originalFilename.substring(originalFilename.lastIndexOf('.'))
                    : ".png";
            String objectName = "mall/" + UUID.randomUUID() + extension;

            if (!aliOssUtil.isConfigured()) {
                log.warn("未配置阿里云 OSS 凭证，返回本地开发模拟图片地址：{}", objectName);
                return Result.success("https://mock-oss.ai-mall.local/" + objectName);
            }
            String fileUrl = aliOssUtil.upload(file.getBytes(), objectName);
            return Result.success(fileUrl);
        } catch (IOException e) {
            log.error("商品图片上传失败", e);
            return Result.error(MessageConstant.UPLOAD_FAILED);
        }
    }
}
