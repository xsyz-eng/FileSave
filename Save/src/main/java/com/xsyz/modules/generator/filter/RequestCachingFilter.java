package com.xsyz.modules.generator.filter;


import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.util.ContentCachingRequestWrapper;

import java.io.IOException;

@Component
@Order(1)
public class RequestCachingFilter implements Filter {

    /**
     * 请求缓存过滤器
     * 防止请求只能读一次，签名算法时，实际使用时使用，共需要两次
     * @param servletRequest
     * @param servletResponse
     * @param filterChain
     * @throws IOException
     * @throws ServletException
     */
    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain) throws IOException, ServletException {
        ContentCachingRequestWrapper contentCachingRequestWrapper = new ContentCachingRequestWrapper((HttpServletRequest) servletRequest);
        System.out.println("请求通过过滤器RequestCachingFilter");
        filterChain.doFilter(contentCachingRequestWrapper, servletResponse);
    }
}
