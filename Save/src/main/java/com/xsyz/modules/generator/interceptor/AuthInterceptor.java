package com.xsyz.modules.generator.interceptor;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xsyz.modules.generator.entity.UsersEntity;
import com.xsyz.modules.generator.exception.UserException;
import com.xsyz.modules.generator.service.UsersService;
import com.xsyz.modules.generator.utils.HmacSha256Utils;
import io.micrometer.core.instrument.util.IOUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.http.HttpRequest;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class AuthInterceptor implements HandlerInterceptor {

    private static final String TOKEN_PREFIX = "Bearer ";  // Authorization 头的标准前缀
    private static final String HMACSHA = "HmacSHA256 ";

    @Value("${Auth.pre}")
    private String pre;

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {

        String requestURI = request.getRequestURI();
        String method = request.getMethod();

        log.info("=== 拦截器生效 ===");
        log.info("请求路径：{}", requestURI);
        log.info("请求方法：{}", method);
        log.info("完整 URL: {}", request.getRequestURL());
        System.out.println("请求通过拦截器AuthInterceptor");

        // OPTIONS 请求直接放行（CORS 预检）
        if ("OPTIONS".equalsIgnoreCase(method)) {
            log.info("OPTIONS 预检请求，直接放行");
            return true;
        }

        String authorization = request.getHeader("Authorization");
        log.info("Authorization 头：{}", authorization);

        if (authorization == null) {
            // 缺少或无效的 Authorization 头
            sendUnauthorizedResponse(response, "Missing or invalid Authorization header");
            return false;
        }

        if(authorization.startsWith(TOKEN_PREFIX)){
            String token = pre + "token: " + authorization.substring(TOKEN_PREFIX.length());

            String userToken = redisTemplate.opsForValue().get(token);

            if (userToken == null) {
                // Token 无效或已过期
                sendUnauthorizedResponse(response, "Invalid or expired token");
                return false;
            }

            //重新设置过期时间
            redisTemplate.expire(token, 30, TimeUnit.MINUTES);
            // 4. 将用户信息存入 request 属性，后续控制器可直接获取
            request.setAttribute("userInfo", userToken);  // 若存储的是 JSON 字符串，可解析为对象
            // 如果存储的是用户ID等简单值，可以直接设置
            // request.setAttribute("userId", userInfoJson);

            return true;
        }

        if (authorization.startsWith(HMACSHA)) {
            return checkHMACSHA(request);
        }

        return false;
    }


    @Autowired
    private UsersService usersService;


    private boolean checkHMACSHA(HttpServletRequest request) throws IOException {
        // 1. 从请求头获取签名参数
        String accessKey = request.getHeader("X-Access-Key");
        String timestampStr = request.getHeader("X-Timestamp");
        String signature = request.getHeader("X-Signature");

        if (accessKey == null || timestampStr == null || signature == null) {
            throw new RuntimeException("Missing signature parameters");
        }

        // 2. 验证时间戳是否过期（例如允许5分钟误差）
        long timestamp = Long.parseLong(timestampStr);
        long now = System.currentTimeMillis() / 1000;
        if (Math.abs(now - timestamp) > 300) {
            throw new RuntimeException("Request expired");
        }

        QueryWrapper<UsersEntity> accessWrapper = new QueryWrapper<UsersEntity>().eq("access_key", accessKey);
        UsersEntity one = usersService.getOne(accessWrapper);
        if(one == null) {
            //抛出用户不存在异常
            throw new UserException("用户不存在");
        }

        String secretKey = one.getSecretKey();

        // 4. 构建待签名字符串（需包含请求方法、路径、时间戳、请求体等）
        String method = request.getMethod();
        String path = request.getRequestURI();
        String body = getRequestBody(request); // 注意：请求体只能读取一次，需使用包装类
        String stringToSign = buildStringToSign(method, path, timestamp, body);

        String calculatedSignature = HmacSha256Utils.calculate(secretKey, stringToSign);
        if (!calculatedSignature.equals(signature)) {
            throw new RuntimeException("Signature verification failed");
        }

        request.setAttribute("userInfo", one);

        return true; //验证通过放行
    }

    // 读取请求体的辅助方法（需处理流只能读一次的问题，见下文）
    private String getRequestBody(HttpServletRequest request) throws IOException {
        // 实际使用时，建议在过滤器中使用 ContentCachingRequestWrapper 包装 request
        return IOUtils.toString(request.getInputStream(), StandardCharsets.UTF_8);
    }

    // 构建待签名字符串的方法（需与客户端约定一致）
    private String buildStringToSign(String method, String path, long timestamp, String body) {
        return method + "\n" + path + "\n" + timestamp + "\n" + body;
    }

    /**
     * 返回统一的 401 错误信息
     */
    private void sendUnauthorizedResponse(HttpServletResponse response, String message) throws Exception {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");
        PrintWriter out = response.getWriter();
        Map<String, Object> result = new HashMap<>();
        result.put("code", 401);
        result.put("msg", message);
        ObjectMapper mapper = new ObjectMapper();
        out.write(mapper.writeValueAsString(result));
        out.flush();
        out.close();
    }
}
