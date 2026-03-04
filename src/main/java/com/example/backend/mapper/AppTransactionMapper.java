package com.example.backend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.backend.entity.AppTransaction;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 账单 Mapper 接口
 * <p>
 * 继承 {@link BaseMapper} 获得完整单表 CRUD 能力。
 * 此处示例使用 MyBatis 注解方式编写一个月度统计查询，
 * 也可在 XML 文件中实现更复杂的报表 SQL。
 * </p>
 *
 * @author 毕业设计项目
 */
@Mapper
public interface AppTransactionMapper extends BaseMapper<AppTransaction> {

    /**
     * 统计指定用户在某时间段内的支出/收入总额
     *
     * @param userId    用户 ID
     * @param type      账单类型（0=支出，1=收入）
     * @param startTime 统计开始时间
     * @param endTime   统计结束时间
     * @return 该类型账单的金额总和（若无记录则返回 null）
     */
    @Select("SELECT SUM(amount) FROM app_transaction " +
            "WHERE user_id = #{userId} AND type = #{type} " +
            "AND is_deleted = 0 " +
            "AND transaction_time BETWEEN #{startTime} AND #{endTime}")
    BigDecimal sumAmountByUserAndType(@Param("userId") Long userId,
            @Param("type") Integer type,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);
}
