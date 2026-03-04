package com.example.backend.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.backend.common.Result;
import com.example.backend.config.LoginInterceptor;
import com.example.backend.dto.TransactionDTO;
import com.example.backend.entity.AppTransaction;
import com.example.backend.service.FinanceService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

/**
 * 账单控制器（Finance Controller）
 * <p>
 * ⚠️ 所有接口均需要登录（JWT Token），已通过 LoginInterceptor 全局拦截。
 * </p>
 *
 * <b>接口列表：</b>
 * <ul>
 * <li>POST /api/finance - 新增账单</li>
 * <li>GET /api/finance/list - 分页查询账单列表（支持按月份过滤）</li>
 * <li>GET /api/finance/{id} - 查询单条账单</li>
 * <li>PUT /api/finance/{id} - 更新账单</li>
 * <li>DELETE /api/finance/{id} - 删除账单</li>
 * <li>GET /api/finance/summary - 月度收支统计摘要</li>
 * </ul>
 *
 * @author 毕业设计项目
 */
@Slf4j
@RestController
@RequestMapping("/api/finance")
@RequiredArgsConstructor
public class FinanceController {

    private final FinanceService financeService;

    /** 新增账单 */
    @PostMapping
    public Result<Long> create(@Valid @RequestBody TransactionDTO dto, HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        Long id = financeService.create(dto, userId);
        return Result.success(id);
    }

    /**
     * 分页查询账单列表
     *
     * @param page  页码（默认 1）
     * @param size  每页条数（默认 10）
     * @param month 按月过滤（格式：2026-03，可选）
     * @param type  收支类型过滤（0=支出，1=收入，可选）
     */
    @GetMapping("/list")
    public Result<Page<AppTransaction>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String month,
            @RequestParam(required = false) Integer type,
            HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        return Result.success(financeService.listByUser(page, size, month, type, userId));
    }

    /** 查询单条账单详情 */
    @GetMapping("/{id}")
    public Result<AppTransaction> getById(@PathVariable Long id, HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        return Result.success(financeService.getByIdAndUser(id, userId));
    }

    /** 更新账单 */
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id,
            @Valid @RequestBody TransactionDTO dto,
            HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        dto.setId(id);
        financeService.update(dto, userId);
        return Result.success();
    }

    /** 删除账单（逻辑删除） */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id, HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        financeService.delete(id, userId);
        return Result.success();
    }

    /**
     * 月度收支摘要统计
     * <p>
     * 返回指定月份的总收入、总支出和净额（收入-支出），
     * 用于 App 首页的财务概览卡片。
     * </p>
     *
     * @param month 月份，格式：2026-03
     * @return Map: { "income": 5000.00, "outcome": 3200.00, "net": 1800.00 }
     */
    @GetMapping("/summary")
    public Result<Map<String, BigDecimal>> summary(@RequestParam String month,
            HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        // TODO：实现月度统计逻辑（调用 AppTransactionMapper.sumAmountByUserAndType）
        return Result.success(financeService.getMonthlySummary(month, userId));
    }

    private Long getCurrentUserId(HttpServletRequest request) {
        return (Long) request.getAttribute(LoginInterceptor.CURRENT_USER_ID);
    }
}
