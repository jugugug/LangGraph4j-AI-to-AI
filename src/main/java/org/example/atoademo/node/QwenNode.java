package org.example.atoademo.node; // 声明这个类所在的包路径

// 导入 LangGraph4j 的 AsyncNodeAction 接口
import org.bsc.langgraph4j.action.AsyncNodeAction;

// 导入我们的自定义状态类
import org.example.atoademo.state.SimpleState;

// 导入 LangChain4j 的 ChatLanguageModel 接口
import dev.langchain4j.model.chat.ChatLanguageModel;

// 导入 Java 标准库
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * 通义千问模型节点 - 在 LangGraph4j 中调用通义千问
 * 
 * 这个节点会：
 * 1. 从状态中读取用户的问题
 * 2. 调用通义千问模型生成回答
 * 3. 将模型的回答更新到状态中
 * 
 * 注意：这个节点实现了 AsyncNodeAction，因为调用 AI 模型是耗时的异步操作
 */
public class QwenNode implements AsyncNodeAction<SimpleState> {

    // 通义千问聊天模型实例，通过构造函数传入
    private final ChatLanguageModel qwenModel;

    // 节点名称，用于标识
    private final String nodeName;

    /**
     * 构造函数
     * 
     * @param qwenModel 通义千问模型实例
     * @param nodeName 节点名称
     */
    public QwenNode(ChatLanguageModel qwenModel, String nodeName) {
        this.qwenModel = qwenModel;
        this.nodeName = nodeName;
    }

    /**
     * 核心方法：执行节点逻辑（异步）
     * 
     * @param state 当前状态，包含用户的问题
     * @return CompletableFuture，包含状态更新（模型回答）
     */
    @Override
    public CompletableFuture<Map<String, Object>> apply(SimpleState state) {
        // 使用 CompletableFuture.supplyAsync() 在独立线程中调用模型
        return CompletableFuture.supplyAsync(() -> {
            // 打印日志
            System.out.println("║ [通义千问] 节点 " + nodeName + " 开始执行...");

            // 从状态中获取用户的问题
            Object inputObj = state.getInput();
            String userQuestion = (inputObj != null) ? inputObj.toString() : "你好，请介绍一下你自己";

            System.out.println("║ [通义千问] 用户问题: " + userQuestion);

            // 调用通义千问模型
            String modelResponse;
            try {
                System.out.println("║ [通义千问] 正在调用模型...");
                // 使用 qwenModel.generate() 方法生成回答
                // 这个方法会阻塞直到模型返回结果
                modelResponse = qwenModel.generate(userQuestion);
                System.out.println("║ [通义千问] 模型响应: " + modelResponse);
            } catch (Exception e) {
                // 如果调用出错，打印错误信息
                System.err.println("║ [通义千问] 调用失败: " + e.getMessage());
                e.printStackTrace();
                modelResponse = "抱歉，模型调用失败。请检查 API Key 是否配置正确。";
            }

            // 返回状态更新
            return Map.of(
                    SimpleState.LAST_NODE_KEY, nodeName, // 记录当前节点
                    SimpleState.PROCESSED_KEY, true, // 标记已处理
                    "ai_response", modelResponse // 存储 AI 回答
            );
        });
    }
}
