package com.xsyz.modules.generator.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AttributeInterceptor implements HandlerInterceptor {


    /**
     * 用户若再我们官网进行操作，如新建桶，上传对象，使用的是官网的域名com.xsyz.oss
     * 若用户使用第三方域名进行操作，如使用自己的域名，那么用户访问的域名格式为 user.{bucketName}.oss（我们返回给用户的域名格式为 user.{bucketName}.oss）
     * 通过域名，我们可以获取到相应的用户操作的桶
     * @param request
     * @param response
     * @param handler
     * @return
     * @throws Exception
     */

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {

        //当前访问为跨域访问
        if(request.getAttribute("Origin") != null) {
            String serverName = request.getServerName();  //获取桶名称
            String[] split = serverName.split("\\.");
            request.setAttribute("BucketName", split[2]);
        }
        //若不是跨域访问，直接通行，此时serverName属性为null

        System.out.println("请求通过拦截器AttributeInterceptor");
        return true;
    }
}
