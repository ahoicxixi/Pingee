package com.example.backend.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 系统操作日志实体类
 * <p>
 * 对应数据库表 {@code sys_log}，记录用户的关键操作行为，
 * 可用于后台用户行为分析、安全审查和调试。
 * 注意：该表不设逻辑删除，由运维人员定期归档历史数据。
 * </p>
 *
 * @author 毕业设计项目
 */
@Data
@TableName("sys_log")
public class SysLog {

    /** 日志主键，数据库自增 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 操作用户 ID，关联 sys_user.id
     * 允许为 null：表示用户未登录时的匿名操作（如注册）
     */
    private Long userId;

    /** 操作描述（如："用户登录"、"创建备忘录"、"调用 AI 解析"） */
    private String action;

    /** 所属功能模块（如：auth、memo、finance、ai） */
    private String module;

    /** 客户端 IP 地址（可用于安全分析和地域统计） */
    private String ipAddress;

    /** 请求的 API 路径（如：/api/memo/list） */
    private String requestUrl;

    /** 操作结果：0=失败，1=成功 */
    private Integer status;

    /** 附加备注（如失败时的错误信息摘要） */
    private String remark;

    /**
     * 日志记录时间（由数据库 DEFAULT CURRENT_TIMESTAMP 自动填充）
     * 不配置 MyBatis-Plus 的自动填充，直接依赖数据库
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
