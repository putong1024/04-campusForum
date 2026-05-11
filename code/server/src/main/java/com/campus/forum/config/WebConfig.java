package com.campus.forum.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.File;

/**
 * Web配置类
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Value("${file.upload.path}")
    private String uploadPath;

    /**
     * 跨域配置
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOriginPatterns("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }

    /**
     * 静态资源映射
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 获取绝对路径
        String absolutePath = getAbsoluteUploadPath();
        // 确保路径以file:开头，并且使用正确的分隔符
        if (!absolutePath.startsWith("file:")) {
            absolutePath = "file:" + absolutePath;
        }
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations(absolutePath);
    }

    /**
     * 获取绝对上传路径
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
        
        // 规范化路径
        path = path.replace("\\", File.separator).replace("/", File.separator);
        if (!path.endsWith(File.separator)) {
            path += File.separator;
        }
        return path;
    }
}
