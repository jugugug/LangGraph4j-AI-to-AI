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
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * 招聘者AI节点 - 模拟招聘者的AI Agent筛选简历并评估候选人
 * 
 * 这个节点的工作流程：
 * 1. 读取求职者投递的简历和自己的岗位要求
 * 2. 使用AI模型或规则算法评估简历与岗位的匹配度
 * 3. 决定是否通过初筛
 * 
 * 如果没有配置API Key，会使用规则算法作为降级方案
 */
public class RecruiterScreenNode implements AsyncNodeAction<RecruitmentState> {

    // 通义千问模型实例（可能为null，表示未配置API Key）
    private final ChatLanguageModel qwenModel;

    /**
     * 构造函数
     * 
     * @param qwenModel 通义千问模型实例，可以为null
     */
    public RecruiterScreenNode(ChatLanguageModel qwenModel) {
        this.qwenModel = qwenModel;
    }

    @Override
    public CompletableFuture<Map<String, Object>> apply(RecruitmentState state) {
        return CompletableFuture.supplyAsync(() -> {
            System.out.println("║ [招聘者AI] 正在筛选简历...");

            // 从状态中获取简历和当前岗位
            Resume resume = state.getResume();
            JobPosting currentJob = state.getCurrentJob();

            // 安全检查
            if (resume == null || currentJob == null) {
                System.err.println("║ [招聘者AI] 错误：简历或岗位数据缺失！");
                Map<String, Object> errorResult = new HashMap<>();
                errorResult.put(RecruitmentState.RECRUITER_SHORTLISTED_KEY, false);
                errorResult.put(RecruitmentState.RECRUITER_SCORE_KEY, 0);
                errorResult.put(RecruitmentState.RECRUITER_REASON_KEY, "数据缺失");
                errorResult.put(RecruitmentState.CURRENT_PHASE_KEY, "RECRUITER_SCREENED");
                return errorResult;
            }

            // 评估简历匹配度
            int score = 0;
            String reason = "";
            boolean shortlisted = false;

            if (qwenModel != null) {
                // 尝试使用AI模型评估
                try {
                    score = screenWithAI(resume, currentJob);
                } catch (Exception e) {
                    System.err.println("║ [招聘者AI] AI调用失败，降级为规则算法: " + e.getMessage());
                    score = screenWithRules(resume, currentJob);
                }
            } else {
                // 没有配置AI模型，使用规则算法
                System.out.println("║ [招聘者AI] 未配置AI模型，使用规则算法筛选");
                score = screenWithRules(resume, currentJob);
            }

            // 根据评分决定是否通过初筛（65分以上通过）
            shortlisted = score >= 65;

            // 生成评估理由
            reason = generateReason(resume, currentJob, score, shortlisted);

            // 打印筛选结果
            System.out.println("║ [招聘者AI] 候选人: " + resume.getName());
            System.out.println("║ [招聘者AI] 匹配评分: " + score + "/100");
            System.out.println("║ [招聘者AI] 决策: " + (shortlisted ? "初筛通过 ✓" : "初筛未通过 ✗"));
            System.out.println("║ [招聘者AI] 理由: " + reason);

            // 返回状态更新
            Map<String, Object> updates = new HashMap<>();
            updates.put(RecruitmentState.RECRUITER_SCORE_KEY, score);
            updates.put(RecruitmentState.RECRUITER_REASON_KEY, reason);
            updates.put(RecruitmentState.RECRUITER_SHORTLISTED_KEY, shortlisted);
            updates.put(RecruitmentState.CURRENT_PHASE_KEY, "RECRUITER_SCREENED");
            return updates;
        });
    }

    /**
     * 使用AI模型筛选简历
     */
    private int screenWithAI(Resume resume, JobPosting job) {
        System.out.println("║ [招聘者AI] 使用AI模型筛选...");

        String prompt = String.format(
            "你是一个招聘者的AI助手。请根据以下简历和岗位要求，评估候选人匹配度并给出0-100的评分。\n" +
            "只回复一个数字（评分），不要其他内容。\n\n" +
            "【候选人简历】\n%s\n\n" +
            "【招聘岗位】\n%s",
            resume.toText(), job.toText()
        );

        String response = qwenModel.generate(prompt);
        System.out.println("║ [招聘者AI] AI原始响应: " + response);

        try {
            String digits = response.replaceAll("[^0-9]", "");
            if (!digits.isEmpty()) {
                int score = Integer.parseInt(digits);
                return Math.min(100, Math.max(0, score));
            }
        } catch (NumberFormatException e) {
            System.err.println("║ [招聘者AI] 无法解析AI评分，使用规则算法");
        }
        return screenWithRules(resume, job);
    }

