package org.example.atoademo.node; // 声明这个类所在的包路径

// 导入 LangGraph4j 提供的 NodeAction 接口
// NodeAction 是所有节点必须实现的接口，它定义了节点的执行逻辑
import org.bsc.langgraph4j.action.NodeAction;

// 导入我们自定义的状态类 SimpleState
// 这个类用于在节点之间传递数据
import org.example.atoademo.state.SimpleState;

// 导入 Java 标准库的 Map 接口
import java.util.Map;

/**
 * 简单节点实现 - 相当于工作流中的"处理站"
 * 
 * NodeAction<SimpleState> 表示这是一个处理 SimpleState 类型状态的节点
 * NodeAction 接口要求我们必须实现 apply() 方法
 */
public class SimpleNode implements NodeAction<SimpleState> {

    // 节点名称，用于标识和打印日志
    // 使用 final 关键字表示这个字段在初始化后不能被修改
    private final String nodeName;

    /**
     * 构造函数 - 创建节点时指定名称
     * 
     * @param nodeName 节点名称（比如 "Start"、"Process"、"End"）
     */
    public SimpleNode(String nodeName) {
        // this 关键字表示当前对象的实例
        // this.nodeName 表示当前对象的 nodeName 字段
        // 把传入的参数 nodeName 赋值给当前对象的 nodeName 字段
        this.nodeName = nodeName;
    }

    /**
     * 核心方法：执行节点逻辑
     * 
     * 这是 NodeAction 接口要求必须实现的方法
     * 
     * @param state 当前状态（背包）- 可以读取里面的数据
     *              这个参数是 LangGraph4j 自动传递给我们的
     * @return 返回一个 Map<String, Object> - 包含要更新到状态中的数据
     *         不要返回整个状态对象，只返回要更新的部分数据
     *         LangGraph4j 会自动把这些数据合并到全局状态中
     */
    @Override // @Override 注解表示这个方法是重写接口或父类中的方法
    public Map<String, Object> apply(SimpleState state) {
        // 执行节点的核心任务
        // 这里只是简单的打印一条日志，表示节点被执行了
        System.out.println("║ 执行节点: [" + nodeName + "]");
        
        // 返回要更新的状态数据（键值对形式）
        // Map.of() 是 Java 9+ 提供的方法，用于创建一个不可变的 Map
        // 这里我们设置两个数据项：
        // 1. LAST_NODE_KEY - 记录当前执行的节点名称
        // 2. PROCESSED_KEY - 标记为已处理
        return Map.of(
                SimpleState.LAST_NODE_KEY, nodeName, // 记录当前执行的节点
                SimpleState.PROCESSED_KEY, true // 标记已处理
        );
    }
}
