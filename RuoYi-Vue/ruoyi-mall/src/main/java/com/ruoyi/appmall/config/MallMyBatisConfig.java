package com.ruoyi.appmall.config;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Configuration;

/**
 * MyBatis配置类
 * 用于扫描Mapper接口
 */
@Configuration
@MapperScan("com.ruoyi.appmall.mapper")
public class MallMyBatisConfig {

}
