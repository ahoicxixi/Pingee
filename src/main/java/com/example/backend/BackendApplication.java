package com.example.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Spring Boot 项目启动入口类
 * <p>
 * {@code @SpringBootApplication} 是一个组合注解，等价于：
 * - {@code @Configuration}：标记此类为配置类
 * - {@code @EnableAutoConfiguration}：开启 Spring Boot 自动装配
 * - {@code @ComponentScan}：扫描当前包及其子包下的所有组件
 * </p>
 *
 * @author memo-finance-team
 */
@SpringBootApplication
public class BackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(BackendApplication.class, args);
    }
}
