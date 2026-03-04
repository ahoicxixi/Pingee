package com.example.backend.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 系统用户实体类
 * <p>
 * 对应数据库表 {@code sys_user}，存储 App 用户的账号信息。
 * 使用 Lombok @Data 自动生成 getter/setter/toString/equals/hashCode。
 * </p>
 *
 * @author 毕业设计项目
 */
@Data
@TableName("sys_user") // MyBatis-Plus：指定对应的数据库表名
public class SysUser {

    /** 用户主键，对应数据库自增 id */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 手机号，作为唯一登录账号 */
    private String phone;

    /**
     * 密码（BCrypt 哈希值）
     * 注意：序列化为 JSON 时应排除此字段，避免密码泄露给前端
     * 可在 VO 层通过不包含此字段来实现（不要在 Entity 上加 @JsonIgnore，职责分离）
     */
    private String password;

    /** 用户昵称（可选） */
    private String nickname;

    /**
     * 用户角色：0=普通用户，1=管理员
     * 可扩展为枚举类型以提升可读性
     */
    private Integer role;

    /**
     * 逻辑删除标志：0=正常，1=已删除
     * 配合 application.yml 中的 mybatis-plus.global-config.db-config 使用
     */
    @TableLogic
    private Integer isDeleted;

    /** 账号创建时间（由数据库 DEFAULT CURRENT_TIMESTAMP 自动填充） */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /** 最后更新时间（由数据库 ON UPDATE CURRENT_TIMESTAMP 自动填充） */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
