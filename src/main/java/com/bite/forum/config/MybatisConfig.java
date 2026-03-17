package com.bite.forum.config;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Configuration;

/**
 * 配置Mybatis的扫描路径
 */
@Configuration
//具体的配置
@MapperScan("com.bite.forum.dao")
public class MybatisConfig {

}
