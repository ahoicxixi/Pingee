package com.example.backend.config;

import com.example.backend.utils.JwtUtil;
import com.example.backend.common.Result;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 登录鉴权拦截器
 * <p>
 * 实现 {@link HandlerInterceptor} 接口，在请求到达 Controller 之前验证 JWT Token。
 * 拦截逻辑：
 * <ol>
 * <li>从请求 Header 的 {@code Authorization} 字段提取
 * Token（格式：{@code Bearer <token>}）</li>
 * <li>调用 {@link JwtUtil#validateToken(String)} 验证 Token 合法性</li>
 * <li>验证通过：将用户 ID 存入 {@code HttpServletRequest} 的 Attribute，供后续 Controller
 * 使用</li>
 * <li>验证失败：直接返回 HTTP 401 响应，阻止请求继续执行</li>
 * </ol>
 * 通过 {@link WebMvcConfig} 配置哪些路径需要被此拦截器拦截。
 * </p>
 *
 * @author 毕业设计项目
 * @see WebMvcConfig
 */
@Slf4j
@Component
@RequiredArgsConstructor // Lombok：为 final 字段生成构造器注入（代替 @Autowired）
public class LoginInterceptor implements HandlerInterceptor {

    /** Token 在请求 Header 中的字段名 */
    public static final String AUTH_HEADER = "Authorization";

    /** Bearer Token 前缀 */
    public static final String TOKEN_PREFIX = "Bearer ";

    /** 将解析出的用户 ID 存放在 Request Attribute 中的 key 名 */
    public static final String CURRENT_USER_ID = "currentUserId";

    private final JwtUtil jwtUtil;
    private final ObjectMapper objectMapper; // Spring 自动注入的 Jackson 序列化器

    /**
     * 请求到达 Controller 之前的预处理逻辑
     *
     * @param request  HTTP 请求
     * @param response HTTP 响应
     * @param handler  即将执行的 Controller 方法（HandlerMethod 类型）
     * @return {@code true}=放行，{@code false}=拦截（后续 Controller 不会执行）
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        // 1. 从请求头提取 Authorization 字段
        String authHeader = request.getHeader(AUTH_HEADER);

        // 2. 检查 Header 格式是否正确（必须以 "Bearer " 开头）
        if (!StringUtils.hasText(authHeader) || !authHeader.startsWith(TOKEN_PREFIX)) {
            log.warn("请求 [{}] 缺少有效的 Authorization Header", request.getRequestURI());
            writeUnauthorizedResponse(response);
            return false;
        }

        // 3. 截取 "Bearer " 前缀后的纯 Token 字符串
        String token = authHeader.substring(TOKEN_PREFIX.length());

        // 4. 验证 Token 合法性（签名正确 + 未过期）
        if (!jwtUtil.validateToken(token)) {
            log.warn("请求 [{}] 携带了无效或过期的 JWT Token", request.getRequestURI());
            writeUnauthorizedResponse(response);
            return false;
        }

        // 5. 从 Token 中解析用户 ID，存入 Request Attribute，Controller 可用如下方式获取：
        // Long userId = (Long) request.getAttribute(LoginInterceptor.CURRENT_USER_ID);
        Claims claims = jwtUtil.parseToken(token);
        Long userId = Long.parseLong(claims.getSubject());
        request.setAttribute(CURRENT_USER_ID, userId);

        log.debug("JWT 鉴权通过，用户 ID: {}，请求: {}", userId, request.getRequestURI());
        return true; // 放行
    }

    /**
     * 向客户端写入 401 未授权 JSON 响应
     *
     * @param response HTTP 响应对象
     */
    private void writeUnauthorizedResponse(HttpServletResponse response) throws Exception {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");
        // 使用 Result 工具类构造标准格式的错误响应体
        String json = objectMapper.writeValueAsString(Result.unauthorized());
        response.getWriter().write(json);
    }
}
