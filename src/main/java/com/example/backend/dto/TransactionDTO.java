package com.example.backend.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 创建/更新账单请求 DTO
 *
 * @author 毕业设计项目
 */
@Data
public class TransactionDTO {

    /** 账单 ID（更新时必传，创建时为 null） */
    private Long id;

    /** 金额（必填，最小值 0.01） */
    @NotNull(message = "金额不能为空")
    @DecimalMin(value = "0.01", message = "金额最小为 0.01")
    private BigDecimal amount;

    /**
     * 账单类型（必填）：0=支出，1=收入
     */
    @NotNull(message = "账单类型不能为空")
    private Integer type;

    /**
     * 消费分类（可选，不传时 AI 会自动识别）
     * 参考值：餐饮、交通、购物、娱乐、日用、医疗、教育、其他
     */
    private String category;

    /** 账单备注（可由用户手写或 AI 解析后回填） */
    private String note;

    /**
     * 实际交易时间（可选，不传则默认为当前时间）
     * 前端格式：yyyy-MM-dd HH:mm:ss
     */
    private LocalDateTime transactionTime;
}
