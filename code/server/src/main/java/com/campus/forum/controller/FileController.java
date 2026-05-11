package com.campus.forum.controller;

import com.campus.forum.common.Result;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

/**
 * 文件上传控制器
 */
@RestController
@RequestMapping("/file")
public class FileController {

    @Value("${file.upload.path}")
    private String uploadPath;

    @Value("${file.upload.url}")
    private String uploadUrl;

    /**
     * 获取绝对上传路径
     * 如果是相对路径，则解析为相对于server目录的绝对路径
     */
    private String getAbsoluteUploadPath() {
        String path = uploadPath;
        if (path == null || path.isEmpty()) {
            throw new RuntimeException("文件上传路径未配置");
        }
        
        // 如果是相对路径（以./或../开头，或不是绝对路径），转换为绝对路径
        if (path.startsWith("./") || path.startsWith("../") || (!path.contains(":") && !path.startsWith("/"))) {
            // 获取当前工作目录
            String userDir = System.getProperty("user.dir");
            // 移除路径中的 ./ 或 ../
            String relativePath = path.replace("./", "").replace("../", "");
            
            // 如果当前目录是server目录，uploads就在当前目录下
            // 如果当前目录是项目根目录，uploads在server/uploads下
            if (userDir.endsWith("server") || userDir.endsWith("server" + File.separator)) {
                // 当前在server目录，uploads就在当前目录下
                path = userDir + File.separator + relativePath;
            } else {
                // 当前在项目根目录或其他目录，uploads在server/uploads下
                // 查找server目录
                File currentDir = new File(userDir);
                File serverDir = null;
                // 向上查找server目录
                File dir = currentDir;
                while (dir != null) {
                    if (dir.getName().equals("server")) {
                        serverDir = dir;
                        break;
                    }
                    dir = dir.getParentFile();
                }
                // 如果找到server目录，使用它；否则假设server目录在当前目录下
                if (serverDir != null) {
                    path = serverDir.getAbsolutePath() + File.separator + relativePath;
                } else {
                    path = userDir + File.separator + "server" + File.separator + relativePath;
                }
            }
        }
        
        return normalizePath(path);
    }

    /**
     * 规范化上传路径，确保路径分隔符正确
     */
    private String normalizePath(String path) {
        if (path == null || path.isEmpty()) {
            return path;
        }
        // 统一使用系统分隔符，并确保末尾有分隔符
        path = path.replace("\\", File.separator).replace("/", File.separator);
        if (!path.endsWith(File.separator)) {
            path += File.separator;
        }
        return path;
    }

    /**
     * 确保上传目录存在
     */
    private void ensureDirectoryExists(String dirPath) throws IOException {
        File dir = new File(dirPath);
        if (!dir.exists()) {
            boolean created = dir.mkdirs();
            if (!created && !dir.exists()) {
                throw new IOException("无法创建上传目录: " + dirPath);
            }
        }
        if (!dir.isDirectory()) {
            throw new IOException("上传路径不是目录: " + dirPath);
        }
        if (!dir.canWrite()) {
            throw new IOException("上传目录没有写入权限: " + dirPath);
        }
    }

    /**
     * 上传图片
     */
    @PostMapping("/upload/image")
    public Result<String> uploadImage(@RequestParam("file") MultipartFile file) {
        try {
            if (file.isEmpty()) {
                return Result.error("文件为空");
            }
            // 检查文件类型
            String originalFilename = file.getOriginalFilename();
            String extension = originalFilename != null && originalFilename.contains(".") 
                ? originalFilename.substring(originalFilename.lastIndexOf(".")) 
                : "";
            if (!extension.matches(".(jpg|jpeg|png|gif|webp)")) {
                return Result.error("只支持图片格式：jpg, jpeg, png, gif, webp");
            }
            // 获取绝对路径
            String normalizedPath = getAbsoluteUploadPath();
            // 确保目录存在
            ensureDirectoryExists(normalizedPath);
            // 生成文件名
            String fileName = UUID.randomUUID().toString() + extension;
            // 使用Paths.get规范化路径拼接
            Path filePath = Paths.get(normalizedPath, fileName);
            // 保存文件
            Files.write(filePath, file.getBytes());
            // 返回URL
            String url = uploadUrl + fileName;
            return Result.success("上传成功", url);
        } catch (IOException e) {
            e.printStackTrace();
            return Result.error("上传失败：" + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("上传失败：" + e.getMessage());
        }
    }

    /**
     * 上传文件
     */
    @PostMapping("/upload/file")
    public Result<String> uploadFile(@RequestParam("file") MultipartFile file) {
        try {
            if (file.isEmpty()) {
                return Result.error("文件为空");
            }
            // 获取绝对路径
            String normalizedPath = getAbsoluteUploadPath();
            // 确保目录存在
            ensureDirectoryExists(normalizedPath);
            // 生成文件名
            String originalFilename = file.getOriginalFilename();
            String extension = originalFilename != null && originalFilename.contains(".") 
                ? originalFilename.substring(originalFilename.lastIndexOf(".")) 
                : "";
            String fileName = UUID.randomUUID().toString() + extension;
            // 使用Paths.get规范化路径拼接
            Path filePath = Paths.get(normalizedPath, fileName);
            // 保存文件
            Files.write(filePath, file.getBytes());
            // 返回URL
            String url = uploadUrl + fileName;
            return Result.success("上传成功", url);
        } catch (IOException e) {
            e.printStackTrace();
            return Result.error("上传失败：" + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("上传失败：" + e.getMessage());
        }
    }
}
