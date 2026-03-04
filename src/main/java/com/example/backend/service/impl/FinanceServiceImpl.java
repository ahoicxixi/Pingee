package com.example.backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.backend.dto.TransactionDTO;
import com.example.backend.entity.AppTransaction;
import com.example.backend.mapper.AppTransactionMapper;
import com.example.backend.service.FinanceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/**
 * 账单 Service 实现类
 *
 * @author 毕业设计项目
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FinanceServiceImpl implements FinanceService {

    private final AppTransactionMapper appTransactionMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(TransactionDTO dto, Long userId) {
        AppTransaction tx = new AppTransaction();
        tx.setUserId(userId);
        tx.setAmount(dto.getAmount());
        tx.setType(dto.getType());
        tx.setCategory(StringUtils.hasText(dto.getCategory()) ? dto.getCategory() : "其他");
        tx.setNote(dto.getNote());
        // 若未提供交易时间，默认取当前时间
        tx.setTransactionTime(dto.getTransactionTime() != null ? dto.getTransactionTime() : LocalDateTime.now());
        tx.setIsDeleted(0);
        appTransactionMapper.insert(tx);
        log.info("用户 {} 添加了账单，ID: {}，金额: {}", userId, tx.getId(), tx.getAmount());
        return tx.getId();
    }

    @Override
    public Page<AppTransaction> listByUser(Integer page, Integer size, String month, Integer type, Long userId) {
        Page<AppTransaction> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<AppTransaction> wrapper = new LambdaQueryWrapper<AppTransaction>()
                .eq(AppTransaction::getUserId, userId)
                .eq(type != null, AppTransaction::getType, type)
                .orderByDesc(AppTransaction::getTransactionTime);

        // 按月过滤：将 "2026-03" 转换为时间段 [2026-03-01 00:00:00, 2026-03-31 23:59:59]
        if (StringUtils.hasText(month)) {
            YearMonth ym = YearMonth.parse(month, DateTimeFormatter.ofPattern("yyyy-MM"));
            LocalDateTime start = ym.atDay(1).atStartOfDay();
            LocalDateTime end = ym.atEndOfMonth().atTime(23, 59, 59);
            wrapper.between(AppTransaction::getTransactionTime, start, end);
        }

        return appTransactionMapper.selectPage(pageParam, wrapper);
    }

    @Override
    public AppTransaction getByIdAndUser(Long id, Long userId) {
        AppTransaction tx = appTransactionMapper.selectOne(
                new LambdaQueryWrapper<AppTransaction>()
                        .eq(AppTransaction::getId, id)
                        .eq(AppTransaction::getUserId, userId));
        if (tx == null) {
            throw new RuntimeException("账单不存在或无权访问");
        }
        return tx;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(TransactionDTO dto, Long userId) {
        getByIdAndUser(dto.getId(), userId); // 验证归属权
        AppTransaction tx = new AppTransaction();
        tx.setId(dto.getId());
        tx.setAmount(dto.getAmount());
        tx.setType(dto.getType());
        tx.setCategory(dto.getCategory());
        tx.setNote(dto.getNote());
        tx.setTransactionTime(dto.getTransactionTime());
        appTransactionMapper.updateById(tx);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id, Long userId) {
        getByIdAndUser(id, userId); // 验证归属权
        appTransactionMapper.deleteById(id);
    }

    @Override
    public Map<String, BigDecimal> getMonthlySummary(String month, Long userId) {
        YearMonth ym = YearMonth.parse(month, DateTimeFormatter.ofPattern("yyyy-MM"));
        LocalDateTime start = ym.atDay(1).atStartOfDay();
        LocalDateTime end = ym.atEndOfMonth().atTime(23, 59, 59);

        // 查询收入总额（type=1）
        BigDecimal income = appTransactionMapper.sumAmountByUserAndType(userId, 1, start, end);
        income = income != null ? income : BigDecimal.ZERO;

        // 查询支出总额（type=0）
        BigDecimal outcome = appTransactionMapper.sumAmountByUserAndType(userId, 0, start, end);
        outcome = outcome != null ? outcome : BigDecimal.ZERO;

        Map<String, BigDecimal> result = new HashMap<>();
        result.put("income", income);
        result.put("outcome", outcome);
        result.put("net", income.subtract(outcome)); // 净收入 = 收入 - 支出
        return result;
    }
}
