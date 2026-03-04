package com.example.backend.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.backend.common.Result;
import com.example.backend.config.LoginInterceptor;
import com.example.backend.dto.MemoDTO;
import com.example.backend.entity.AppMemo;
import com.example.backend.service.MemoService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 备忘录控制器
 * <p>
 * ⚠️ 所有接口均需要登录（JWT Token），已通过 LoginInterceptor 全局拦截。
 * 请求 Header 格式：{@code Authorization: Bearer <token>}
 * </p>
 *
 * <b>接口列表：</b>
 * <ul>
 * <li>POST /api/memo - 创建备忘录</li>
 * <li>GET /api/memo/list - 分页查询当前用户的备忘录列表</li>
 * <li>GET /api/memo/{id} - 查询单条备忘录详情</li>
 * <li>PUT /api/memo/{id} - 更新备忘录</li>
 * <li>DELETE /api/memo/{id} - 逻辑删除备忘录</li>
 * </ul>
 *
 * @author 毕业设计项目
 */
@Slf4j
@RestController
@RequestMapping("/api/memo")
@RequiredArgsConstructor
public class MemoController {

    private final MemoService memoService;

    /**
     * 创建备忘录
     *
     * @param dto     备忘录内容（包含 content、type、unlockTime 等）
     * @param request 用于从 Attribute 获取当前登录用户 ID
     * @return 新创建的备忘录 ID
     */
    @PostMapping
    public Result<Long> create(@Valid @RequestBody MemoDTO dto, HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        Long memoId = memoService.create(dto, userId);
        return Result.success(memoId);
    }

    /**
     * 分页查询当前用户的备忘录列表
     *
     * @param page    当前页码（默认第 1 页）
     * @param size    每页条数（默认 10 条）
     * @param type    备忘录类型过滤（可选；0=普通，1=待办，2=时间胶囊）
     * @param request HTTP 请求（用于提取用户 ID）
     * @return 分页数据（含 records 列表和 total 总条数）
     */
    @GetMapping("/list")
    public Result<Page<AppMemo>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer type,
            HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        Page<AppMemo> pageResult = memoService.listByUser(page, size, type, userId);
        return Result.success(pageResult);
    }

    /**
     * 查询单条备忘录（包含时间胶囊内容展示逻辑）
     *
     * @param id      备忘录 ID（路径参数）
     * @param request HTTP 请求
     * @return 备忘录详情；若为未解锁的时间胶囊，content 字段返回 null
     */
    @GetMapping("/{id}")
    public Result<AppMemo> getById(@PathVariable Long id, HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        // TODO：在 Service 层实现时间胶囊的解锁时间校验（unlock_time < now() 才返回内容）
        AppMemo memo = memoService.getByIdAndUser(id, userId);
        return Result.success(memo);
    }

    /**
     * 更新备忘录内容（全量更新，前端需传入所有字段）
     *
     * @param id      备忘录 ID（路径参数）
     * @param dto     更新内容
     * @param request HTTP 请求
     * @return 操作成功响应
     */
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id,
            @Valid @RequestBody MemoDTO dto,
            HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        dto.setId(id);
        memoService.update(dto, userId);
        return Result.success();
    }

    /**
     * 逻辑删除备忘录
     * <p>
     * 本操作仅将 is_deleted 置为 1，数据库中的记录仍然保留，
     * 可用于"回收站"功能的后续扩展。
     * </p>
     *
     * @param id      备忘录 ID（路径参数）
     * @param request HTTP 请求
     * @return 操作成功响应
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id, HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        memoService.delete(id, userId);
        return Result.success();
    }

    // ─── 私有工具方法 ────────────────────────────────────────────

    /**
     * 从 Request Attribute 中获取当前登录用户 ID
     * （由 LoginInterceptor 解析 Token 后注入）
     */
    private Long getCurrentUserId(HttpServletRequest request) {
        return (Long) request.getAttribute(LoginInterceptor.CURRENT_USER_ID);
    }
}
