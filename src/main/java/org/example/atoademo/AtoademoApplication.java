package org.example.atoademo; // 声明这个类所在的包路径

// 导入 LangGraph4j 提供的 StateGraph 类
// StateGraph 是 LangGraph4j 的核心类，用于构建状态图
import org.bsc.langgraph4j.StateGraph;

// 导入我们自定义的状态类
import org.example.atoademo.state.SimpleState;

// 导入我们自定义的所有节点类
import org.example.atoademo.node.SimpleNode;
import org.example.atoademo.node.ValidatorNode;
import org.example.atoademo.node.DataValidatorNode;
import org.example.atoademo.node.DataProcessorNode;
import org.example.atoademo.node.UserDecisionNode;
import org.example.atoademo.node.DataInputNode;
import org.example.atoademo.node.ParallelTaskNode;
import org.example.atoademo.node.SummaryNode;
import org.example.atoademo.node.QwenNode;

// 导入招聘平台相关的类
import org.example.atoademo.recruitment.state.RecruitmentState;
import org.example.atoademo.recruitment.model.Resume;
import org.example.atoademo.recruitment.model.JobPosting;
import org.example.atoademo.recruitment.model.MatchResult;
import org.example.atoademo.recruitment.node.SeekerEvaluateNode;
import org.example.atoademo.recruitment.node.RecruiterScreenNode;
import org.example.atoademo.recruitment.node.AIConversationNode;

// 导入 LangChain4j 的 ChatLanguageModel 接口
import dev.langchain4j.model.chat.ChatLanguageModel;

// 导入 Spring 的 @Autowired 注解，用于自动注入依赖
import org.springframework.beans.factory.annotation.Autowired;

// 导入 Spring Boot 的 CommandLineRunner 接口
// CommandLineRunner 表示应用启动后会自动执行这个类的 run() 方法
import org.springframework.boot.CommandLineRunner;

// 导入 Spring Boot 的 SpringApplication 类
// SpringApplication 用于启动 Spring Boot 应用
import org.springframework.boot.SpringApplication;

// 导入 Spring Boot 的 @SpringBootApplication 注解
// 这是 Spring Boot 应用的核心注解
import org.springframework.boot.autoconfigure.SpringBootApplication;

// 导入 Spring 的 @Bean 注解
// @Bean 注解表示这个方法会返回一个 Bean 对象，由 Spring 容器管理
import org.springframework.context.annotation.Bean;

// 导入 Java 标准库的 Map 接口
import java.util.Map;
import java.util.HashMap;
import java.util.List;
import java.util.ArrayList;

// 导入 Java 标准库的 CompletableFuture 类
// CompletableFuture 用于异步编程
import java.util.concurrent.CompletableFuture;

// 静态导入 LangGraph4j 的常量和工具方法
// 静态导入后可以直接使用 END、START、node_async，不需要加类名前缀
import static org.bsc.langgraph4j.StateGraph.END;
import static org.bsc.langgraph4j.StateGraph.START;
import static org.bsc.langgraph4j.action.AsyncNodeAction.node_async;

/**
 * LangGraph4j 入门示例 - 主应用类
 * 
 * 这个类是整个应用的入口
 * 它会启动 Spring Boot 应用，并执行我们定义的三个 LangGraph4j 示例
 * 
 * LangGraph4j 是一个用于构建有状态工作流的 Java 库
 * 核心概念：
 * 1. State（状态）：节点之间共享的数据容器（相当于"背包"）
 * 2. Node（节点）：执行具体任务的处理单元（相当于"处理站"）
 * 3. Edge（边）：定义节点之间的连接关系（相当于"路径"）
 * 4. StateGraph（状态图）：将节点和边组织起来的容器
 */
@SpringBootApplication // 这个注解标记这是一个 Spring Boot 应用
public class AtoademoApplication {

    // 自动注入通义千问聊天模型
    // @Autowired 注解会让 Spring 容器自动找到 DashScopeConfig 中配置的 qwenChatModel Bean
    // 然后把它赋值给这个字段
    @Autowired
    private ChatLanguageModel qwenModel;

