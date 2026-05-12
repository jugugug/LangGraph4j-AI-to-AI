package org.example.atoademo.recruitment.node; // 声明这个类所在的包路径

// 导入 LangGraph4j 的 AsyncNodeAction 接口
import org.bsc.langgraph4j.action.AsyncNodeAction;

// 导入我们的状态类和数据模型
import org.example.atoademo.recruitment.state.RecruitmentState;
import org.example.atoademo.recruitment.model.Resume;
import org.example.atoademo.recruitment.model.JobPosting;

// 导入 LangChain4j 的 ChatLanguageModel 接口
import dev.langchain4j.model.chat.ChatLanguageModel;

// 导入 Java 标准库
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * 求职者AI节点 - 模拟求职者的AI Agent评估岗位并决定是否投递
 * 
 * 这个节点的工作流程：
 * 1. 读取求职者简历和推荐岗位
 * 2. 使用AI模型评估当前岗位的匹配度
 * 3. 决定是否投递该岗位
 * 
 * 如果没有配置API Key，会使用规则算法作为降级方案
 */
public class SeekerEvaluateNode implements AsyncNodeAction<RecruitmentState> {

    // 通义千问模型实例（可能为null，表示未配置API Key）
    private final ChatLanguageModel qwenModel;

    /**
     * 构造函数
     * 
     * @param qwenModel 通义千问模型实例，可以为null
     */
    public SeekerEvaluateNode(ChatLanguageModel qwenModel) {
        this.qwenModel = qwenModel;
    }

    @Override
    public CompletableFuture<Map<String, Object>> apply(RecruitmentState state) {
        return CompletableFuture.supplyAsync(() -> {
            System.out.println("║ [求职者AI] 正在评估岗位匹配度...");

            // 从状态中获取简历和当前岗位
            Resume resume = state.getResume();
            JobPosting currentJob = state.getCurrentJob();

            // 安全检查：确保数据存在
            if (resume == null || currentJob == null) {
                System.err.println("║ [求职者AI] 错误：简历或岗位数据缺失！");
                Map<String, Object> errorResult = new HashMap<>();
                errorResult.put(RecruitmentState.SEEKER_WILL_APPLY_KEY, false);
                errorResult.put(RecruitmentState.SEEKER_SCORE_KEY, 0);
                errorResult.put(RecruitmentState.SEEKER_REASON_KEY, "数据缺失");
                errorResult.put(RecruitmentState.CURRENT_PHASE_KEY, "SEEKER_EVALUATED");
                return errorResult;
            }

            // 尝试使用AI模型评估
            int score = 0;
            String reason = "";
            boolean willApply = false;

            if (qwenModel != null) {
                // 使用AI模型评估
                try {
                    score = evaluateWithAI(resume, currentJob);
                } catch (Exception e) {
                    System.err.println("║ [求职者AI] AI调用失败，降级为规则算法: " + e.getMessage());
                    score = evaluateWithRules(resume, currentJob);
                }
            } else {
                // 没有配置AI模型，使用规则算法
                System.out.println("║ [求职者AI] 未配置AI模型，使用规则算法评估");
                score = evaluateWithRules(resume, currentJob);
            }

            // 根据评分决定是否投递（60分以上投递）
            willApply = score >= 60;

            // 生成评估理由
            reason = generateReason(resume, currentJob, score, willApply);

            // 打印评估结果
            System.out.println("║ [求职者AI] 岗位: " + currentJob.getTitle() + " @ " + currentJob.getCompanyName());
            System.out.println("║ [求职者AI] 匹配评分: " + score + "/100");
            System.out.println("║ [求职者AI] 决策: " + (willApply ? "投递 ✓" : "不投递 ✗"));
            System.out.println("║ [求职者AI] 理由: " + reason);

            // 返回状态更新
            Map<String, Object> updates = new HashMap<>();
            updates.put(RecruitmentState.SEEKER_SCORE_KEY, score);
            updates.put(RecruitmentState.SEEKER_REASON_KEY, reason);
            updates.put(RecruitmentState.SEEKER_WILL_APPLY_KEY, willApply);
            updates.put(RecruitmentState.CURRENT_PHASE_KEY, "SEEKER_EVALUATED");
            return updates;
        });
    }

