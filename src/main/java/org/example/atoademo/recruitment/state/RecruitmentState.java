package org.example.atoademo.recruitment.state; // 声明这个类所在的包路径

// 导入 LangGraph4j 的 AgentState 基类
import org.bsc.langgraph4j.state.AgentState;

// 导入我们的数据模型
import org.example.atoademo.recruitment.model.Resume;
import org.example.atoademo.recruitment.model.JobPosting;
import org.example.atoademo.recruitment.model.MatchResult;

// 导入 Java 标准库
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 招聘平台状态类 - 在 AI-to-AI 招聘流程中传递共享数据
 * 
 * 这个状态类是整个招聘流程的"背包"
 * 它携带了求职者信息、岗位信息、匹配结果等所有需要的数据
 * 
 * 流程中的每个节点都可以读取和更新这个状态
 * 
 * 状态流转过程：
 * 1. 算法推送岗位 → 状态中有了岗位列表
 * 2. 求职者AI评估 → 状态中有了求职者评分和决策
 * 3. 招聘者AI筛选 → 状态中有了招聘者评分和决策
 * 4. AI对话 → 状态中有了对话记录和摘要
 * 5. 生成结果 → 状态中有了最终的匹配结果
 */
public class RecruitmentState extends AgentState {

    // ==================== 状态键常量 ====================
    // 定义状态中各个数据项的键（Key）

    // 求职者简历
    public static final String RESUME_KEY = "resume";
    // 推荐的岗位列表
    public static final String RECOMMENDED_JOBS_KEY = "recommendedJobs";
    // 当前正在评估的岗位索引
    public static final String CURRENT_JOB_INDEX_KEY = "currentJobIndex";
    // 求职者AI对当前岗位的评分
    public static final String SEEKER_SCORE_KEY = "seekerScore";
    // 求职者AI的评估理由
    public static final String SEEKER_REASON_KEY = "seekerReason";
    // 求职者AI是否决定投递
    public static final String SEEKER_WILL_APPLY_KEY = "seekerWillApply";
    // 招聘者AI对简历的评分
    public static final String RECRUITER_SCORE_KEY = "recruiterScore";
    // 招聘者AI的评估理由
    public static final String RECRUITER_REASON_KEY = "recruiterReason";
    // 招聘者AI是否通过初筛
    public static final String RECRUITER_SHORTLISTED_KEY = "recruiterShortlisted";
    // AI对话历史（消息列表）
    public static final String CONVERSATION_KEY = "conversation";
    // AI对话摘要
    public static final String CONVERSATION_SUMMARY_KEY = "conversationSummary";
    // 最终匹配结果
    public static final String MATCH_RESULT_KEY = "matchResult";
    // 当前阶段（用于流程控制）
    public static final String CURRENT_PHASE_KEY = "currentPhase";

    /**
     * 构造函数
     * 
     * @param initData 初始数据
     */
    public RecruitmentState(Map<String, Object> initData) {
        super(initData);
    }

    // ==================== 便捷方法 ====================
    // 这些方法封装了从状态中获取数据的逻辑，使用更方便

    /**
     * 获取求职者简历
     */
    public Resume getResume() {
        return (Resume) value(RESUME_KEY).orElse(null);
    }

    /**
     * 获取推荐的岗位列表
     */
    @SuppressWarnings("unchecked")
    public List<JobPosting> getRecommendedJobs() {
        Object jobs = value(RECOMMENDED_JOBS_KEY).orElse(null);
        if (jobs == null) {
            return new ArrayList<>(); // 如果没有岗位列表，返回空列表
        }
        return (List<JobPosting>) jobs;
    }

    /**
     * 获取当前正在评估的岗位索引
     */
    public int getCurrentJobIndex() {
        Object index = value(CURRENT_JOB_INDEX_KEY).orElse(0);
        return (Integer) index;
    }

    /**
     * 获取当前正在评估的岗位
     */
    public JobPosting getCurrentJob() {
        List<JobPosting> jobs = getRecommendedJobs();
        int index = getCurrentJobIndex();
        if (index < jobs.size()) {
            return jobs.get(index);
        }
        return null;
    }

    /**
     * 获取求职者AI评分
     */
    public int getSeekerScore() {
        Object score = value(SEEKER_SCORE_KEY).orElse(0);
        return (Integer) score;
    }

    /**
     * 获取求职者AI评估理由
     */
    public String getSeekerReason() {
        return (String) value(SEEKER_REASON_KEY).orElse("");
    }

    /**
     * 求职者AI是否决定投递
     */
    public boolean isSeekerWillApply() {
        Object willApply = value(SEEKER_WILL_APPLY_KEY).orElse(false);
        return (Boolean) willApply;
    }

    /**
     * 获取招聘者AI评分
     */
    public int getRecruiterScore() {
        Object score = value(RECRUITER_SCORE_KEY).orElse(0);
        return (Integer) score;
    }

    /**
     * 获取招聘者AI评估理由
     */
    public String getRecruiterReason() {
        return (String) value(RECRUITER_REASON_KEY).orElse("");
    }

    /**
     * 招聘者AI是否通过初筛
     */
    public boolean isRecruiterShortlisted() {
        Object shortlisted = value(RECRUITER_SHORTLISTED_KEY).orElse(false);
        return (Boolean) shortlisted;
    }

    /**
     * 获取AI对话历史
     */
    @SuppressWarnings("unchecked")
    public List<String> getConversation() {
        Object conv = value(CONVERSATION_KEY).orElse(null);
        if (conv == null) {
            return new ArrayList<>();
        }
        return (List<String>) conv;
    }

    /**
     * 获取AI对话摘要
     */
    public String getConversationSummary() {
        return (String) value(CONVERSATION_SUMMARY_KEY).orElse("");
    }

    /**
     * 获取匹配结果
     */
    public MatchResult getMatchResult() {
        return (MatchResult) value(MATCH_RESULT_KEY).orElse(null);
    }

    /**
     * 获取当前阶段
     */
    public String getCurrentPhase() {
        return (String) value(CURRENT_PHASE_KEY).orElse("INIT");
    }

    /**
     * 通用获取方法
     */
    public Object get(String key) {
        return value(key).orElse(null);
    }
}