    /**
     * main 方法 - Java 程序的入口点
     * 
     * @param args 命令行参数
     */
    public static void main(String[] args) {
        // 启动 Spring Boot 应用
        // SpringApplication.run() 接受两个参数：
        // 1. 应用类（AtoademoApplication.class）
        // 2. 命令行参数（args）
        SpringApplication.run(AtoademoApplication.class, args);
    }

    /**
     * 定义 CommandLineRunner Bean
     * 
     * @Bean 注解表示这个方法返回的对象会被 Spring 容器管理
     * CommandLineRunner 接口的 run() 方法会在应用启动后自动执行
     * 
     * @return 返回一个 CommandLineRunner 对象
     */
    @Bean
    public CommandLineRunner runGraph() {
        // 返回一个匿名的 CommandLineRunner 实现
        // 这是 Java 8 的 lambda 表达式语法
        return args -> {
            // 打印欢迎信息
            /*System.out.println("\n══════════════════════════════════════════════════════");
            System.out.println("           LangGraph4j 入门学习示例");
            System.out.println("══════════════════════════════════════════════════════\n");
            
            // 运行第一个示例：简单顺序流程
            System.out.println("【示例1】简单顺序流程");
            System.out.println("──────────────────────────────────────────────────────");
            runSimpleGraph();
            
            // 运行第二个示例：条件分支流程
            System.out.println("\n【示例2】条件分支流程");
            System.out.println("──────────────────────────────────────────────────────");
            runConditionalGraph();
            
            // 运行第三个示例：循环与重试机制
            System.out.println("\n【示例3】循环与重试机制");
            System.out.println("──────────────────────────────────────────────────────");
            runLoopRetryGraph();
            
            // 运行第四个示例：并行执行机制
            System.out.println("\n【示例4】并行执行机制");
            System.out.println("──────────────────────────────────────────────────────");
            runParallelGraph();
            
            // 运行第五个示例：通义千问 AI 模型集成
            System.out.println("\n【示例5】通义千问 AI 模型集成");
            System.out.println("──────────────────────────────────────────────────────");
            runQwenGraph();*/
            
            // 运行第六个示例：AI-to-AI 招聘平台
            System.out.println("\n【示例6】AI-to-AI 招聘平台");
            System.out.println("──────────────────────────────────────────────────────");
            runRecruitmentGraph();
            
            // 打印结束信息
            System.out.println("\n══════════════════════════════════════════════════════");
            System.out.println("                   示例执行完成");
            System.out.println("══════════════════════════════════════════════════════");
        };
    }

