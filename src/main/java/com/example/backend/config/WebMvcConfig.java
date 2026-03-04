package com.example.backend.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Spring MVC 全局配置类
 * <p>
 * 主要完成两件事：
 * <ol>
 * <li>注册 {@link LoginInterceptor} 拦截器，指定哪些 API 路径需要登录才能访问</li>
 * <li>配置跨域资源共享（CORS），允许 Vue 3 Web 管理端从不同端口访问后端 API</li>
 * </ol>
 * </p>
 *
 * @author 毕业设计项目
 */
@Configuration
@RequiredArgsConstructor
public class WebMvcConfig implements WebMvcConfigurer {

    private final LoginInterceptor loginInterceptor;

    /**
     * 注册拦截器及其拦截/放行路径
     * <p>
     * 规则：
     * <ul>
     * <li>{@code addPathPatterns("/api/**")} - 拦截所有 /api/ 前缀的路径</li>
     * <li>{@code excludePathPatterns(...)} - 白名单：注册、登录无需验证 Token</li>
     * </ul>
     * </p>
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(loginInterceptor)
                .addPathPatterns("/api/**") // 拦截所有需认证的 API
                .excludePathPatterns(
                        "/api/auth/login", // 登录接口（无 Token）
                        "/api/auth/register", // 注册接口（无 Token）
                        "/api/test/**" // 开发测试接口（可按需移除）
                );
    }

    /**
     * 配置全局跨域策略（CORS）
     * <p>
     * Vue 3 开发服务器默认运行在 {@code http://localhost:5173}，
     * Android 模拟器访问宿主机使用 {@code http://10.0.2.2:8080}，
     * 需允许这些来源的跨域请求。
     * </p>
     * <b>注意：</b>生产环境应将 * 替换为实际的域名白名单，避免 CSRF 风险。
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOriginPatterns("*") // 开发环境允许所有来源；生产环境替换为具体域名
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600); // 预检请求（OPTIONS）的缓存时间（秒）
    }
}
