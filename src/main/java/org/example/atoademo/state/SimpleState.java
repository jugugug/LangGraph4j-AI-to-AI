package org.example.atoademo.state; // 声明这个类所在的包路径

// 导入 LangGraph4j 提供的 AgentState 基类
// AgentState 是 LangGraph4j 中所有状态类的基础，提供了数据存储和访问的能力
import org.bsc.langgraph4j.state.AgentState;

// 导入 Java 标准库的 Map 接口
// Map 用于存储键值对数据，类似于 Python 中的字典
import java.util.Map;

/**
 * 自定义状态类 - 相当于工作流中的"背包"
 * 用于在各个节点之间传递共享数据
 * 
 * 这个类继承自 LangGraph4j 的 AgentState
 * AgentState 内部维护了一个 Map<String, Object> 来存储数据
 */
public class SimpleState extends AgentState {
    
    // 定义状态中各个数据项的键（Key）
    // 使用常量可以避免拼写错误，也方便统一管理
    public static final String INPUT_KEY = "input"; // 存储用户输入数据的键
    public static final String LAST_NODE_KEY = "lastNode"; // 存储最后执行的节点名称的键
    public static final String PROCESSED_KEY = "processed"; // 标记数据是否已处理的键
    public static final String VALID_KEY = "valid"; // 存储验证结果的键
    public static final String RETRY_COUNT_KEY = "retryCount"; // 存储重试次数的键
    public static final String USER_CHOICE_KEY = "userChoice"; // 存储用户选择的键
    public static final String ERROR_MESSAGE_KEY = "errorMessage"; // 存储错误信息的键
    public static final String TASK_A_RESULT_KEY = "taskAResult"; // 存储任务A结果的键
    public static final String TASK_B_RESULT_KEY = "taskBResult"; // 存储任务B结果的键
    public static final String TASK_C_RESULT_KEY = "taskCResult"; // 存储任务C结果的键
    public static final String SUMMARY_RESULT_KEY = "summaryResult"; // 存储汇总结果的键

    /**
     * 构造函数 - 创建状态时可以传入初始数据
     * 
     * @param initData 初始数据，是一个 Map<String, Object>
     *                 这个参数会传递给父类 AgentState 的构造函数
     */
    public SimpleState(Map<String, Object> initData) {
        // 调用父类 AgentState 的构造函数
        // super 关键字表示调用父类的成员
        // 这里把传入的初始数据传递给父类，让父类来存储
        super(initData);
    }

    /**
     * 获取输入数据
     * 
     * @return 返回状态中存储的输入数据
     *         如果状态中没有 INPUT_KEY 对应的数据，则返回 null
     */
    public Object getInput() {
        // value() 是父类 AgentState 提供的方法
        // 它接受一个键（Key），返回一个 Optional<Object>
        // orElse(null) 表示如果 Optional 为空，则返回 null
        return value(INPUT_KEY).orElse(null);
    }

    /**
     * 获取最后执行的节点名称
     * 
     * @return 返回最后执行的节点名称
     *         如果状态中没有这个数据，则返回 null
     */
    @SuppressWarnings("unchecked") // 这个注解告诉编译器忽略类型转换的警告
    public String getLastNode() {
        // 从状态中获取 LAST_NODE_KEY 对应的值
        // 因为父类存储的是 Object 类型，所以需要强制类型转换为 String
        return (String) value(LAST_NODE_KEY).orElse(null);
    }

    /**
     * 获取处理状态
     * 
     * @return 返回 true 表示已处理，false 表示未处理
     *         如果状态中没有这个数据，默认返回 false
     */
    @SuppressWarnings("unchecked") // 忽略类型转换警告
    public Boolean getProcessed() {
        // 从状态中获取 PROCESSED_KEY 对应的值
        // 强制类型转换为 Boolean
        // 如果没有这个数据，orElse(false) 会返回默认值 false
        return (Boolean) value(PROCESSED_KEY).orElse(false);
    }

    /**
     * 获取验证结果
     * 
     * @return 返回 true 表示验证通过，false 表示验证失败
     *         如果状态中没有这个数据，默认返回 false
     */
    @SuppressWarnings("unchecked")
    public Boolean getValid() {
        return (Boolean) value(VALID_KEY).orElse(false);
    }

    /**
     * 获取重试次数
     * 
     * @return 返回已经重试的次数
     *         如果状态中没有这个数据，默认返回 0
     */
    @SuppressWarnings("unchecked")
    public Integer getRetryCount() {
        return (Integer) value(RETRY_COUNT_KEY).orElse(0);
    }

    /**
     * 获取用户选择
     * 
     * @return 返回用户选择的字符串（"yes" 或 "no"）
     *         如果状态中没有这个数据，默认返回 "no"
     */
    @SuppressWarnings("unchecked")
    public String getUserChoice() {
        return (String) value(USER_CHOICE_KEY).orElse("no");
    }

    /**
     * 获取错误信息
     * 
     * @return 返回错误信息的字符串
     *         如果状态中没有这个数据，返回 null
     */
    @SuppressWarnings("unchecked")
    public String getErrorMessage() {
        return (String) value(ERROR_MESSAGE_KEY).orElse(null);
    }

    /**
     * 获取任务A的结果
     * 
     * @return 返回任务A的结果字符串
     *         如果状态中没有这个数据，返回 null
     */
    @SuppressWarnings("unchecked")
    public String getTaskAResult() {
        return (String) value(TASK_A_RESULT_KEY).orElse(null);
    }

    /**
     * 获取任务B的结果
     * 
     * @return 返回任务B的结果字符串
     *         如果状态中没有这个数据，返回 null
     */
    @SuppressWarnings("unchecked")
    public String getTaskBResult() {
        return (String) value(TASK_B_RESULT_KEY).orElse(null);
    }

    /**
     * 获取任务C的结果
     * 
     * @return 返回任务C的结果字符串
     *         如果状态中没有这个数据，返回 null
     */
    @SuppressWarnings("unchecked")
    public String getTaskCResult() {
        return (String) value(TASK_C_RESULT_KEY).orElse(null);
    }

    /**
     * 获取汇总结果
     * 
     * @return 返回汇总结果字符串
     *         如果状态中没有这个数据，返回 null
     */
    @SuppressWarnings("unchecked")
    public String getSummaryResult() {
        return (String) value(SUMMARY_RESULT_KEY).orElse(null);
    }

    /**
     * 通用获取方法 - 可以获取任意键的值
     * 
     * @param key 要获取的数据的键
     * @return 返回对应键的值
     *         如果没有这个键，返回 null
     */
    public Object get(String key) {
        // 调用父类的 value() 方法获取指定键的值
        // 如果没有找到，orElse(null) 返回 null
        return value(key).orElse(null);
    }
}
