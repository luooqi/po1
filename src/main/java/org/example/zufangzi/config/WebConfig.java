package org.example.zufangzi.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Value("${upload.path:D:/wenjianshangchuan}")
    private String uploadPath;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 映射uploads目录为静态资源
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:" + System.getProperty("user.dir") + "/uploads/");
        
        // 也可以映射配置文件中指定的上传路径
        registry.addResourceHandler("/files/**")
                .addResourceLocations("file:" + uploadPath + "/");
                
        // 添加房源图片的静态资源映射（带context path）
        registry.addResourceHandler("/housing/uploads/**")
                .addResourceLocations("file:" + System.getProperty("user.dir") + "/uploads/");
                
        registry.addResourceHandler("/housing/files/**")
                .addResourceLocations("file:" + System.getProperty("user.dir") + "/uploads/");
                
        // 添加头像图片的静态资源映射
        registry.addResourceHandler("/avatars/**")
                .addResourceLocations("file:" + System.getProperty("user.dir") + "/avatars/");
                
        registry.addResourceHandler("/housing/avatars/**")
                .addResourceLocations("file:" + System.getProperty("user.dir") + "/avatars/");
    }
}