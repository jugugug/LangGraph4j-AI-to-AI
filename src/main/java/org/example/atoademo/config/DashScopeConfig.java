package org.example.atoademo.config; // 声明这个类所在的包路径

// 导入 LangChain4j 的通义千问（DashScope）聊天语言模型
import dev.langchain4j.model.dashscope.QwenChatModel;
import dev.langchain4j.model.chat.ChatLanguageModel;

// 导入 Spring 的 @Value 注解，用于从配置文件或环境变量读取值
import org.springframework.beans.factory.annotation.Value;

// 导入 Spring 的 @Configuration 注解，表明这是一个配置类
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 通义千问（DashScope）配置类
 * 
 * 这个类用于配置和提供通义千问模型的实例
 * 
 * 使用步骤：
 * 1. 在阿里云控制台获取 API Key：https://dashscope.console.aliyun.com/
 * 2. 配置 API Key，可以通过以下任一方式：
 *    a) 环境变量：设置 DASHSCOPE_API_KEY 环境变量
 *    b) 配置文件：在 application.properties/application.yml 中设置
 *    c) 直接在此处配置（不推荐，因为会把密钥提交到代码仓库）
 */
@Configuration // @Configuration 注解表明这是一个 Spring 配置类
public class DashScopeConfig {

    // 从环境变量或配置文件中读取通义千问的 API Key
    // @Value 注解会尝试从以下位置读取值（优先级从高到低）：
    // 1. 环境变量 DASHSCOPE_API_KEY
    // 2. application.properties/application.yml 中的 dashscope.api-key
    // 3. 默认值（这里默认值是空字符串）
    @Value("${dashscope.api-key:}")
    private String dashScopeApiKey;

    /**
     * 创建通义千问（Qwen）聊天模型 Bean
     * 
     * @Bean 注解表示这个方法返回的对象会被 Spring 容器管理
     * 其他类可以通过 @Autowired 注入这个对象
     * 
     * @return ChatLanguageModel 实例，可以直接调用进行对话
     */
    @Bean
    public ChatLanguageModel qwenChatModel() {
        // 检查 API Key 是否配置
        if (dashScopeApiKey == null || dashScopeApiKey.trim().isEmpty()) {
            // 如果没有配置 API Key，打印警告信息
            System.err.println("⚠️ 警告：通义千问 API Key 未配置！");
            System.err.println("   请设置环境变量 DASHSCOPE_API_KEY，");
            System.err.println("   或者在 application.properties 中配置 dashscope.api-key");
            System.err.println("   获取地址：https://dashscope.console.aliyun.com/");
            // 这里我们仍然返回一个模型实例，但在实际调用时会报错
        }

        // 使用 QwenChatModel.builder() 构建模型实例
        // QwenChatModel 是 LangChain4j 提供的通义千问模型封装
        return QwenChatModel.builder()
                // 设置 API Key，这是必填项
                .apiKey(dashScopeApiKey)
                // 选择模型名称，这里使用 qwen-turbo（速度快、性价比高）
                // 其他可选模型：
                // - qwen-turbo: 速度快，性价比高
                // - qwen-plus: 能力更强，速度稍慢
                // - qwen-max: 能力最强，速度较慢
                // - qwen-long: 长文本支持
                .modelName("glm-5")
                // 构建模型实例
                .build();
    }
}
