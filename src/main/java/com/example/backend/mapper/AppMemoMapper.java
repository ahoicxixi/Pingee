package com.example.backend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.backend.entity.AppMemo;
import org.apache.ibatis.annotations.Mapper;

/**
 * 备忘录 Mapper 接口
 * <p>
 * 继承 {@link BaseMapper} 获得完整单表 CRUD 能力。
 * MyBatis-Plus 的逻辑删除已通过全局配置自动生效：
 * 查询时自动附加 {@code AND is_deleted = 0} 条件。
 * </p>
 *
 * @author 毕业设计项目
 */
@Mapper
public interface AppMemoMapper extends BaseMapper<AppMemo> {
    // TODO：如需跨表联查（如附带用户信息），在此添加方法并配置 XML
}
