package com.example.backend.service;

import com.example.backend.dto.AuthDTO;
import com.example.backend.vo.LoginVO;

/**
 * 认证 Service 接口
 * <p>
 * 定义用户注册和登录的核心业务逻辑契约。
 * Service 层负责处理业务规则（如密码加密、重复校验），
 * 通过调用 Mapper 层完成数据库操作。
 * </p>
 *
 * @author 毕业设计项目
 */
public interface AuthService {

    /**
     * 用户注册
     * <p>
     * 业务步骤：
     * <ol>
     * <li>校验手机号是否已注册</li>
     * <li>使用 BCrypt 加密明文密码</li>
     * <li>持久化用户信息到 sys_user 表</li>
     * <li>记录操作日志</li>
     * </ol>
     * </p>
     *
     * @param dto 包含手机号和明文密码的注册请求体
     * @throws com.example.backend.common.BusinessException 手机号已注册时抛出业务异常
     */
    void register(AuthDTO dto);

    /**
     * 用户登录
     * <p>
     * 业务步骤：
     * <ol>
     * <li>按手机号查询用户，检查是否存在</li>
     * <li>用 BCrypt 校验明文密码与数据库哈希是否匹配</li>
     * <li>生成 JWT Token</li>
     * <li>组装并返回 LoginVO（含 token、用户基本信息）</li>
     * <li>记录操作日志</li>
     * </ol>
     * </p>
     *
     * @param dto 包含手机号和明文密码的登录请求体
     * @return 包含 JWT Token 和用户信息的登录响应 VO
     * @throws com.example.backend.common.BusinessException 账号不存在或密码错误时抛出
     */
    LoginVO login(AuthDTO dto);
}
