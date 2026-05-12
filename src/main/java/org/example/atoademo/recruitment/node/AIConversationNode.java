package org.example.atoademo.recruitment.node; // 声明这个类所在的包路径

// 导入 LangGraph4j 的 AsyncNodeAction 接口
import org.bsc.langgraph4j.action.AsyncNodeAction;

// 导入我们的状态类和数据模型
import org.example.atoademo.recruitment.state.RecruitmentState;
import org.example.atoademo.recruitment.model.Resume;
import org.example.atoademo.recruitment.model.JobPosting;
import org.example.atoademo.recruitment.model.MatchResult;

// 导入 LangChain4j 的 ChatLanguageModel 接口
import dev.langchain4j.model.chat.ChatLanguageModel;

// 导入 Java 标准库
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * AI-to-AI 对话节点 - 求职者AI和招聘者AI之间的深度沟通
 * 
 * 这个节点模拟两个AI Agent之间的对话：
 * 1. 招聘者AI提出问题（关于求职者的技能、经验等）
 * 2. 求职者AI回答问题
 * 3. 双方交换关键信息
 * 4. 生成对话摘要和最终匹配建议
 * 
 * 如果没有配置API Key，会使用预设的对话模板
 */
public class AIConversationNode implements AsyncNodeAction<RecruitmentState> {

    // 通义千问模型实例（可能为null）
    private final ChatLanguageModel qwenModel;

    // 最大对话轮数（防止无限对话）
    private static final int MAX_ROUNDS = 3;

    /**
     * 构造函数
     * 
     * @param qwenModel 通义千问模型实例，可以为null
     */
    public AIConversationNode(ChatLanguageModel qwenModel) {
        this.qwenModel = qwenModel;
    }

    @Override
    public CompletableFuture<Map<String, Object>> apply(RecruitmentState state) {
        return CompletableFuture.supplyAsync(() -> {
            System.out.println("║ [AI对话] 开始求职者AI与招聘者AI的深度沟通...");

            // 从状态中获取数据
            Resume resume = state.getResume();
            JobPosting currentJob = state.getCurrentJob();
            int seekerScore = state.getSeekerScore();
            int recruiterScore = state.getRecruiterScore();

            // 存储对话记录
            List<String> conversation = new ArrayList<>();

            if (qwenModel != null) {
                // 使用AI模型进行对话
                try {
                    conversation = converseWithAI(resume, currentJob, seekerScore, recruiterScore);
                } catch (Exception e) {
                    System.err.println("║ [AI对话] AI调用失败，使用预设对话: " + e.getMessage());
                    conversation = converseWithTemplate(resume, currentJob);
                }
            } else {
                // 使用预设对话模板
                System.out.println("║ [AI对话] 未配置AI模型，使用预设对话模板");
                conversation = converseWithTemplate(resume, currentJob);
            }

            // 打印对话过程
            System.out.println("║ [AI对话] 对话记录:");
            for (String message : conversation) {
                System.out.println("║   " + message);
            }

            // 生成对话摘要
            String summary = generateSummary(conversation, seekerScore, recruiterScore);
            System.out.println("║ [AI对话] 对话摘要: " + summary);

            // 生成匹配结果
            MatchResult matchResult = new MatchResult();
            matchResult.setStatus("CONVERSATION_COMPLETED");
            matchResult.setSeekerScore(seekerScore);
            matchResult.setSeekerReason(state.getSeekerReason());
            matchResult.setRecruiterScore(recruiterScore);
            matchResult.setRecruiterReason(state.getRecruiterReason());
            matchResult.setConversationSummary(summary);

            // 综合评分决定是否推荐
            // 取求职者评分和招聘者评分的平均值
            int avgScore = (seekerScore + recruiterScore) / 2;
            boolean recommended = avgScore >= 65;
            matchResult.setRecommended(recommended);
            matchResult.setRecommendationReason(
                recommended 
                    ? String.format("双方AI综合评分%d分，建议安排面试", avgScore)
                    : String.format("双方AI综合评分%d分，暂不建议安排面试", avgScore)
            );

            // 打印最终推荐
            System.out.println("║ [AI对话] 最终推荐: " + (recommended ? "✓ 建议面试" : "✗ 暂不建议"));
            System.out.println("║ [AI对话] 推荐理由: " + matchResult.getRecommendationReason());

            // 返回状态更新
            Map<String, Object> updates = new HashMap<>();
            updates.put(RecruitmentState.CONVERSATION_KEY, conversation);
            updates.put(RecruitmentState.CONVERSATION_SUMMARY_KEY, summary);
            updates.put(RecruitmentState.MATCH_RESULT_KEY, matchResult);
            updates.put(RecruitmentState.CURRENT_PHASE_KEY, "CONVERSATION_COMPLETED");
            return updates;
        });
    }

