package com.yue.bksbrwsle.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

/**
 * 通用文件上传工具类
 */
@Component
public class FileUploadUtils {

    // 从配置文件读取上传根路径
    @Value("${upload.base-path}")
    private String basePath;

    // 允许的图片MIME类型
    private static final String[] ALLOWED_IMAGE_TYPES = {"image/jpeg", "image/png", "image/jpg"};

    /**
     * 上传文件
     * @param file 上传文件
     * @param subDir 子目录（区分用户头像/图书封面，如"avatar"、"book"）
     * @return 文件访问路径（对应静态资源映射路径，如"/upload/avatar/xxx.png"）
     */
    public String uploadFile(MultipartFile file, String subDir) {
        // 1. 验证文件非空
        if (file == null || file.isEmpty()) {
            throw new RuntimeException("上传文件不能为空");
        }

        // 2. 验证文件类型（仅允许图片）
        String contentType = file.getContentType();
        boolean isAllowed = false;
        for (String type : ALLOWED_IMAGE_TYPES) {
            if (type.equals(contentType)) {
                isAllowed = true;
                break;
            }
        }
        if (!isAllowed) {
            throw new RuntimeException("不支持的文件类型，请上传JPG/PNG/jpg格式图片");
        }

        // 3. 生成唯一文件名（UUID避免重名）
        String originalFilename = file.getOriginalFilename();
        String suffix = originalFilename.substring(originalFilename.lastIndexOf("."));
        String uniqueFileName = UUID.randomUUID().toString() + suffix;

        try {
            // 4. 创建存储目录
            Path uploadPath = Paths.get(basePath, subDir).toAbsolutePath().normalize();
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            // 5. 保存文件到本地
            Path filePath = uploadPath.resolve(uniqueFileName);
            file.transferTo(filePath.toFile());

            // 6. 返回前端可访问的路径
            return "/upload/" + subDir + "/" + uniqueFileName;
        } catch (IOException e) {
            throw new RuntimeException("文件上传失败：" + e.getMessage() + "，路径：" + basePath);
        }
    }
}