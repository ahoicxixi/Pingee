package com.example.backend.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 备忘录实体类
 * <p>
 * 对应数据库表 {@code app_memo}，支持三种类型：
 * <ul>
 * <li>0 - 普通备忘录</li>
 * <li>1 - 待办事项（Todo）</li>
 * <li>2 - 时间胶囊（设置解锁时间后才可查看）</li>
 * </ul>
 * </p>
 *
 * @author 毕业设计项目
 */
@Data
@TableName("app_memo")
public class AppMemo {

    /** 备忘录主键，数据库自增 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 所属用户 ID，外键关联 sys_user.id */
    private Long userId;

    /** 标题（可由 AI 根据内容自动摘要生成） */
    private String title;

    /** 正文内容 */
    private String content;

    /**
     * 备忘录类型：
     * 0 - 普通备忘录
     * 1 - 待办事项
     * 2 - 时间胶囊
     */
    private Integer type;

    /**
     * 是否为时间胶囊（冗余字段）
     * 0=否，1=是；等价于 type == 2，方便某些场景直接过滤
     */
    private Integer isCapsule;

    /**
     * 时间胶囊解锁时间
     * 仅当 isCapsule=1 时有意义；在 unlock_time 之前，内容对用户不可见
     */
    private LocalDateTime unlockTime;

    /**
     * 待办完成状态：0=未完成，1=已完成
     * 仅当 type=1（待办事项）时有意义
     */
    private Integer isCompleted;

    /**
     * 逻辑删除标志：0=正常，1=已删除
     * MyBatis-Plus 会在查询时自动附加 WHERE is_deleted = 0 条件
     */
    @TableLogic
    private Integer isDeleted;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /** 更新时间 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