    /**
     * 使用AI模型进行对话
     * 
     * 模拟两个AI之间的多轮对话
     */
    private List<String> converseWithAI(Resume resume, JobPosting job, int seekerScore, int recruiterScore) {
        System.out.println("║ [AI对话] 使用AI模型进行深度对话...");
        List<String> conversation = new ArrayList<>();

        // 第一轮：招聘者AI提问
        String recruiterQuestionPrompt = String.format(
            "你是招聘方的AI助手。根据以下岗位要求和候选人简历，提出1-2个关键问题来深入了解候选人。\n" +
            "只回复问题内容，不要其他说明。\n\n" +
            "【岗位要求】\n%s\n\n" +
            "【候选人简历】\n%s",
            job.toText(), resume.toText()
        );
        String recruiterQuestion = qwenModel.generate(recruiterQuestionPrompt);
        conversation.add("招聘者AI问: " + recruiterQuestion.trim());

        // 第二轮：求职者AI回答
        String seekerAnswerPrompt = String.format(
            "你是求职者的AI助手，代表求职者回答招聘方的问题。\n" +
            "根据以下简历信息，简洁地回答招聘方的问题。\n\n" +
            "【简历信息】\n%s\n\n" +
            "招聘方问: %s",
            resume.toText(), recruiterQuestion.trim()
        );
        String seekerAnswer = qwenModel.generate(seekerAnswerPrompt);
        conversation.add("求职者AI答: " + seekerAnswer.trim());

        // 第三轮：招聘者AI追问或确认
        String recruiterFollowUpPrompt = String.format(
            "你是招聘方的AI助手。候选人已回答了你的问题，请给出简短的评价和结论。\n" +
            "你的问题: %s\n候选人的回答: %s\n\n" +
            "请用一句话总结你对这位候选人的看法。",
            recruiterQuestion.trim(), seekerAnswer.trim()
        );
        String recruiterFollowUp = qwenModel.generate(recruiterFollowUpPrompt);
        conversation.add("招聘者AI评: " + recruiterFollowUp.trim());

        return conversation;
    }

    /**
     * 使用预设对话模板（降级方案）
     */
    private List<String> converseWithTemplate(Resume resume, JobPosting job) {
        System.out.println("║ [AI对话] 使用预设对话模板...");
        List<String> conversation = new ArrayList<>();

        // 招聘者AI提问
        conversation.add("招聘者AI问: 请问你在" + resume.getSkills().split("[,，、]")[0].trim() 
            + "方面有多少年经验？有没有相关的项目案例？");

        // 求职者AI回答
        conversation.add("求职者AI答: 我有" + resume.getYearsOfExperience() + "年的相关经验，" 
            + resume.getExperience());

        // 招聘者AI评价
        conversation.add("招聘者AI评: 候选人的经验与岗位要求基本匹配，" 
            + (resume.getYearsOfExperience() >= 3 ? "建议进一步面试了解细节。" : "但经验年限偏少，需要综合评估。"));

        return conversation;
    }

    /**
     * 生成对话摘要
     */
    private String generateSummary(List<String> conversation, int seekerScore, int recruiterScore) {
        return String.format("求职者AI评分%d分，招聘者AI评分%d分，双方完成%d轮对话",
            seekerScore, recruiterScore, conversation.size() / 2);
    }
}
