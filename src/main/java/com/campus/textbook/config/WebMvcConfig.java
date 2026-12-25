package com.campus.textbook.config;

import com.campus.textbook.interceptor.AdminInterceptor;
import com.campus.textbook.interceptor.AuthInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Paths;

/**
 * Spring MVC 配置：拦截器注册 + 上传目录静态资源映射。
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    /** 需要登录才能访问的路径 */
    private static final String[] AUTH_PATHS = {
            "/user/**",
            "/orders/**",
            "/reviews/**",
            "/favorites/**",
            "/messages/**",
            "/reports/**",
            "/upload/**",
            "/books/publish",
            "/books/*/edit",
            "/books/*/shelf",
            "/books/*/delete",
            "/books/*/favorite",
            "/admin/**"
    };

    private final FileStorageProperties fileStorageProperties;

    public WebMvcConfig(FileStorageProperties fileStorageProperties) {
        this.fileStorageProperties = fileStorageProperties;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new AuthInterceptor())
                .addPathPatterns(AUTH_PATHS)
                .order(1);

        registry.addInterceptor(new AdminInterceptor())
                .addPathPatterns("/admin/**")
                .order(2);
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String location = Paths.get(fileStorageProperties.getDir())
                .toAbsolutePath()
                .normalize()
                .toUri()
                .toString();
        registry.addResourceHandler(fileStorageProperties.getUrlPrefix() + "/**")
                .addResourceLocations(location)
                .setCachePeriod(3600);
    }
}