    /**
     * 示例1：简单顺序流程
     * 
     * 流程图：START → start → process → end → END
     * 
     * 特点：线性执行，没有分支，从起点到终点一路执行
     */
    private void runSimpleGraph() {
        // 使用 try-catch 捕获可能的异常
        // 因为 LangGraph4j 的一些方法会抛出异常
        try {
            // ==================== 步骤1：创建状态图 ====================
            // new StateGraph<SimpleState>(...) 创建一个状态图
            // <SimpleState> 是泛型参数，表示这个状态图处理的状态类型是 SimpleState
            // (...) 中的是状态工厂函数，告诉状态图如何创建状态对象
            var stateGraph = new StateGraph<SimpleState>(
                // 这是一个 lambda 表达式，表示状态工厂函数
                // initData -> new SimpleState(initData)
                // 意思是：接受一个参数 initData，然后用它来创建 SimpleState 对象
                initData -> new SimpleState(initData)
            )
            // 添加节点：addNode(节点名称, 节点动作)
            // node_async() 是 LangGraph4j 提供的工具方法
            // 它把同步的 NodeAction 包装成异步的 AsyncNodeAction
            .addNode("start", node_async(new SimpleNode("Start")))
            .addNode("process", node_async(new SimpleNode("Process")))
            .addNode("end", node_async(new SimpleNode("End")))
            
            // 添加边：addEdge(起点, 终点)
            // START 是 LangGraph4j 提供的常量，表示状态图的入口
            .addEdge(START, "start") // 从入口到 start 节点
            .addEdge("start", "process") // 从 start 到 process
            .addEdge("process", "end") // 从 process 到 end
            .addEdge("end", END); // 从 end 到出口（END 是常量）

            // ==================== 步骤2：编译状态图 ====================
            // compile() 方法把状态图编译成可执行的应用
            var app = stateGraph.compile();

            // ==================== 步骤3：准备初始数据 ====================
            // Map.of() 创建一个不可变的 Map，作为初始状态数据
            Map<String, Object> initialData = Map.of(
                SimpleState.INPUT_KEY, "Hello LangGraph4j" // 设置输入数据
            );

            // ==================== 步骤4：执行并获取结果 ====================
            // app.invoke(initialData) 执行状态图，传入初始数据
            // 它返回一个 CompletableFuture<SimpleState>
            // .get() 等待执行完成，并获取最终的状态对象
            var result = app.invoke(initialData).get();

            // ==================== 步骤5：打印结果 ====================
            System.out.println("\n执行结果:");
            System.out.println("├─ 输入数据: " + result.getInput());
            System.out.println("├─ 最后执行的节点: " + result.getLastNode());
            System.out.println("└─ 处理状态: " + (result.getProcessed() ? "已处理 ✓" : "未处理 ✗"));

        } catch (Exception e) {
            // 捕获并打印异常
            System.err.println("执行简单流程时出错: " + e.getMessage());
            e.printStackTrace(); // 打印完整的异常堆栈信息
        }
    }

