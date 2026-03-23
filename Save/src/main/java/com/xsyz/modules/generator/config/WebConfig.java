package com.xsyz.modules.generator.config;

import com.xsyz.modules.generator.interceptor.AttributeInterceptor;
import com.xsyz.modules.generator.interceptor.AuthInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Autowired
    private AuthInterceptor authInterceptor;

    @Autowired
    private AttributeInterceptor attributeInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {

        registry.addInterceptor(authInterceptor)
                .addPathPatterns("/upload/**")
                .addPathPatterns("/buckets/**")
                .addPathPatterns("/objects/**")
                .addPathPatterns("/acl/**")
                .addPathPatterns("/user/**")
                .addPathPatterns("/corsconfigs/**")
                .excludePathPatterns("/auth/**");

        registry.addInterceptor(attributeInterceptor)
                .addPathPatterns("/**");


        WebMvcConfigurer.super.addInterceptors(registry);
    }
}
