package org.example.atoademo.node; // 声明这个类所在的包路径

// 导入 LangGraph4j 提供的 NodeAction 接口
import org.bsc.langgraph4j.action.NodeAction;

// 导入我们自定义的状态类
import org.example.atoademo.state.SimpleState;

// 导入 Java 标准库的 HashMap 类
// HashMap 是 Map 接口的实现，允许我们动态添加键值对
import java.util.HashMap;

// 导入 Java 标准库的 Map 接口
import java.util.Map;

/**
 * 数据验证节点 - 验证输入数据是否有效
 * 
 * 这个节点会检查输入数据的长度
 * 有效范围：5 到 20 个字符
 */
public class DataValidatorNode implements NodeAction<SimpleState> {
    
    // 定义最大重试次数
    // 使用 public static final 定义的常量，可以在其他类中直接访问
    public static final int MAX_RETRIES = 3;

    /**
     * 执行验证逻辑
     * 
     * @param state 当前状态（包含输入数据）
     * @return 返回状态更新（包含验证结果和重试次数）
     */
    @Override
    public Map<String, Object> apply(SimpleState state) {
        // 打印日志，表示正在执行数据验证节点
        System.out.println("║ 执行节点: [数据验证]");
        
        // 从状态中获取输入数据
        // getInput() 方法返回 Object 类型，需要强制类型转换为 String
        String input = (String) state.getInput();
        
        // 创建一个 HashMap 用于存储要更新的状态数据
        // 这里使用 HashMap 而不是 Map.of()，因为我们可能需要根据条件添加不同的键值对
        Map<String, Object> updates = new HashMap<>();
        
        // 调用验证方法，检查输入是否有效
        boolean isValid = validateInput(input);
        
        // 根据验证结果进行不同的处理
        if (isValid) {
            // 验证通过的情况
            System.out.println("║ 验证通过: ✓ 数据有效");
            
            // 设置验证结果为 true
            updates.put(SimpleState.VALID_KEY, true);
            
            // 清除之前的错误信息（如果有的话）
            // 设置为 null 表示没有错误
            updates.put(SimpleState.ERROR_MESSAGE_KEY, null);
        } else {
            // 验证失败的情况
            System.out.println("║ 验证失败: ✗ 数据无效");
            
            // 定义错误信息字符串
            String errorMessage = "输入数据无效，长度必须在 5-20 之间";
            
            // 打印错误信息
            System.out.println("║ 错误信息: " + errorMessage);
            
            // 设置验证结果为 false
            updates.put(SimpleState.VALID_KEY, false);
            
            // 存储错误信息到状态中
            updates.put(SimpleState.ERROR_MESSAGE_KEY, errorMessage);
            
            // 更新重试次数
            // 先获取当前的重试次数，然后加 1
            int retryCount = state.getRetryCount() + 1;
            
            // 存储新的重试次数到状态中
            updates.put(SimpleState.RETRY_COUNT_KEY, retryCount);
            
            // 打印重试次数
            System.out.println("║ 重试次数: " + retryCount + "/" + MAX_RETRIES);
        }
        
        // 记录当前执行的节点名称
        updates.put(SimpleState.LAST_NODE_KEY, "DataValidator");
        
        // 返回状态更新
        return updates;
    }

    /**
     * 验证输入数据是否有效
     * 
     * @param input 要验证的输入数据
     * @return 返回 true 表示有效，false 表示无效
     */
    private boolean validateInput(String input) {
        // 第一步检查：输入不能为 null
        if (input == null) {
            return false; // 如果为 null，直接返回 false
        }
        
        // 去除输入字符串两端的空白字符
        // trim() 方法会去除字符串开头和结尾的空格、制表符等
        String trimmedInput = input.trim();
        
        // 第二步检查：去除空白后不能是空字符串
        if (trimmedInput.isEmpty()) {
            return false; // 如果是空字符串，返回 false
        }
        
        // 获取字符串的长度
        int length = trimmedInput.length();
        
        // 第三步检查：长度必须在 5 到 20 之间
        // >= 是大于等于运算符
        // <= 是小于等于运算符
        // && 是逻辑与运算符，两个条件都满足时才返回 true
        return length >= 5 && length <= 20;
    }
}
