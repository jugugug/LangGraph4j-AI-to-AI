package org.example.atoademo.node; // 声明这个类所在的包路径

// 导入 LangGraph4j 提供的 NodeAction 接口
import org.bsc.langgraph4j.action.NodeAction;

// 导入我们自定义的状态类
import org.example.atoademo.state.SimpleState;

// 导入 Java 标准库的 Map 接口
import java.util.Map;

/**
 * 数据处理节点 - 处理有效数据
 * 
 * 这个节点会对验证通过的数据进行处理
 * 处理方式：将字符串转为大写，并加上 "[已处理]" 标记
 */
public class DataProcessorNode implements NodeAction<SimpleState> {

    /**
     * 执行数据处理逻辑
     * 
     * @param state 当前状态（包含要处理的数据）
     * @return 返回状态更新（包含处理后的数据）
     */
    @Override
    public Map<String, Object> apply(SimpleState state) {
        // 打印日志，表示正在执行数据处理节点
        System.out.println("║ 执行节点: [数据处理]");
        
        // 从状态中获取输入数据
        String input = (String) state.getInput();
        
        // 打印正在处理的数据
        System.out.println("║ 正在处理数据: " + input);
        
        // 对数据进行处理
        // 1. toUpperCase() 方法将字符串转为大写
        // 2. 使用 + 运算符拼接字符串
        String processedData = input.toUpperCase() + " [已处理]";
        
        // 打印处理后的结果
        System.out.println("║ 处理结果: " + processedData);
        
        // 返回状态更新
        return Map.of(
                SimpleState.LAST_NODE_KEY, "DataProcessor", // 记录当前执行的节点
                SimpleState.PROCESSED_KEY, true, // 标记已处理
                "processedData", processedData // 存储处理后的数据
        );
    }
}
