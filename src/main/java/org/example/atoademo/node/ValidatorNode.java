package org.example.atoademo.node; // 声明这个类所在的包路径

// 导入 LangGraph4j 提供的 NodeAction 接口
import org.bsc.langgraph4j.action.NodeAction;

// 导入我们自定义的状态类
import org.example.atoademo.state.SimpleState;

// 导入 Java 标准库的 Map 接口
import java.util.Map;

/**
 * 验证节点 - 用于条件分支的示例
 * 
 * 这个节点会检查输入是否有效，并设置验证结果
 * 后续的条件边会根据这个结果决定走哪条路径
 */
public class ValidatorNode implements NodeAction<SimpleState> {

    /**
     * 执行验证逻辑
     * 
     * @param state 当前状态（包含输入数据）
     * @return 返回状态更新（包含验证结果）
     */
    @Override
    public Map<String, Object> apply(SimpleState state) {
        // 打印日志，表示正在执行验证节点
        System.out.println("║ 执行节点: [Validator] - 正在验证输入...");
        
        // 从状态中获取输入数据
        // getInput() 是我们在 SimpleState 类中定义的方法
        String input = (String) state.getInput();
        
        // 验证规则：输入不为 null 且不为空字符串即为有效
        // input != null 检查输入是否为 null
        // !input.isEmpty() 检查输入是否不为空字符串
        // && 是逻辑与运算符，两个条件都满足时才返回 true
        boolean isValid = input != null && !input.isEmpty();
        
        // 打印验证结果
        if (isValid) {
            System.out.println("║ 验证结果: 有效 ✓"); // ✓ 是对勾符号
        } else {
            System.out.println("║ 验证结果: 无效 ✗"); // ✗ 是叉号符号
        }
        
        // 返回状态更新
        // 这里设置三个数据项：
        // 1. LAST_NODE_KEY - 记录当前执行的节点
        // 2. PROCESSED_KEY - 标记已处理
        // 3. VALID_KEY - 设置验证结果（关键！）
        return Map.of(
                SimpleState.LAST_NODE_KEY, "Validator", // 记录当前节点
                SimpleState.PROCESSED_KEY, true, // 标记已处理
                SimpleState.VALID_KEY, isValid // 设置验证结果（true 或 false）
        );
    }
}
