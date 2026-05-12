package org.example.atoademo.node; // 声明这个类所在的包路径

// 导入 LangGraph4j 提供的 NodeAction 接口
import org.bsc.langgraph4j.action.NodeAction;

// 导入我们自定义的状态类
import org.example.atoademo.state.SimpleState;

// 导入 Java 标准库的 Map 接口
import java.util.Map;

/**
 * 数据输入节点 - 模拟用户输入新数据
 * 
 * 这个节点模拟用户重新输入数据
 * 70% 的概率输入有效数据，30% 的概率输入无效数据
 */
public class DataInputNode implements NodeAction<SimpleState> {

    /**
     * 执行数据输入逻辑
     * 
     * @param state 当前状态
     * @return 返回状态更新（包含新输入的数据）
     */
    @Override
    public Map<String, Object> apply(SimpleState state) {
        // 打印日志，表示正在执行数据输入节点
        System.out.println("║ 执行节点: [数据输入]");
        
        // 调用模拟用户输入的方法
        String newInput = simulateNewInput();
        
        // 打印用户输入的新数据
        System.out.println("║ 用户输入了新数据: " + newInput);
        
        // 返回状态更新
        return Map.of(
                SimpleState.LAST_NODE_KEY, "DataInput", // 记录当前执行的节点
                SimpleState.INPUT_KEY, newInput // 更新输入数据
        );
    }

    /**
     * 模拟用户输入新数据
     * 
     * 实际应用中，这里可以通过前端界面让用户真正输入
     * 现在我们用随机数和字符串拼接来模拟
     * 
     * @return 返回用户输入的字符串
     */
    private String simulateNewInput() {
        // 生成一个 0.0 到 1.0 之间的随机数
        double randomValue = Math.random();
        
        // 判断随机数是否小于 0.7
        // 这意味着有 70% 的概率输入有效数据
        boolean shouldInputValid = randomValue < 0.7;
        
        if (shouldInputValid) {
            // 输入有效数据的情况
            // 1. 生成一个 0 到 99 之间的随机整数
            // (int) 是强制类型转换，将 double 转为 int
            int randomNumber = (int) (Math.random() * 100);
            
            // 2. 拼接字符串，生成类似 "validInput42" 这样的格式
            // "validInput" 的长度是 10，加上 1-2 位数字，总长度在 11-12 之间
            // 这正好在我们要求的 5-20 范围内
            return "validInput" + randomNumber;
        } else {
            // 输入无效数据的情况
            // 返回一个只有 1 个字符的字符串 "x"
            // 长度为 1，小于我们要求的最小值 5，所以会验证失败
            return "x";
        }
    }
}
