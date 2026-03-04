package com.example.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 创建/更新备忘录请求 DTO
 *
 * @author 毕业设计项目
 */
@Data
public class MemoDTO {

    /** 备忘录 ID（更新时必传，创建时为 null） */
    private Long id;

    /** 标题（可选，不传时可由 AI 自动摘要） */
    private String title;

    /** 正文内容（必填） */
    @NotBlank(message = "备忘录内容不能为空")
    private String content;

    /**
     * 类型（必填）：0=普通，1=待办，2=时间胶囊
     * TODO：可替换为枚举类 MemoType 增强类型安全性
     */
    @NotNull(message = "备忘录类型不能为空")
    private Integer type;

    /**
     * 时间胶囊解锁时间（type=2 时必填）
     * 前端格式：yyyy-MM-dd HH:mm:ss
     */
    private LocalDateTime unlockTime;

    /** 待办完成状态（type=1 时使用）：0=未完成，1=已完成 */
    private Integer isCompleted;
}