    /**
     * 使用AI模型评估岗位匹配度
     * 
     * @param resume 求职者简历
     * @param job 岗位信息
     * @return 匹配评分（0-100）
     */
    private int evaluateWithAI(Resume resume, JobPosting job) {
        System.out.println("║ [求职者AI] 使用AI模型评估...");

        // 构建提示词，让AI评估匹配度
        String prompt = String.format(
            "你是一个求职者的AI助手。请根据以下简历和岗位信息，评估匹配度并给出0-100的评分。\n" +
            "只回复一个数字（评分），不要其他内容。\n\n" +
            "【求职者简历】\n%s\n\n" +
            "【招聘岗位】\n%s",
            resume.toText(), job.toText()
        );

        // 调用AI模型
        String response = qwenModel.generate(prompt);
        System.out.println("║ [求职者AI] AI原始响应: " + response);

        // 从AI响应中提取数字评分
        try {
            // 尝试从响应中提取数字
            String digits = response.replaceAll("[^0-9]", "");
            if (!digits.isEmpty()) {
                int score = Integer.parseInt(digits);
                // 确保评分在0-100范围内
                return Math.min(100, Math.max(0, score));
            }
        } catch (NumberFormatException e) {
            System.err.println("║ [求职者AI] 无法解析AI评分，使用规则算法");
        }

        // 如果AI返回的结果无法解析，降级为规则算法
        return evaluateWithRules(resume, job);
    }

    /**
     * 使用规则算法评估岗位匹配度（降级方案）
     * 
     * 评分规则：
     * - 岗位类型匹配：+30分
     * - 技能匹配：每个匹配的技能+10分，最多+30分
     * - 薪资范围匹配：+20分
     * - 经验年限匹配：+20分
     * 
     * @param resume 求职者简历
     * @param job 岗位信息
     * @return 匹配评分（0-100）
     */
    private int evaluateWithRules(Resume resume, JobPosting job) {
        System.out.println("║ [求职者AI] 使用规则算法评估...");
        int score = 0;

        // 1. 岗位类型匹配（+30分）
        // 检查求职者期望的岗位类型是否与招聘岗位匹配
        String expectedPosition = resume.getExpectedPosition();
        String jobTitle = job.getTitle();
        if (expectedPosition != null && jobTitle != null) {
            // 简单的关键词匹配
            // toLowerCase() 转为小写，避免大小写不一致导致匹配失败
            String posLower = expectedPosition.toLowerCase();
            String titleLower = jobTitle.toLowerCase();
            if (posLower.contains("java") && titleLower.contains("java")) {
                score += 30; // Java相关岗位匹配
            } else if (posLower.contains("前端") && titleLower.contains("前端")) {
                score += 30; // 前端岗位匹配
            } else if (posLower.contains("后端") && titleLower.contains("后端")) {
                score += 30; // 后端岗位匹配
            } else if (posLower.contains("开发") && titleLower.contains("开发")) {
                score += 20; // 开发岗位部分匹配
            }
        }

        // 2. 技能匹配（每个匹配+10分，最多+30分）
        // 将技能字符串按逗号分割成数组，然后逐个匹配
        String[] seekerSkills = resume.getSkills().split("[,，、]");
        String[] requiredSkills = job.getSkillsRequired().split("[,，、]");
        int matchedSkills = 0;
        for (String seekerSkill : seekerSkills) {
            for (String requiredSkill : requiredSkills) {
                // trim() 去除两端空白
                // toLowerCase() 转小写比较
                if (seekerSkill.trim().toLowerCase().contains(requiredSkill.trim().toLowerCase())
                    || requiredSkill.trim().toLowerCase().contains(seekerSkill.trim().toLowerCase())) {
                    matchedSkills++;
                    break; // 每个求职者技能最多匹配一次
                }
            }
        }
        score += Math.min(matchedSkills * 10, 30); // 最多加30分

        // 3. 薪资范围匹配（+20分）
        // 简单检查期望薪资是否在岗位薪资范围内
        String expectedSalary = resume.getExpectedSalary();
        String jobSalary = job.getSalaryRange();
        if (expectedSalary != null && jobSalary != null) {
            // 如果都包含"K"，认为薪资格式类似，简单匹配
            if (expectedSalary.contains("K") && jobSalary.contains("K")) {
                score += 20;
            }
        }

        // 4. 经验年限匹配（+20分）
        // 检查求职者的工作年限是否满足岗位要求
        int yearsExp = resume.getYearsOfExperience();
        String expRequired = job.getExperienceRequired();
        if (expRequired != null) {
            // 尝试从经验要求中提取数字
            String digits = expRequired.replaceAll("[^0-9]", "");
            if (!digits.isEmpty()) {
                int requiredYears = Integer.parseInt(digits);
                if (yearsExp >= requiredYears) {
                    score += 20; // 满足经验要求
                } else if (yearsExp >= requiredYears - 1) {
                    score += 10; // 差1年，部分匹配
                }
            }
        }

        return Math.min(100, score);
    }

    /**
     * 生成评估理由
     */
    private String generateReason(Resume resume, JobPosting job, int score, boolean willApply) {
        if (willApply) {
            return String.format("匹配度%d分，岗位类型和技能要求与求职者背景较匹配", score);
        } else {
            return String.format("匹配度%d分，岗位要求与求职者背景存在差距", score);
        }
    }
}
