package org.example.atoademo.node; // 声明这个类所在的包路径

// 导入 LangGraph4j 提供的 NodeAction 接口
import org.bsc.langgraph4j.action.NodeAction;

// 导入我们自定义的状态类
import org.example.atoademo.state.SimpleState;

// 导入 Java 标准库的 Map 接口
import java.util.Map;

/**
 * 用户决策节点 - 询问用户是否重试
 * 
 * 这个节点模拟用户的选择
 * 70% 的概率选择重试，30% 的概率选择放弃
 */
public class UserDecisionNode implements NodeAction<SimpleState> {

    /**
     * 执行用户决策逻辑
     * 
     * @param state 当前状态（包含重试次数等信息）
     * @return 返回状态更新（包含用户选择）
     */
    @Override
    public Map<String, Object> apply(SimpleState state) {
        // 打印日志，表示正在执行用户决策节点
        System.out.println("║ 执行节点: [用户决策]");
        
        // 调用模拟用户选择的方法
        String userChoice = simulateUserChoice(state);
        
        // 根据用户选择打印不同的提示
        if ("yes".equals(userChoice)) {
            System.out.println("║ 用户选择: 重试"); // 用户选择重试
        } else {
            System.out.println("║ 用户选择: 放弃"); // 用户选择放弃
        }
        
        // 返回状态更新
        return Map.of(
                SimpleState.LAST_NODE_KEY, "UserDecision", // 记录当前执行的节点
                SimpleState.USER_CHOICE_KEY, userChoice // 存储用户选择
        );
    }

    /**
     * 模拟用户选择
     * 
     * 实际应用中，这里可以通过前端界面让用户真正选择
     * 现在我们用随机数来模拟
     * 
     * @param state 当前状态（包含重试次数）
     * @return 返回 "yes" 表示重试，返回 "no" 表示放弃
     */
    private String simulateUserChoice(SimpleState state) {
        // 获取当前的重试次数
        int retryCount = state.getRetryCount();
        
        // 检查是否已经达到最大重试次数
        if (retryCount >= DataValidatorNode.MAX_RETRIES) {
            // 如果达到最大重试次数，自动选择放弃
            System.out.println("║ 重试次数已达上限");
            return "no"; // 返回 "no" 表示放弃
        }
        
        // 生成一个 0.0 到 1.0 之间的随机数
        // Math.random() 是 Java 标准库提供的方法
        double randomValue = Math.random();
        
        // 判断随机数是否小于 0.7
        // 这意味着有 70% 的概率选择重试
        boolean shouldRetry = randomValue < 0.7;
        
        // 根据判断结果返回对应的字符串
        if (shouldRetry) {
            return "yes"; // 返回 "yes" 表示重试
        } else {
            return "no"; // 返回 "no" 表示放弃
        }
    }
}
