package com.example.backend.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.backend.dto.TransactionDTO;
import com.example.backend.entity.AppTransaction;

import java.math.BigDecimal;
import java.util.Map;

/**
 * 账单 Service 接口
 *
 * @author 毕业设计项目
 */
public interface FinanceService {

    Long create(TransactionDTO dto, Long userId);

    /**
     * @param month 格式：2026-03（用于按月过滤）
     */
    Page<AppTransaction> listByUser(Integer page, Integer size, String month, Integer type, Long userId);

    AppTransaction getByIdAndUser(Long id, Long userId);

    void update(TransactionDTO dto, Long userId);

    void delete(Long id, Long userId);

    /**
     * 月度收支摘要
     *
     * @param month 格式：2026-03
     * @return { "income": x, "outcome": x, "net": x }
     */
    Map<String, BigDecimal> getMonthlySummary(String month, Long userId);
}
