package com.example.backend.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 账单流水实体类
 * <p>
 * 对应数据库表 {@code app_transaction}，记录用户的每一条收支流水。
 * {@code amount} 字段使用 BigDecimal 类型，保证金额计算精度，避免浮点数误差。
 * </p>
 *
 * @author 毕业设计项目
 */
@Data
@TableName("app_transaction")
public class AppTransaction {

    /** 账单主键，数据库自增 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 所属用户 ID，外键关联 sys_user.id */
    private Long userId;

    /**
     * 金额，精确到分（保留两位小数）
     * 统一存储绝对值，由 type 字段区分收支方向，避免歧义
     */
    private BigDecimal amount;

    /**
     * 账单类型：0=支出，1=收入
     * 注：也可根据 amount 正负号区分，此处选择独立字段以增强可读性
     */
    private Integer type;

    /**
     * 消费分类（如：餐饮、交通、购物、娱乐、日用、医疗）
     * 可由用户手选，也可由 AI 接口智能识别后填充
     */
    private String category;

    /** 账单备注，用户手写或由 AI 解析自然语言后填充 */
    private String note;

    /**
     * 实际交易时间
     * 用户可手动修改（如补录历史账单），与系统记录的 create_time 区分
     */
    private LocalDateTime transactionTime;

    /** 逻辑删除标志：0=正常，1=已删除 */
    @TableLogic
    private Integer isDeleted;

    /** 记录创建时间（系统自动填充） */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /** 记录更新时间（系统自动填充） */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
