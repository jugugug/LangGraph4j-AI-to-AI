package org.example.atoademo.node; // 声明这个类所在的包路径

// 导入 LangGraph4j 提供的 NodeAction 接口
import org.bsc.langgraph4j.action.NodeAction;

// 导入我们自定义的状态类
import org.example.atoademo.state.SimpleState;

// 导入 Java 标准库的 Map 接口
import java.util.Map;

/**
 * 汇总节点 - 汇总所有并行任务的结果
 * 
 * 这个节点会等待所有并行任务完成后执行
 * 然后汇总各个任务的结果
 */
public class SummaryNode implements NodeAction<SimpleState> {

    /**
     * 核心方法：执行汇总逻辑
     * 
     * @param state 当前状态（包含所有并行任务的结果）
     * @return 返回状态更新（包含汇总结果）
     */
    @Override
    public Map<String, Object> apply(SimpleState state) {
        // 打印日志，表示正在执行汇总节点
        System.out.println("║ [汇总] 开始汇总所有并行任务的结果...");
        
        // 从状态中获取各个任务的结果
        String taskAResult = state.getTaskAResult();
        String taskBResult = state.getTaskBResult();
        String taskCResult = state.getTaskCResult();
        
        // 打印获取到的各个任务结果
        System.out.println("║ [汇总] 任务A结果: " + taskAResult);
        System.out.println("║ [汇总] 任务B结果: " + taskBResult);
        System.out.println("║ [汇总] 任务C结果: " + taskCResult);
        
        // 拼接汇总结果
        // 使用 StringBuilder 进行字符串拼接，效率更高
        StringBuilder summaryBuilder = new StringBuilder();
        summaryBuilder.append("【并行任务汇总】\n");
        summaryBuilder.append("1. ").append(taskAResult).append("\n");
        summaryBuilder.append("2. ").append(taskBResult).append("\n");
        summaryBuilder.append("3. ").append(taskCResult).append("\n");
        summaryBuilder.append("所有任务完成！");
        
        // 获取最终的汇总结果字符串
        String summaryResult = summaryBuilder.toString();
        
        // 打印汇总结果
        System.out.println("║ [汇总] 汇总完成！");
        System.out.println("║ [汇总] 结果:\n" + summaryResult);
        
        // 返回状态更新
        return Map.of(
                SimpleState.LAST_NODE_KEY, "Summary", // 记录当前执行的节点
                SimpleState.SUMMARY_RESULT_KEY, summaryResult, // 存储汇总结果
                SimpleState.PROCESSED_KEY, true // 标记已处理
        );
    }
}
