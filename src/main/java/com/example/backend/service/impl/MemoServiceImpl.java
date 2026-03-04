package com.example.backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.backend.dto.MemoDTO;
import com.example.backend.entity.AppMemo;
import com.example.backend.mapper.AppMemoMapper;
import com.example.backend.service.MemoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * 备忘录 Service 实现类
 *
 * @author 毕业设计项目
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MemoServiceImpl implements MemoService {

    private final AppMemoMapper appMemoMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(MemoDTO dto, Long userId) {
        AppMemo memo = new AppMemo();
        memo.setUserId(userId);
        memo.setContent(dto.getContent());
        memo.setTitle(dto.getTitle());
        memo.setType(dto.getType());
        // 时间胶囊特殊处理
        boolean isCapsule = Objects.equals(dto.getType(), 2);
        memo.setIsCapsule(isCapsule ? 1 : 0);
        memo.setUnlockTime(dto.getUnlockTime());
        memo.setIsCompleted(0); // 默认未完成
        memo.setIsDeleted(0);

        appMemoMapper.insert(memo);
        // TODO：如果 type != 2（非时间胶囊），可调用 AI 接口异步生成标题摘要
        log.info("用户 {} 创建了备忘录，ID: {}", userId, memo.getId());
        return memo.getId();
    }

    @Override
    public Page<AppMemo> listByUser(Integer page, Integer size, Integer type, Long userId) {
        // 使用 MyBatis-Plus 分页插件（需在 config 包中注册 MybatisPlusInterceptor）
        Page<AppMemo> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<AppMemo> wrapper = new LambdaQueryWrapper<AppMemo>()
                .eq(AppMemo::getUserId, userId)
                .eq(type != null, AppMemo::getType, type) // 条件查询：type 不为 null 时才加此条件
                .orderByDesc(AppMemo::getCreateTime); // 按创建时间倒序排列（最新的在最前）
        return appMemoMapper.selectPage(pageParam, wrapper);
    }

    @Override
    public AppMemo getByIdAndUser(Long id, Long userId) {
        AppMemo memo = appMemoMapper.selectOne(
                new LambdaQueryWrapper<AppMemo>()
                        .eq(AppMemo::getId, id)
                        .eq(AppMemo::getUserId, userId) // 关键：确保只能查自己的数据
        );
        if (memo == null) {
            throw new RuntimeException("备忘录不存在或无权访问");
        }
        // 时间胶囊：未到解锁时间则隐藏内容
        if (Objects.equals(memo.getIsCapsule(), 1)
                && memo.getUnlockTime() != null
                && LocalDateTime.now().isBefore(memo.getUnlockTime())) {
            memo.setContent(null); // 隐藏内容，前端需显示"时间胶囊尚未解锁"提示
        }
        return memo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(MemoDTO dto, Long userId) {
        // 先查询验证归属权
        getByIdAndUser(dto.getId(), userId);
        AppMemo memo = new AppMemo();
        memo.setId(dto.getId());
        memo.setTitle(dto.getTitle());
        memo.setContent(dto.getContent());
        memo.setType(dto.getType());
        memo.setUnlockTime(dto.getUnlockTime());
        memo.setIsCompleted(dto.getIsCompleted());
        // TODO：更新时可再次调用 AI 更新标题摘要
        appMemoMapper.updateById(memo);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id, Long userId) {
        // 验证归属权后执行 MyBatis-Plus 逻辑删除（自动将 is_deleted 置为 1）
        getByIdAndUser(id, userId);
        appMemoMapper.deleteById(id);
    }
}
