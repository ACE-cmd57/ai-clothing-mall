package com.ruoyi.appmall.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/**
 * 商品模块配置类
 * 用于确保Spring Boot能够正确扫描到商品模块的组件
 */
@Configuration
@ComponentScan("com.ruoyi.appmall")
public class MallConfig {

}
