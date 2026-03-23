package com.xsyz.modules.generator.filter;

import com.xsyz.modules.generator.entity.CorsConfigsEntity;
import com.xsyz.modules.generator.exception.CorsConfigsException;
import com.xsyz.modules.generator.service.CorsConfigsService;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.List;

@Component
@Order(2)
public class CorsConfigFilter implements Filter {

    @Autowired
    private CorsConfigsService corsConfigsService;


    /**
     * 用户若再我们官网进行操作，如新建桶，上传对象，使用的是官网的域名com.xsyz.oss
     * 若用户使用第三方域名进行操作，如使用自己的域名，那么用户访问的域名格式为 user.{bucketName}.oss（我们返回给用户的域名格式为 user.{bucketName}.oss）
     * @param request  The request to process
     * @param response The response associated with the request
     * @param chain    Provides access to the next filter in the chain for this filter to pass the request and response
     *                     to for further processing
     */
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        System.out.println("CorsConfigsService");

        String origin = req.getHeader("Origin");
        //没有origin头，不是跨域请求，直接放行
        if(origin == null || origin.trim().isEmpty()) {
            chain.doFilter(request, response);
            return;
        }


        String serverName = req.getServerName();  //获取服务器名称，我们的服务器名称格式为 user.{bucketName}.oss
        String[] split = serverName.split("\\.");
        String bucketName = split[1];//获得桶的名字

        //如果是官网站点，则直接放行
        //官网站点无需跨域判断，防止浏览器自动加入跨域头
        //官网站点com.xsyz.oss
        if("xsyz".equals(bucketName)) {
            System.out.println("官网站点");
            chain.doFilter(request, response);
            return;
        }

        //非官网站点{bucketName}.com（多用于jar包，他人调用我方api）
        String method = req.getMethod();
        List<CorsConfigsEntity> list = corsConfigsService.getbyBucketName(bucketName);

        if(list == null || list.isEmpty()) {
            //TODO 设置跨域异常
            throw new CorsConfigsException("没有配置跨域信息");
        }

        list.forEach(corsConfig -> {
            List<String> allowedOriginsList = corsConfig.getAllowedOriginsList();
            if(allowedOriginsList.contains(origin) || allowedOriginsList.contains("*")) {
                List<String> allowedMethodsList = corsConfig.getAllowedMethodsList();
                if(allowedMethodsList.contains(method) || allowedOriginsList.contains("*")) {
                    //拥有跨域权限，设置跨域头，准备返回该客户端

                    List<String> allowedHeadersList = corsConfig.getAllowedHeadersList();
                    List<String> exposeHeadersList = corsConfig.getExposeHeadersList();
                    resp.setHeader("Access-Control-Allow-Origin", origin);
                    resp.setHeader("Access-Control-Allow-Methods", String.join(",", allowedMethodsList));
                    resp.setHeader("Access-Control-Allow-Headers", String.join(",", allowedHeadersList));

                    if(exposeHeadersList != null && !exposeHeadersList.isEmpty()) {
                        resp.setHeader("Access-Control-Expose-Headers", String.join(",", exposeHeadersList));
                    }

                    if(corsConfig.getMaxAgeSeconds() != null) {
                        resp.setHeader("Access-Control-Max-Age", corsConfig.getMaxAgeSeconds().toString());
                    }
                }
            }
        });


        System.out.println("跨域请求通过过滤器CorsConfigFilter");
        if(!"OPTIONS".equals(method)) {
            chain.doFilter(request, response);
        }
    }

}
