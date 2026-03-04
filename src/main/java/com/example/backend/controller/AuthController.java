package com.example.backend.controller;

import com.example.backend.common.Result;
import com.example.backend.dto.AuthDTO;
import com.example.backend.service.AuthService;
import com.example.backend.vo.LoginVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 认证控制器（Authorization Controller）
 * <p>
 * 提供用户注册与登录接口，这两个接口已在 {@link com.example.backend.config.WebMvcConfig}
 * 中被配置为白名单，不需要携带 JWT Token 即可访问。
 * </p>
 *
 * <b>接口列表：</b>
 * <ul>
 * <li>POST /api/auth/register - 用户注册</li>
 * <li>POST /api/auth/login - 用户登录，返回 JWT Token</li>
 * </ul>
 *
 * @author 毕业设计项目
 */
@Slf4j
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /**
     * 用户注册接口
     *
     * @param dto 注册请求体（手机号 + 密码）；{@code @Valid} 触发参数校验
     * @return 成功时返回空 data（前端弹出"注册成功，请登录"提示）
     *
     *         <b>请求示例：</b>
     * 
     *         <pre>
     * POST /api/auth/register
     * Content-Type: application/json
     *
     * { "phone": "13812345678", "password": "secret123" }
     *         </pre>
     */
    @PostMapping("/register")
    public Result<Void> register(@Valid @RequestBody AuthDTO dto) {
        authService.register(dto);
        return Result.success();
    }

    /**
     * 用户登录接口
     *
     * @param dto 登录请求体（手机号 + 密码）
     * @return 包含 JWT Token 和用户基本信息的响应
     *
     *         <b>响应示例：</b>
     * 
     *         <pre>
     * {
     *   "code": 200,
     *   "message": "操作成功",
     *   "data": {
     *     "token": "eyJhbGciOiJIUzI1NiJ9...",
     *     "userId": 1,
     *     "phone": "138****5678",
     *     "nickname": null,
     *     "role": 0
     *   }
     * }
     *         </pre>
     */
    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody AuthDTO dto) {
        LoginVO vo = authService.login(dto);
        return Result.success(vo);
    }
}
