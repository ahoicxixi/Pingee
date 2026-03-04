package com.example.backend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.backend.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户 Mapper 接口
 * <p>
 * 继承 {@link BaseMapper} 后，自动获得以下单表 CRUD 能力（无需编写 SQL）：
 * <ul>
 * <li>{@code insert(entity)} - 插入记录</li>
 * <li>{@code deleteById(id)} - 按主键逻辑删除</li>
 * <li>{@code updateById(entity)} - 按主键更新（仅更新非 null 字段）</li>
 * <li>{@code selectById(id)} - 按主键查询</li>
 * <li>{@code selectList(wrapper)} - 条件查询列表</li>
 * <li>{@code selectPage(page, wrapper)} - 分页查询（需配合 PaginationInterceptor）</li>
 * </ul>
 * 如需自定义复杂 SQL，可在此接口添加方法，并在 resources/mapper/SysUserMapper.xml 中编写。
 * </p>
 *
 * @author 毕业设计项目
 */
@Mapper
public interface SysUserMapper extends BaseMapper<SysUser> {
    // 扩展示例：自定义查询方法（XML 中实现）
    // SysUser selectByPhone(String phone);
}