    /**
     * 使用规则算法筛选简历（降级方案）
     * 
     * 评分规则：
     * - 学历匹配：+20分
     * - 经验年限匹配：+25分
     * - 技能匹配：每个匹配+8分，最多+30分
     * - 薪资匹配：+25分
     */
    private int screenWithRules(Resume resume, JobPosting job) {
        System.out.println("║ [招聘者AI] 使用规则算法筛选...");
        int score = 0;

        // 1. 学历匹配（+20分）
        String education = resume.getEducation();
        String eduRequired = job.getEducationRequired();
        if (education != null && eduRequired != null) {
            // 简单的学历等级比较
            int eduLevel = getEducationLevel(education);
            int requiredLevel = getEducationLevel(eduRequired);
            if (eduLevel >= requiredLevel) {
                score += 20; // 学历满足要求
            } else if (eduLevel >= requiredLevel - 1) {
                score += 10; // 学历差一级
            }
        }

        // 2. 经验年限匹配（+25分）
        int yearsExp = resume.getYearsOfExperience();
        String expRequired = job.getExperienceRequired();
        if (expRequired != null) {
            String digits = expRequired.replaceAll("[^0-9]", "");
            if (!digits.isEmpty()) {
                int requiredYears = Integer.parseInt(digits);
                if (yearsExp >= requiredYears) {
                    score += 25;
                } else if (yearsExp >= requiredYears - 1) {
                    score += 15;
                }
            }
        }

        // 3. 技能匹配（每个匹配+8分，最多+30分）
        String[] seekerSkills = resume.getSkills().split("[,，、]");
        String[] requiredSkills = job.getSkillsRequired().split("[,，、]");
        int matchedSkills = 0;
        for (String requiredSkill : requiredSkills) {
            for (String seekerSkill : seekerSkills) {
                if (seekerSkill.trim().toLowerCase().contains(requiredSkill.trim().toLowerCase())
                    || requiredSkill.trim().toLowerCase().contains(seekerSkill.trim().toLowerCase())) {
                    matchedSkills++;
                    break;
                }
            }
        }
        score += Math.min(matchedSkills * 8, 30);

        // 4. 薪资匹配（+25分）
        String expectedSalary = resume.getExpectedSalary();
        String jobSalary = job.getSalaryRange();
        if (expectedSalary != null && jobSalary != null && expectedSalary.contains("K") && jobSalary.contains("K")) {
            try {
                // 提取求职者期望薪资下限
                String seekerMinStr = expectedSalary.replaceAll("[^0-9-]", "").split("-")[0];
                int seekerMin = Integer.parseInt(seekerMinStr);
                // 提取岗位薪资上限
                String[] jobRange = jobSalary.replaceAll("[^0-9-]", "").split("-");
                int jobMax = Integer.parseInt(jobRange[1]);
                // 如果期望薪资不超过岗位薪资上限，认为匹配
                if (seekerMin <= jobMax) {
                    score += 25;
                } else if (seekerMin <= jobMax + 5) {
                    score += 15; // 略高于上限
                }
            } catch (Exception e) {
                // 解析失败，跳过薪资匹配
            }
        }

        return Math.min(100, score);
    }

    /**
     * 获取学历等级（用于比较）
     */
    private int getEducationLevel(String education) {
        if (education == null) return 0;
        String edu = education.toLowerCase();
        if (edu.contains("博士")) return 4;
        if (edu.contains("硕士") || edu.contains("研究生")) return 3;
        if (edu.contains("本科") || edu.contains("学士")) return 2;
        if (edu.contains("大专") || edu.contains("专科")) return 1;
        return 0;
    }

    /**
     * 生成评估理由
     */
    private String generateReason(Resume resume, JobPosting job, int score, boolean shortlisted) {
        if (shortlisted) {
            return String.format("匹配度%d分，候选人技能和经验符合岗位要求，建议进一步沟通", score);
        } else {
            return String.format("匹配度%d分，候选人与岗位要求存在差距，暂不推荐", score);
        }
    }
}
