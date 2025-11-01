package com.ruoyi.ruoyiai.ai;

import org.springframework.context.annotation.Configuration;

/**
 * Spring AI 配置类
 * 
 * ⚠️ 重要提示：
 * 此配置需要 Spring Boot 3.x 和 Java 17+ 才能正常工作
 * 当前项目为 Spring Boot 2.5.15 和 Java 8，依赖无法解析
 * 
 * 解决方案：
 * 1. 升级到 Spring Boot 3.x 和 Java 17+（推荐）
 * 2. 暂时注释此配置类，使用 HTTP 方式直接调用阿里云 API
 * 
 * 如果已升级到 Spring Boot 3.x，取消下面的注释即可
 */
// 暂时注释掉，等待升级到 Spring Boot 3.x 后启用
/*
@Configuration
@ConditionalOnClass(name = {
    "com.alibaba.cloud.ai.dashscope.chat.DashScopeChatModel",
    "org.springframework.ai.chat.client.ChatClient"
})
public class CommonConfiguration {
    
    @Bean
    @ConditionalOnMissingBean
    public org.springframework.ai.chat.client.ChatClient chatClient(
            com.alibaba.cloud.ai.dashscope.chat.DashScopeChatModel model) {
        return org.springframework.ai.chat.client.ChatClient
                .builder(model)
                .build();
    }
}
*/

// 临时占位类，避免编译错误
@Configuration
public class CommonConfiguration {
    // 配置已暂时禁用，等待升级到 Spring Boot 3.x
    // 如需使用 AI 聊天功能，请升级项目到 Spring Boot 3.x 和 Java 17+
}
