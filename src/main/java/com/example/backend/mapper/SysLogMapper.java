package com.example.backend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.backend.entity.SysLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 操作日志 Mapper 接口
 * <p>
 * 日志表仅做插入（append-only），继承 BaseMapper 后主要使用 insert 方法。
 * </p>
 *
 * @author 毕业设计项目
 */
@Mapper
public interface SysLogMapper extends BaseMapper<SysLog> {
}
