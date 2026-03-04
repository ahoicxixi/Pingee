package com.example.backend.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * AI 智能解析请求 DTO
 * <p>
 * 用于接收用户在 App 中输入的自然语言文本，发送给 DeepSeek AI 进行智能解析。
 * 示例输入：
 * <ul>
 * <li>"今天中午和朋友吃饭花了 68 块" → AI 解析为账单（category=餐饮，amount=68，type=0）</li>
 * <li>"下周三下午 3 点开会记得带材料" → AI 解析为待办事项</li>
 * </ul>
 * </p>
 *
 * @author 毕业设计项目
 */
@Data
public class AiParseDTO {

    /**
     * 用户输入的自然语言文本（必填）
     * 长度限制：1~500 字符
     */
    @NotBlank(message = "输入文本不能为空")
    private String text;

    /**
     * 解析模式（可选）：
     * <ul>
     * <li>"auto" - AI 自动判断是备忘录还是账单（默认）</li>
     * <li>"memo" - 强制解析为备忘录</li>
     * <li>"finance"- 强制解析为账单</li>
     * </ul>
     * TODO：后续可据此切换 System Prompt 以提升解析精度
     */
    private String mode = "auto";
}
