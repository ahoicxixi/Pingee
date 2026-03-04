package com.example.backend.vo;

import lombok.Data;

/**
 * 用户登录成功响应 VO（View Object）
 * <p>
 * VO 专门用于向前端响应数据，与 Entity 分离，
 * 只返回前端需要的字段，绝不包含密码等敏感信息。
 * </p>
 *
 * @author 毕业设计项目
 */
@Data
public class LoginVO {

    /** 生成的 JWT Token，前端后续请求需在 Header 携带 */
    private String token;

    /** 用户 ID */
    private Long userId;

    /** 用户手机号（脱敏显示：138****1234） */
    private String phone;

    /** 用户昵称 */
    private String nickname;

    /** 用户角色：0=普通用户，1=管理员 */
    private Integer role;
}
