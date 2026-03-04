package com.example.backend.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.backend.dto.MemoDTO;
import com.example.backend.entity.AppMemo;

/**
 * 备忘录 Service 接口
 *
 * @author 毕业设计项目
 */
public interface MemoService {

    /**
     * 创建备忘录
     *
     * @param dto    备忘录数据
     * @param userId 当前登录用户 ID（由 Interceptor 注入）
     * @return 新备忘录的主键 ID
     */
    Long create(MemoDTO dto, Long userId);

    /**
     * 分页查询当前用户的备忘录列表
     *
     * @param page   当前页码（从 1 开始）
     * @param size   每页条数
     * @param type   类型过滤（null 表示不过滤）
     * @param userId 当前登录用户 ID
     * @return MyBatis-Plus 分页对象（含 records 和 total）
     */
    Page<AppMemo> listByUser(Integer page, Integer size, Integer type, Long userId);

    /**
     * 查询单条备忘录（校验归属权）
     *
     * @param id     备忘录 ID
     * @param userId 当前登录用户 ID（防止越权访问他人的备忘录）
     * @return 备忘录实体（若为未解锁的时间胶囊，content 置为 null）
     */
    AppMemo getByIdAndUser(Long id, Long userId);

    /**
     * 更新备忘录内容
     *
     * @param dto    更新数据（包含 id）
     * @param userId 当前登录用户 ID（防越权）
     */
    void update(MemoDTO dto, Long userId);

    /**
     * 逻辑删除备忘录
     *
     * @param id     备忘录 ID
     * @param userId 当前登录用户 ID（防越权）
     */
    void delete(Long id, Long userId);
}