    /**
     * 示例2：条件分支流程
     * 
     * 流程图：
     * START → validator ─┬──→ success → END
     *                    └──→ failure → END
     * 
     * 特点：根据验证结果决定走哪条路径
     */
    private void runConditionalGraph() {
        try {
            // ==================== 步骤1：创建状态图（带条件分支）====================
            var stateGraph = new StateGraph<SimpleState>(initData -> new SimpleState(initData))
            // 添加节点
            .addNode("validator", node_async(new ValidatorNode()))
            .addNode("success", node_async(new SimpleNode("Success")))
            .addNode("failure", node_async(new SimpleNode("Failure")))
            
            // 添加固定边：从入口到 validator
            .addEdge(START, "validator")
            
            // 添加条件边：addConditionalEdges(源节点, 条件函数, 标签映射)
            .addConditionalEdges(
                "validator", // 源节点：从 validator 出发
                // 条件函数：这是一个 lambda 表达式
                // 它接受当前状态，返回一个 CompletableFuture<String>
                // 返回的字符串是标签，用于在标签映射中查找目标节点
                state -> {
                    // 从状态中获取验证结果
                    Boolean valid = (Boolean) state.get(SimpleState.VALID_KEY);
                    // 返回 CompletableFuture.completedFuture(...)
                    // 这里根据验证结果返回不同的标签
                    return CompletableFuture.completedFuture(
                        valid != null && valid ? "success" : "failure"
                    );
                },
                // 标签映射：Map.of(标签, 目标节点)
                // 这里把 "success" 标签映射到 "success" 节点
                // 把 "failure" 标签映射到 "failure" 节点
                Map.of("success", "success", "failure", "failure")
            )
            
            // 添加固定边：从 success 和 failure 到出口
            .addEdge("success", END)
            .addEdge("failure", END);

            // ==================== 步骤2：编译 ====================
            var app = stateGraph.compile();
            
            // ==================== 步骤3：测试有效输入 ====================
            System.out.println("\n[测试1] 有效输入");
            System.out.println("────────────────");
            Map<String, Object> validInput = Map.of(SimpleState.INPUT_KEY, "有效输入内容");
            var result1 = app.invoke(validInput).get();
            System.out.println("├─ 输入: '" + result1.getInput() + "'");
            System.out.println("├─ 验证结果: " + result1.get(SimpleState.VALID_KEY));
            System.out.println("└─ 最后节点: " + result1.getLastNode());

            // ==================== 步骤4：测试无效输入 ====================
            System.out.println("\n[测试2] 无效输入");
            System.out.println("────────────────");
            Map<String, Object> invalidInput = Map.of(SimpleState.INPUT_KEY, ""); // 空字符串
            var result2 = app.invoke(invalidInput).get();
            System.out.println("├─ 输入: '" + result2.getInput() + "' (空字符串)");
            System.out.println("├─ 验证结果: " + result2.get(SimpleState.VALID_KEY));
            System.out.println("└─ 最后节点: " + result2.getLastNode());

        } catch (Exception e) {
            System.err.println("执行条件分支流程时出错: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 示例3：循环与重试机制
     * 
     * 流程图：
     * START → dataValidator ─┬──→ dataProcessor → END
     *                        │
     *                        └──→ userDecision ─┬──→ dataInput → dataValidator
     *                                          └──→ END
     * 
     * 特点：支持循环重试，直到数据有效或达到最大重试次数
     */
    private void runLoopRetryGraph() {
        try {
            System.out.println("\n构建流程: START → [验证] ─┬──(成功)→ [处理] → END");
            System.out.println("                        │");
            System.out.println("                        └──(失败)→ [用户决策] ─┬──(是)→ [输入新数据] → [验证]");
            System.out.println("                                          │");
            System.out.println("                                          └──(否)→ END");
            System.out.println("──────────────────────────────────────────────────────");
            
            // ==================== 步骤1：创建状态图（带循环）====================
            var stateGraph = new StateGraph<SimpleState>(initData -> new SimpleState(initData))
            // 添加节点
            .addNode("dataValidator", node_async(new DataValidatorNode()))
            .addNode("dataProcessor", node_async(new DataProcessorNode()))
            .addNode("userDecision", node_async(new UserDecisionNode()))
            .addNode("dataInput", node_async(new DataInputNode()))
            
            // 从入口到验证节点
            .addEdge(START, "dataValidator")
            
            // 添加条件边1：验证成功 → 处理，验证失败 → 用户决策
            .addConditionalEdges(
                "dataValidator", // 源节点
                state -> { // 条件函数
                    Boolean valid = (Boolean) state.get(SimpleState.VALID_KEY);
                    return CompletableFuture.completedFuture(
                        valid != null && valid ? "process" : "decide"
                    );
                },
                Map.of("process", "dataProcessor", "decide", "userDecision") // 标签映射
            )
            
            // 处理完成 → 出口
            .addEdge("dataProcessor", END)
            
            // 添加条件边2：用户决策后选择是否重试
            .addConditionalEdges(
                "userDecision", // 源节点
                state -> { // 条件函数
                    String userChoice = (String) state.get(SimpleState.USER_CHOICE_KEY);
                    return CompletableFuture.completedFuture(
                        "yes".equals(userChoice) ? "retry" : "exit"
                    );
                },
                Map.of("retry", "dataInput", "exit", END) // 标签映射
            )
            
            // 用户选择重试 → 输入新数据 → 回到验证节点
            // 这就形成了一个循环！
            .addEdge("dataInput", "dataValidator");

            // ==================== 步骤2：编译 ====================
            var app = stateGraph.compile();

            // ==================== 步骤3：测试循环重试 ====================
            System.out.println("\n[测试] 数据处理流程（可能会循环重试）");
            System.out.println("────────────────────────────────────────");
            Map<String, Object> initialInput = Map.of(
                SimpleState.INPUT_KEY, "hi", // 先输入一个太短的无效数据（只有2个字符）
                SimpleState.RETRY_COUNT_KEY, 0 // 初始重试次数为0
            );
            
            // 执行状态图
            var result = app.invoke(initialInput).get();
            
            // ==================== 步骤4：打印结果 ====================
            System.out.println("\n────────────────────────────────────────");
            System.out.println("最终执行结果:");
            System.out.println("├─ 初始输入: 'short' (无效)");
            System.out.println("├─ 最终输入: '" + result.getInput() + "'");
            System.out.println("├─ 最后执行的节点: " + result.getLastNode());
            System.out.println("├─ 验证结果: " + (result.getValid() ? "通过" : "失败"));
            System.out.println("├─ 处理状态: " + (result.getProcessed() ? "已处理" : "未处理"));
            System.out.println("├─ 重试次数: " + result.getRetryCount());
            // 如果有处理后的数据，也打印出来
            if (result.getProcessed() && result.get("processedData") != null) {
                System.out.println("└─ 处理后的数据: " + result.get("processedData"));
            }

        } catch (Exception e) {
            System.err.println("执行循环重试流程时出错: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 示例4：并行执行机制
     * 
     * 流程图：
     * START → [开始] ─┬──→ [任务A] ──┐
     *                  ├──→ [任务B] ──┼──→ [汇总] → END
     *                  └──→ [任务C] ──┘
     * 
     * 特点：
     * 1. 任务A、任务B、任务C并行执行，互不等待
     * 2. 所有任务完成后，才会执行汇总节点
     * 3. 通过时间戳可以看到任务是并行执行的
     * 
     * 在 LangGraph4j 中实现并行的方法：
     * 从同一个节点出发，添加多条边指向不同的节点
     * 这些目标节点会并行执行
     * 然后在所有节点后添加边指向同一个汇总节点
     * 汇总节点会等待所有并行节点完成后才执行
     */
    private void runParallelGraph() {
        try {
            System.out.println("\n构建流程: START → [开始] ─┬──→ [任务A] ──┐");
            System.out.println("                           ├──→ [任务B] ──┼──→ [汇总] → END");
            System.out.println("                           └──→ [任务C] ──┘");
            System.out.println("──────────────────────────────────────────────────────");
            System.out.println("\n提示: 注意查看任务开始和结束的时间戳，");
            System.out.println("      可以看到三个任务是并行执行的！");
            System.out.println("      总时间应该接近最长任务的时间，而不是三个任务时间的总和！");
            
            // ==================== 步骤1：创建状态图（带并行执行）====================
            var stateGraph = new StateGraph<SimpleState>(
                // 状态工厂函数
                initData -> new SimpleState(initData)
            )
            // 添加节点
            // 开始节点：只是打印一个开始消息
            // 这里使用 node_async() 包装，因为 SimpleNode 实现的是 NodeAction（同步接口）
            .addNode("start", node_async(new SimpleNode("并行任务开始")))
            // 任务A：休眠 1500ms（1.5秒）
            // ParallelTaskNode 已经直接实现了 AsyncNodeAction 接口
            // 所以不需要 node_async() 包装！直接传给 addNode() 即可
            // 这就是它能真正并行执行的关键！
            .addNode("taskA", new ParallelTaskNode(
                "任务A", // 任务名称
                1500, // 执行时间：1.5秒
                SimpleState.TASK_A_RESULT_KEY // 结果存储的键
            ))
            // 任务B：休眠 2000ms（2秒）- 最长的任务
            // 同样直接使用，不需要 node_async() 包装
            .addNode("taskB", new ParallelTaskNode(
                "任务B", // 任务名称
                2000, // 执行时间：2秒
                SimpleState.TASK_B_RESULT_KEY // 结果存储的键
            ))
            // 任务C：休眠 1200ms（1.2秒）- 最短的任务
            // 同样直接使用，不需要 node_async() 包装
            .addNode("taskC", new ParallelTaskNode(
                "任务C", // 任务名称
                1200, // 执行时间：1.2秒
                SimpleState.TASK_C_RESULT_KEY // 结果存储的键
            ))
            // 汇总节点：等待所有任务完成后汇总结果
            // SummaryNode 实现的是 NodeAction（同步接口），所以需要 node_async() 包装
            .addNode("summary", node_async(new SummaryNode()))
            
            // 添加边：从入口到开始节点
            .addEdge(START, "start")
            
            // 关键！添加多条边从开始节点到各个任务节点
            // 这三个任务会并行执行！
            .addEdge("start", "taskA") // 从开始到任务A
            .addEdge("start", "taskB") // 从开始到任务B
            .addEdge("start", "taskC") // 从开始到任务C
            
            // 关键！添加多条边从各个任务节点到汇总节点
            // 汇总节点会等待所有任务完成后才执行！
            .addEdge("taskA", "summary") // 从任务A到汇总
            .addEdge("taskB", "summary") // 从任务B到汇总
            .addEdge("taskC", "summary") // 从任务C到汇总
            
            // 从汇总节点到出口
            .addEdge("summary", END);

            // ==================== 步骤2：编译 ====================
            var app = stateGraph.compile();

            // ==================== 步骤3：测试并行执行 ====================
            System.out.println("\n[测试] 并行任务执行（注意观察时间戳）");
            System.out.println("────────────────────────────────────────");
            // 记录整个流程开始的时间
            long overallStartTime = System.currentTimeMillis();
            System.out.println("║ [流程] 开始时间: " + overallStartTime + "ms");
            
            // 准备初始数据
            Map<String, Object> initialInput = Map.of(
                SimpleState.INPUT_KEY, "并行测试数据"
            );
            
            // 执行状态图
            var result = app.invoke(initialInput).get();
            
            // 记录整个流程结束的时间
            long overallEndTime = System.currentTimeMillis();
            System.out.println("║ [流程] 结束时间: " + overallEndTime + "ms");
            
            // 计算整个流程耗时
            long overallTime = overallEndTime - overallStartTime;
            
            // ==================== 步骤4：打印结果 ====================
            System.out.println("\n────────────────────────────────────────");
            System.out.println("最终执行结果:");
            System.out.println("├─ 输入数据: " + result.getInput());
            System.out.println("├─ 最后执行的节点: " + result.getLastNode());
            System.out.println("├─ 处理状态: " + (result.getProcessed() ? "已处理 ✓" : "未处理 ✗"));
            System.out.println("├─ 流程总耗时: " + overallTime + "ms");
            System.out.println("│   （注意：总耗时应该接近最长任务的2000ms，而不是1500+2000+1200=4700ms）");
            System.out.println("├─ 任务A结果: " + result.getTaskAResult());
            System.out.println("├─ 任务B结果: " + result.getTaskBResult());
            System.out.println("├─ 任务C结果: " + result.getTaskCResult());
            System.out.println("└─ 汇总结果:\n" + result.getSummaryResult());

        } catch (Exception e) {
            System.err.println("执行并行流程时出错: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 示例5：通义千问 AI 模型集成
     * 
     * 流程图：START → [通义千问] → END
     * 
     * 这是一个完整的示例，展示了如何在 LangGraph4j 中集成通义千问 AI 模型：
     * 1. 用户输入问题（通过状态传递）
     * 2. 通义千问模型处理这个问题
     * 3. 返回 AI 的回答
     * 
     * 使用前需要配置 API Key！
     * 配置方式：
     * - 方式1：设置环境变量 DASHSCOPE_API_KEY
     * - 方式2：在 application.properties 中配置 dashscope.api-key
     * 获取 API Key：https://dashscope.console.aliyun.com/
     */
    private void runQwenGraph() {
        try {
            System.out.println("\n构建流程：START → [通义千问] → END");
            System.out.println("──────────────────────────────────────────────────────");
            System.out.println("\n提示：请确保已经配置了通义千问的 API Key！");
            System.out.println("获取地址：https://dashscope.console.aliyun.com/");
            
            // ==================== 步骤1：创建状态图 ====================
            var stateGraph = new StateGraph<SimpleState>(
                // 状态工厂函数
                initData -> new SimpleState(initData)
            )
            // 添加节点：通义千问模型节点
            // QwenNode 已经直接实现了 AsyncNodeAction，所以不需要 node_async() 包装
            .addNode("qwen_agent", new QwenNode(qwenModel, "通义千问"))
            // 添加边
            .addEdge(START, "qwen_agent") // 从入口到通义千问节点
            .addEdge("qwen_agent", END); // 从通义千问节点到出口

            // ==================== 步骤2：编译 ====================
            var app = stateGraph.compile();

            // ==================== 步骤3：测试 AI 模型 ====================
            System.out.println("\n[测试] 通义千问 AI 模型");
            System.out.println("────────────────────────────────────────");
            
            // 准备初始数据（用户的问题）
            String userQuestion = "请用一句话介绍一下你自己";
            Map<String, Object> initialInput = Map.of(
                SimpleState.INPUT_KEY, userQuestion
            );
            
            System.out.println("║ 用户问题: " + userQuestion);
            
            // 执行状态图
            var result = app.invoke(initialInput).get();
            
            // ==================== 步骤4：打印结果 ====================
            System.out.println("\n────────────────────────────────────────");
            System.out.println("最终执行结果：");
            System.out.println("├─ 用户问题: " + result.getInput());
            System.out.println("├─ 最后执行的节点: " + result.getLastNode());
            System.out.println("├─ 处理状态: " + (result.getProcessed() ? "已处理 ✓" : "未处理 ✗"));
            
            // 获取并打印 AI 回答
            Object aiResponse = result.get("ai_response");
            if (aiResponse != null) {
                System.out.println("└─ AI 回答:\n" + aiResponse);
            } else {
                System.out.println("└─ AI 回答: 无");
            }

        } catch (Exception e) {
            System.err.println("执行通义千问流程时出错: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 示例6：AI-to-AI 招聘平台
     * 
     * 流程图：
     * START → [求职者AI评估] ─┬──(投递)──→ [招聘者AI筛选] ─┬──(通过)──→ [AI对话] → END
     *                        │                            │
     *                        └──(不投递)──→ END           └──(未通过)──→ END
     * 
     * 完整流程：
     * 1. 算法推送岗位给求职者AI
     * 2. 求职者AI自行评估匹配度，决定是否投递
     * 3. 如果投递，招聘者AI筛选简历，决定是否通过初筛
     * 4. 如果通过初筛，双方AI进行深度对话
     * 5. 生成最终匹配结果
     */
    private void runRecruitmentGraph() {
        try {
            System.out.println("\n╔══════════════════════════════════════════════════╗");
            System.out.println("║          AI-to-AI 招聘平台 Demo                  ║");
            System.out.println("╚══════════════════════════════════════════════════╝");
            
            // ==================== 步骤1：准备模拟数据 ====================
            System.out.println("\n─── 准备模拟数据 ───");
            
            // 创建求职者简历
            Resume resume = new Resume(
                "马云",                        // 姓名
                28,                             // 年龄
                "本科",                         // 学历
                "武汉大学",                     // 毕业院校
                5,                              // 工作年限
                "Java, Spring Boot, 微服务, MySQL, Redis, Docker", // 技能
                "在阿里巴巴担任后端开发5年，负责淘宝天猫订单系统微服务架构设计和开发", // 工作经历
                "25K-35K",                      // 期望薪资
                "Java后端开发",                  // 期望岗位
                "擅长微服务架构设计，有高并发系统开发经验" // 自我评价
            );
            System.out.println("║ 求职者: " + resume.getName() + " - " + resume.getExpectedPosition());
            
            // 创建推荐岗位列表
            List<JobPosting> recommendedJobs = new ArrayList<>();
            
            // 岗位1：高度匹配的岗位
            recommendedJobs.add(new JobPosting(
                "高级Java开发工程师",           // 岗位名称
                "星云科技有限公司",             // 公司名称
                "500-1000人",                  // 公司规模
                "杭州",                         // 工作地点
                "25K-40K",                      // 薪资范围
                "本科及以上",                   // 学历要求
                "3年以上",                      // 经验要求
                "Java, Spring Boot, 微服务, MySQL", // 技能要求
                "负责公司核心业务系统的架构设计和开发", // 岗位职责
                "有高并发经验优先"              // 加分项
            ));
            
            // 岗位2：部分匹配的岗位
            recommendedJobs.add(new JobPosting(
                "后端开发工程师",               // 岗位名称
                "美团",                 // 公司名称
                "10000以上人",                   // 公司规模
                "北京",                         // 工作地点
                "20K-35K",                      // 薪资范围
                "硕士及以上",                   // 学历要求
                "2年以上",                      // 经验要求
                "Java, Spring Boot, 微服务, MySQL",       // 技能要求
                "负责公司核心业务系统的架构设计和开发",    // 岗位职责
                "学历优先，卡c9本科"               // 加分项
            ));
            
            // 打印推荐岗位
            for (int i = 0; i < recommendedJobs.size(); i++) {
                JobPosting job = recommendedJobs.get(i);
                System.out.println("║ 推荐岗位" + (i + 1) + ": " + job.getTitle() + " @ " + job.getCompanyName());
            }

            // ==================== 步骤2：对每个岗位执行匹配流程 ====================
            for (int i = 0; i < recommendedJobs.size(); i++) {
                JobPosting currentJob = recommendedJobs.get(i);
                
                System.out.println("\n════════════════════════════════════════════════════");
                System.out.println("【匹配流程 " + (i + 1) + "/" + recommendedJobs.size() + "】");
                System.out.println("岗位: " + currentJob.getTitle() + " @ " + currentJob.getCompanyName());
                System.out.println("════════════════════════════════════════════════════");
                
                // 创建单次匹配的状态图
                var stateGraph = new StateGraph<RecruitmentState>(
                    initData -> new RecruitmentState(initData)
                )
                // 添加节点
                .addNode("seekerEvaluate", new SeekerEvaluateNode(qwenModel))
                .addNode("recruiterScreen", new RecruiterScreenNode(qwenModel))
                .addNode("aiConversation", new AIConversationNode(qwenModel))
                
                // 从入口到求职者AI评估
                .addEdge(START, "seekerEvaluate")
                
                // 条件边：求职者AI决定是否投递
                .addConditionalEdges(
                    "seekerEvaluate",
                    state -> {
                        boolean willApply = state.isSeekerWillApply();
                        return CompletableFuture.completedFuture(
                            willApply ? "apply" : "skip"
                        );
                    },
                    Map.of("apply", "recruiterScreen", "skip", END)
                )
                
                // 条件边：招聘者AI决定是否通过初筛
                .addConditionalEdges(
                    "recruiterScreen",
                    state -> {
                        boolean shortlisted = state.isRecruiterShortlisted();
                        return CompletableFuture.completedFuture(
                            shortlisted ? "pass" : "reject"
                        );
                    },
                    Map.of("pass", "aiConversation", "reject", END)
                )
                
                // AI对话完成后到出口
                .addEdge("aiConversation", END);

                // 编译状态图
                var app = stateGraph.compile();

                // 准备初始数据
                Map<String, Object> initialInput = new HashMap<>();
                initialInput.put(RecruitmentState.RESUME_KEY, resume);
                initialInput.put(RecruitmentState.RECOMMENDED_JOBS_KEY, recommendedJobs);
                initialInput.put(RecruitmentState.CURRENT_JOB_INDEX_KEY, i);
                initialInput.put(RecruitmentState.CURRENT_PHASE_KEY, "INIT");

                // 执行状态图
                var result = app.invoke(initialInput).get();

                // 打印匹配结果
                System.out.println("\n─── 匹配结果 ───");
                MatchResult matchResult = result.getMatchResult();
                if (matchResult != null) {
                    System.out.println(matchResult.toReport());
                } else {
                    // 如果没有匹配结果（说明在某个环节被拒绝了）
                    System.out.println("║ 匹配状态: " + result.getCurrentPhase());
                    if (!result.isSeekerWillApply()) {
                        System.out.println("║ 结果: 求职者AI决定不投递此岗位");
                        System.out.println("║ 理由: " + result.getSeekerReason());
                    } else if (!result.isRecruiterShortlisted()) {
                        System.out.println("║ 结果: 招聘者AI初筛未通过");
                        System.out.println("║ 理由: " + result.getRecruiterReason());
                    }
                }
            }

        } catch (Exception e) {
            System.err.println("执行招聘平台流程时出错: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
