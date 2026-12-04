package com.gzu.ctts.common.interceptor;

import com.gzu.ctts.common.context.CurrentUserContext;
import com.gzu.ctts.common.jwt.JwtUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gzu.ctts.entity.User;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
@RequiredArgsConstructor
public class LoginInterceptor implements HandlerInterceptor {
    private static final Logger log = LoggerFactory.getLogger(LoginInterceptor.class);
    private static final String AUTH_HEADER = "Authorization";
    private static final String BEARER_PREFIX = "Bearer ";
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private final JwtUtil jwtUtil;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response,
                             Object handler) throws Exception {
        // 1. 从 Header 取 Authorization
        String authHeader = request.getHeader(AUTH_HEADER);
        if (authHeader == null || authHeader.isBlank()) {
            return writeUnauthorized(response, "未携带 Token，请先登录", request.getRequestURI());
        }

        // 2. 校验 Bearer 前缀
        if (!authHeader.startsWith(BEARER_PREFIX)) {
            return writeUnauthorized(response, "Token 格式错误，应为 'Bearer <token>'", request.getRequestURI());
        }

        // 3. 剥离前缀得到纯 Token
        String token = authHeader.substring(BEARER_PREFIX.length()).trim();

        // 4. 解析校验 Token
        Claims claims;
        try {
            claims = jwtUtil.parseToken(token);
        } catch (Exception e) {
            return writeUnauthorized(response, "Token 无效或已过期: " + e.getMessage(), request.getRequestURI());
        }

        // 5. 提取用户信息并存入 ThreadLocal
        Long userId = claims.get(JwtUtil.CLAIM_USER_ID, Long.class);
        String username = claims.get(JwtUtil.CLAIM_USERNAME, String.class);
        String role = claims.get(JwtUtil.CLAIM_ROLE, String.class);
        User user = new User();
        user.setId(userId);
        user.setUsername(username);
        CurrentUserContext.set(user);

        log.debug("认证通过: userId={}, username={}, role={}, uri={}",
                userId, username, role, request.getRequestURI());
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        // 必须 remove，防止线程池复用导致用户串号
        CurrentUserContext.remove();
    }

    /**
     * 统一写 401 响应
     */
    private boolean writeUnauthorized(HttpServletResponse response, String message, String path) throws Exception {
        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        Map<String, Object> body = new HashMap<>();
        body.put("code", HttpStatus.UNAUTHORIZED.value());
        body.put("message", message);
        body.put("path", path);
        response.getWriter().write(MAPPER.writeValueAsString(body));
        return false;   // 返回 false 拦截请求
    }
}
