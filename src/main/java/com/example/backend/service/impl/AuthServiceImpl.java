package com.example.backend.service.impl;

import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.backend.dto.AuthDTO;
import com.example.backend.entity.SysUser;
import com.example.backend.mapper.SysUserMapper;
import com.example.backend.service.AuthService;
import com.example.backend.utils.JwtUtil;
import com.example.backend.vo.LoginVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 认证 Service 实现类
 *
 * @author 毕业设计项目
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final SysUserMapper sysUserMapper;
    private final JwtUtil jwtUtil;

    /**
     * 用户注册实现
     * <p>
     * 关键点：使用 BCrypt 对密码进行单向哈希加密。
     * BCrypt 是目前密码存储的行业标准算法，自带随机盐值，每次哈希结果不同，
     * 安全性远高于 MD5 或 SHA。
     * Hutool 的 {@link cn.hutool.crypto.digest.BCrypt} 对 jBCrypt 进行了封装。
     * </p>
     */
    @Override
    @Transactional(rollbackFor = Exception.class) // 发生异常时回滚事务
    public void register(AuthDTO dto) {
        // 步骤 1：检查手机号唯一性（利用 MyBatis-Plus LambdaQueryWrapper 避免硬编码字段名）
        Long count = sysUserMapper.selectCount(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getPhone, dto.getPhone()));
        if (count > 0) {
            // TODO：替换为自定义 BusinessException 并配合全局异常处理器统一处理
            throw new RuntimeException("该手机号已注册，请直接登录");
        }

        // 步骤 2：BCrypt 加密密码（$2a$ 开头的格式化哈希字符串）
        String hashedPassword = BCrypt.hashpw(dto.getPassword(), BCrypt.gensalt());

        // 步骤 3：构建用户实体并持久化
        SysUser user = new SysUser();
        user.setPhone(dto.getPhone());
        user.setPassword(hashedPassword);
        user.setRole(0); // 默认注册为普通用户
        user.setIsDeleted(0);
        sysUserMapper.insert(user);

        // TODO：步骤 4 - 调用 SysLogService 记录"用户注册"操作日志
        log.info("用户注册成功，手机号：{}", dto.getPhone());
    }

    /**
     * 用户登录实现
     * <p>
     * 安全注意：不论是账号不存在还是密码错误，统一返回"账号或密码错误"，
     * 避免攻击者通过错误信息区分账号是否存在（枚举攻击防护）。
     * </p>
     */
    @Override
    public LoginVO login(AuthDTO dto) {
        // 步骤 1：按手机号精确查询用户
        SysUser user = sysUserMapper.selectOne(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getPhone, dto.getPhone()));
        if (user == null) {
            throw new RuntimeException("账号或密码错误");
        }

        // 步骤 2：BCrypt 验证：将前端传入的明文与数据库中的哈希值比对
        boolean passwordMatch = BCrypt.checkpw(dto.getPassword(), user.getPassword());
        if (!passwordMatch) {
            throw new RuntimeException("账号或密码错误");
        }

        // 步骤 3：生成 JWT Token（包含 userId 和 phone 两个 Claim）
        String token = jwtUtil.generateToken(user.getId(), user.getPhone());

        // 步骤 4：组装响应 VO，注意不能包含密码字段
        LoginVO vo = new LoginVO();
        vo.setToken(token);
        vo.setUserId(user.getId());
        vo.setPhone(maskPhone(user.getPhone())); // 手机号脱敏处理
        vo.setNickname(user.getNickname());
        vo.setRole(user.getRole());

        // TODO：步骤 5 - 记录"用户登录"操作日志（含 IP 地址）
        log.info("用户登录成功，用户 ID：{}", user.getId());
        return vo;
    }

    /**
     * 手机号脱敏（138****5678）
     *
     * @param phone 完整手机号
     * @return 中间4位替换为 **** 的脱敏手机号
     */
    private String maskPhone(String phone) {
        if (phone == null || phone.length() < 7)
            return phone;
        return phone.substring(0, 3) + "****" + phone.substring(7);
    }
}
