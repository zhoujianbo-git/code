package com.itzhou.express_delivery.util;

import com.itzhou.express_delivery.common.ErrorCode;
import com.itzhou.express_delivery.exception.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;

/**
 * 文件工具类
 */
@Slf4j
public class FileUtil {
    
    /**
     * 允许上传的图片格式
     */
    private static final List<String> ALLOWED_IMAGE_EXTENSIONS = Arrays.asList(
            ".jpg", ".jpeg", ".png", ".gif", ".bmp", ".webp"
    );
    
    /**
     * 允许上传的文档格式
     */
    private static final List<String> ALLOWED_DOCUMENT_EXTENSIONS = Arrays.asList(
            ".pdf", ".doc", ".docx", ".xls", ".xlsx", ".ppt", ".pptx", ".txt"
    );
    
    /**
     * 最大文件大小（10MB）
     */
    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024;
    
    /**
     * 上传根目录
     */
    private static final String UPLOAD_ROOT_PATH = "uploads";
    
    /**
     * 获取文件扩展名
     */
    public static String getFileExtension(String filename) {
        if (StringUtil.isBlank(filename)) {
            return "";
        }
        int lastDotIndex = filename.lastIndexOf('.');
        return lastDotIndex == -1 ? "" : filename.substring(lastDotIndex).toLowerCase();
    }
    
    /**
     * 获取文件名（不包含扩展名）
     */
    public static String getFileNameWithoutExtension(String filename) {
        if (StringUtil.isBlank(filename)) {
            return "";
        }
        int lastDotIndex = filename.lastIndexOf('.');
        return lastDotIndex == -1 ? filename : filename.substring(0, lastDotIndex);
    }
    
    /**
     * 生成唯一文件名
     */
    public static String generateUniqueFileName(String originalFilename) {
        String extension = getFileExtension(originalFilename);
        return StringUtil.uuid() + extension;
    }
    
    /**
     * 生成文件保存路径
     */
    public static String generateFilePath(String category) {
        LocalDate now = LocalDate.now();
        String datePath = now.format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        return UPLOAD_ROOT_PATH + File.separator + category + File.separator + datePath;
    }
    
    /**
     * 验证文件类型
     */
    public static boolean isValidImageFile(String filename) {
        String extension = getFileExtension(filename);
        return ALLOWED_IMAGE_EXTENSIONS.contains(extension);
    }
    
    /**
     * 验证文档文件类型
     */
    public static boolean isValidDocumentFile(String filename) {
        String extension = getFileExtension(filename);
        return ALLOWED_DOCUMENT_EXTENSIONS.contains(extension);
    }
    
    /**
     * 验证文件大小
     */
    public static boolean isValidFileSize(long fileSize) {
        return fileSize > 0 && fileSize <= MAX_FILE_SIZE;
    }
    
    /**
     * 验证上传文件
     */
    public static void validateUploadFile(MultipartFile file, boolean isImage) {
        if (file == null || file.isEmpty()) {
            throw BusinessException.of(ErrorCode.FILE_UPLOAD_FAILED, "文件不能为空");
        }
        
        String originalFilename = file.getOriginalFilename();
        if (StringUtil.isBlank(originalFilename)) {
            throw BusinessException.of(ErrorCode.FILE_UPLOAD_FAILED, "文件名不能为空");
        }
        
        // 验证文件大小
        if (!isValidFileSize(file.getSize())) {
            throw BusinessException.of(ErrorCode.FILE_UPLOAD_FAILED, "文件大小不能超过10MB");
        }
        
        // 验证文件类型
        if (isImage && !isValidImageFile(originalFilename)) {
            throw BusinessException.of(ErrorCode.FILE_UPLOAD_FAILED, "只支持jpg、jpeg、png、gif、bmp、webp格式的图片");
        }
        
        if (!isImage && !isValidDocumentFile(originalFilename)) {
            throw BusinessException.of(ErrorCode.FILE_UPLOAD_FAILED, "只支持pdf、doc、docx、xls、xlsx、ppt、pptx、txt格式的文档");
        }
    }
    
    /**
     * 保存上传文件
     */
    public static String saveUploadFile(MultipartFile file, String category, boolean isImage) {
        validateUploadFile(file, isImage);
        
        try {
            // 生成文件保存路径
            String filePath = generateFilePath(category);
            Path uploadPath = Paths.get(filePath);
            
            // 创建目录
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }
            
            // 生成唯一文件名
            String uniqueFileName = generateUniqueFileName(file.getOriginalFilename());
            Path targetPath = uploadPath.resolve(uniqueFileName);
            
            // 保存文件
            file.transferTo(targetPath.toFile());
            
            // 返回相对路径
            return filePath + File.separator + uniqueFileName;
            
        } catch (IOException e) {
            log.error("文件保存失败", e);
            throw BusinessException.of(ErrorCode.FILE_UPLOAD_FAILED, "文件保存失败");
        }
    }
    
    /**
     * 删除文件
     */
    public static boolean deleteFile(String filePath) {
        if (StringUtil.isBlank(filePath)) {
            return false;
        }
        
        try {
            Path path = Paths.get(filePath);
            return Files.deleteIfExists(path);
        } catch (IOException e) {
            log.error("文件删除失败: {}", filePath, e);
            return false;
        }
    }
    
    /**
     * 检查文件是否存在
     */
    public static boolean fileExists(String filePath) {
        if (StringUtil.isBlank(filePath)) {
            return false;
        }
        return Files.exists(Paths.get(filePath));
    }
    
    /**
     * 获取文件大小（字节）
     */
    public static long getFileSize(String filePath) {
        if (StringUtil.isBlank(filePath)) {
            return 0;
        }
        
        try {
            return Files.size(Paths.get(filePath));
        } catch (IOException e) {
            log.error("获取文件大小失败: {}", filePath, e);
            return 0;
        }
    }
    
    /**
     * 格式化文件大小
     */
    public static String formatFileSize(long size) {
        if (size < 1024) {
            return size + " B";
        } else if (size < 1024 * 1024) {
            return String.format("%.1f KB", size / 1024.0);
        } else if (size < 1024 * 1024 * 1024) {
            return String.format("%.1f MB", size / (1024.0 * 1024.0));
        } else {
            return String.format("%.1f GB", size / (1024.0 * 1024.0 * 1024.0));
        }
    }
}