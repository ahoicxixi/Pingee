package com.example.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 登录/注册请求 DTO（Data Transfer Object）
 * <p>
 * DTO 用于接收前端传来的请求参数，与 Entity 严格分离：
 * - Entity 映射数据库表结构
 * - DTO 映射前端请求体结构
 * 使用 {@code @Valid} 注解触发字段校验，减少 Controller 中的 if 校验代码量。
 * </p>
 *
 * @author 毕业设计项目
 */
@Data
public class AuthDTO {

    /** 手机号（登录账号），11位纯数字 */
    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    /** 密码，6~20位，前端传明文，后端加密存储 */
    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 20, message = "密码长度为 6~20 位")
    private String password;
}
