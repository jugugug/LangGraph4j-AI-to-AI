package org.example.atoademo.node; // 声明这个类所在的包路径

// 导入 LangGraph4j 提供的 AsyncNodeAction 接口
// AsyncNodeAction 是异步节点的接口，它的 apply() 方法返回 CompletableFuture
// 与 NodeAction 不同，AsyncNodeAction 不会阻塞当前线程
// 这样多个节点就可以真正并行执行了！
import org.bsc.langgraph4j.action.AsyncNodeAction;

// 导入我们自定义的状态类 SimpleState
// 这个类用于在节点之间传递数据
import org.example.atoademo.state.SimpleState;

// 导入 Java 标准库的 Map 接口
import java.util.Map;

// 导入 Java 标准库的 CompletableFuture 类
// CompletableFuture 是 Java 8 引入的异步编程工具
// 它表示一个可能还没有完成的计算结果
// 当计算完成后，可以通过 get() 方法获取结果
import java.util.concurrent.CompletableFuture;

/**
 * 并行任务节点 - 用于并行执行的示例
 * 
 * 这个节点会模拟一个耗时的任务，并且记录任务开始和结束的时间
 * 通过时间可以看到多个任务是并行执行的
 * 
 * 关键区别：
 * - NodeAction 的 apply() 方法是同步的，会阻塞当前线程
 *   即使被 node_async() 包装，Thread.sleep() 仍然会阻塞
 *   导致多个任务实际上是一个接一个执行的（顺序执行）
 * 
 * - AsyncNodeAction 的 apply() 方法返回 CompletableFuture
 *   我们用 CompletableFuture.supplyAsync() 把耗时操作放到独立线程
 *   这样多个任务就可以真正同时执行了（并行执行）
 * 
 * AsyncNodeAction<SimpleState> 表示这是一个处理 SimpleState 类型状态的异步节点
 */
public class ParallelTaskNode implements AsyncNodeAction<SimpleState> {

    // 任务名称，用于标识和打印日志
    // 使用 final 关键字表示这个字段在初始化后不能被修改
    private final String taskName;
    
    // 任务执行的时间（毫秒），用于模拟耗时操作
    private final int sleepTimeMs;
    
    // 存储任务结果的键
    private final String resultKey;

    /**
     * 构造函数 - 创建并行任务节点
     * 
     * @param taskName 任务名称（比如 "任务A"、"任务B"、"任务C"）
     * @param sleepTimeMs 任务执行时间（毫秒），用于模拟耗时
     * @param resultKey 存储任务结果的键（比如 TASK_A_RESULT_KEY）
     */
    public ParallelTaskNode(String taskName, int sleepTimeMs, String resultKey) {
        // this 关键字表示当前对象的实例
        // 把传入的参数赋值给当前对象的字段
        this.taskName = taskName;
        this.sleepTimeMs = sleepTimeMs;
        this.resultKey = resultKey;
    }

    /**
     * 核心方法：执行节点逻辑（异步版本）
     * 
     * 这是 AsyncNodeAction 接口要求必须实现的方法
     * 与 NodeAction 的 apply() 不同，这个方法返回 CompletableFuture
     * 
     * 关键点：
     * - CompletableFuture.supplyAsync() 会在 ForkJoinPool 的独立线程中执行任务
     * - 这样 Thread.sleep() 就不会阻塞主线程了
     * - 多个节点的 supplyAsync() 会各自在独立线程中执行，实现真正的并行！
     * 
     * @param state 当前状态（背包）- 可以读取里面的数据
     * @return 返回一个 CompletableFuture<Map<String, Object>>
     *         当异步任务完成时，这个 Future 会包含要更新到状态中的数据
     */
    @Override // @Override 注解表示这个方法是重写接口中的方法
    public CompletableFuture<Map<String, Object>> apply(SimpleState state) {
        // CompletableFuture.supplyAsync() 是关键！
        // 它接受一个 Supplier 函数式接口（这里用 lambda 表达式）
        // 然后在 ForkJoinPool 的独立线程中执行这个函数
        // 这样就不会阻塞当前线程，多个任务可以同时启动
        return CompletableFuture.supplyAsync(() -> {
            // ===== 以下代码在独立线程中执行 =====
            
            // 记录任务开始时间
            // System.currentTimeMillis() 获取当前系统时间，单位是毫秒
            long startTime = System.currentTimeMillis();
            
            // 打印任务开始日志
            // 可以看到多个任务的开始时间非常接近（几乎同时）
            System.out.println("║ [并行任务] " + taskName + " 开始执行... (线程: " 
                + Thread.currentThread().getName() + ")");
            
            // 模拟耗时操作：让线程休眠一段时间
            // Thread.sleep() 方法会让当前线程暂停执行指定的时间
            // 因为我们在 supplyAsync() 的独立线程中，所以不会阻塞其他任务
            try {
                // Thread.sleep() 可能会抛出 InterruptedException，需要捕获
                Thread.sleep(sleepTimeMs);
            } catch (InterruptedException e) {
                // 如果被中断，打印错误信息
                System.err.println("║ [并行任务] " + taskName + " 执行被中断！");
                // 恢复中断状态
                Thread.currentThread().interrupt();
            }
            
            // 记录任务结束时间
            long endTime = System.currentTimeMillis();
            
            // 计算实际执行时间
            // endTime - startTime 得到执行的毫秒数
            long actualTime = endTime - startTime;
            
            // 生成任务结果字符串
            // 包含任务名称、开始时间、结束时间、执行时间
            String taskResult = String.format(
                "%s [开始: %dms, 结束: %dms, 耗时: %dms]",
                taskName, startTime, endTime, actualTime
            );
            
            // 打印任务完成日志
            System.out.println("║ [并行任务] " + taskName + " 执行完成！ (线程: " 
                + Thread.currentThread().getName() + ")");
            System.out.println("║ [并行任务] 结果: " + taskResult);
            
            // 返回状态更新
            // Map.of() 创建一个不可变的 Map
            return Map.of(
                    SimpleState.LAST_NODE_KEY, taskName, // 记录当前执行的节点
                    resultKey, taskResult // 存储任务结果到指定的键
            );
        });
    }
}
