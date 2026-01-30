package com.pms.config;

import com.pms.interceptor.AdminInterceptor;
import com.pms.interceptor.UserInterceptor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import javax.annotation.Resource;

@Configuration
public class WebMVCConfig implements WebMvcConfigurer {
    @Resource
    private UserInterceptor userInterceptor;
    @Resource
    private AdminInterceptor adminInterceptor;
    @Value("${upload.access-path}")
    private String accessPath;
    @Value("${upload.static-path}")
    private String staticPath;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(userInterceptor).addPathPatterns("/user/logout");
        registry.addInterceptor(userInterceptor).addPathPatterns("/user/current");
        registry.addInterceptor(userInterceptor).addPathPatterns("/user/update");
        registry.addInterceptor(userInterceptor).addPathPatterns("/user/delete");
        registry.addInterceptor(userInterceptor).addPathPatterns("/user/search");
        registry.addInterceptor(userInterceptor).addPathPatterns("/user/match");
        registry.addInterceptor(userInterceptor).addPathPatterns("/user/friends");
        registry.addInterceptor(userInterceptor).addPathPatterns("/user/friends/invite");
        registry.addInterceptor(userInterceptor).addPathPatterns("/user/update/tags");
        registry.addInterceptor(userInterceptor).addPathPatterns("/user/avatar/upload");
        registry.addInterceptor(userInterceptor).addPathPatterns("/user/add/tag");
        registry.addInterceptor(userInterceptor).addPathPatterns("/team/**");
        registry.addInterceptor(userInterceptor).addPathPatterns("/friend/**");
        registry.addInterceptor(userInterceptor).addPathPatterns("/tag/list");

        registry.addInterceptor(adminInterceptor).addPathPatterns("/tag/update");
        registry.addInterceptor(adminInterceptor).addPathPatterns("/tag/add");
        registry.addInterceptor(adminInterceptor).addPathPatterns("/tag/delete");
        registry.addInterceptor(adminInterceptor).addPathPatterns("/type/**");
        registry.addInterceptor(adminInterceptor).addPathPatterns("/DataAnalysis/**");

    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler(accessPath)
                .addResourceLocations(staticPath)
                .setCachePeriod(0);
    }
}
