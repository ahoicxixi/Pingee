package com.example.backend.common;

import lombok.Data;

/**
 * 统一 API 响应包装类
 * <p>
 * 所有 Controller 接口的返回值统一包装为此格式，便于前端（Android / Vue）统一处理。
 * 使用泛型 T 承载不同业务接口的数据载体（如列表、对象、布尔值等）。
 * </p>
 *
 * <b>响应示例：</b>
 * 
 * <pre>
 * {
 *   "code": 200,
 *   "message": "操作成功",
 *   "data": { ... }
 * }
 * </pre>
 *
 * @param <T> 响应数据类型
 * @author 毕业设计项目
 */
@Data
public class Result<T> {

    /** 业务状态码：200=成功，401=未登录，403=无权限，500=服务器错误 */
    private Integer code;

    /** 提示信息，成功或失败的描述文字 */
    private String message;

    /** 响应数据体，成功时携带业务数据；失败时通常为 null */
    private T data;

    // ─── 私有构造（通过静态工厂方法创建实例）────────────────

    private Result() {
    }

    private Result(Integer code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    // ─── 静态工厂方法 ────────────────────────────────────────

    /**
     * 操作成功，携带数据
     *
     * @param data 业务数据
     * @param <T>  数据类型
     * @return 成功响应对象
     */
    public static <T> Result<T> success(T data) {
        return new Result<>(200, "操作成功", data);
    }

    /**
     * 操作成功，无数据返回（如：删除操作）
     *
     * @param <T> 数据类型（通常为 Void）
     * @return 成功响应对象
     */
    public static <T> Result<T> success() {
        return new Result<>(200, "操作成功", null);
    }

    /**
     * 操作失败，自定义错误码与消息
     *
     * @param code    错误状态码
     * @param message 错误描述
     * @param <T>     数据类型
     * @return 失败响应对象
     */
    public static <T> Result<T> fail(Integer code, String message) {
        return new Result<>(code, message, null);
    }

    /**
     * 通用服务器内部错误（500）
     *
     * @param message 错误描述
     * @param <T>     数据类型
     * @return 失败响应对象
     */
    public static <T> Result<T> error(String message) {
        return new Result<>(500, message, null);
    }

    /**
     * 未登录或 Token 无效（401）
     *
     * @param <T> 数据类型
     * @return 未授权响应对象
     */
    public static <T> Result<T> unauthorized() {
        return new Result<>(401, "未登录或 Token 已过期，请重新登录", null);
    }

    /**
     * 无访问权限（403）
     *
     * @param <T> 数据类型
     * @return 禁止访问响应对象
     */
    public static <T> Result<T> forbidden() {
        return new Result<>(403, "无权限执行此操作", null);
    }
}
