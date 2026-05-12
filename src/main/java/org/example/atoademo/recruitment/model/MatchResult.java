package org.example.atoademo.recruitment.model; // 声明这个类所在的包路径

// 导入 Java 序列化接口
import java.io.Serializable;

/**
 * 匹配结果数据模型 - 代表 AI-to-AI 匹配的最终结果
 * 
 * 实现 Serializable 接口是因为 LangGraph4j 需要序列化状态对象
 */
public class MatchResult implements Serializable {

    // 序列化版本号
    private static final long serialVersionUID = 1L;
    
    // 匹配状态枚举
    // PENDING: 待处理
    // SEEKER_INTERESTED: 求职者AI感兴趣，已投递
    // SEEKER_REJECTED: 求职者AI认为不匹配，未投递
    // RECRUITER_SHORTLISTED: 招聘者AI初筛通过
    // RECRUITER_REJECTED: 招聘者AI初筛未通过
    // CONVERSATION_COMPLETED: AI对话完成
    // MATCHED: 匹配成功，建议进入面试
    // NOT_MATCHED: 匹配失败
    private String status;
    
    // 求职者AI的匹配评分（0-100）
    private int seekerScore;
    
    // 求职者AI的评估理由
    private String seekerReason;
    
    // 招聘者AI的匹配评分（0-100）
    private int recruiterScore;
    
    // 招聘者AI的评估理由
    private String recruiterReason;
    
    // AI对话摘要
    private String conversationSummary;
    
    // 最终推荐（是否建议进入面试）
    private boolean recommended;
    
    // 最终推荐理由
    private String recommendationReason;

    /**
     * 无参构造函数
     */
    public MatchResult() {
        this.status = "PENDING"; // 默认状态为待处理
    }

    /**
     * 将匹配结果转换为文本报告
     * 
     * @return 匹配结果的文本报告
     */
    public String toReport() {
        return String.format(
            "╔══════════════════════════════════════════╗\n" +
            "║         AI-to-AI 招聘匹配报告            ║\n" +
            "╠══════════════════════════════════════════╣\n" +
            "║ 匹配状态: %-30s║\n" +
            "║ 求职者AI评分: %-27d║\n" +
            "║ 求职者AI理由: %-27s║\n" +
            "║ 招聘者AI评分: %-27d║\n" +
            "║ 招聘者AI理由: %-27s║\n" +
            "║ 对话摘要: %-30s║\n" +
            "║ 最终推荐: %-30s║\n" +
            "║ 推荐理由: %-30s║\n" +
            "╚══════════════════════════════════════════╝",
            status, seekerScore, truncate(seekerReason, 27),
            recruiterScore, truncate(recruiterReason, 27),
            truncate(conversationSummary, 30),
            recommended ? "✓ 建议进入面试" : "✗ 不建议进入面试",
            truncate(recommendationReason, 27)
        );
    }

    /**
     * 截断过长的字符串，确保报告格式整齐
     */
    private String truncate(String str, int maxLen) {
        if (str == null) return "无";
        return str.length() > maxLen ? str.substring(0, maxLen - 2) + ".." : str;
    }

    // ==================== Getter 和 Setter 方法 ====================

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public int getSeekerScore() { return seekerScore; }
    public void setSeekerScore(int seekerScore) { this.seekerScore = seekerScore; }

    public String getSeekerReason() { return seekerReason; }
    public void setSeekerReason(String seekerReason) { this.seekerReason = seekerReason; }

    public int getRecruiterScore() { return recruiterScore; }
    public void setRecruiterScore(int recruiterScore) { this.recruiterScore = recruiterScore; }

    public String getRecruiterReason() { return recruiterReason; }
    public void setRecruiterReason(String recruiterReason) { this.recruiterReason = recruiterReason; }

    public String getConversationSummary() { return conversationSummary; }
    public void setConversationSummary(String conversationSummary) { this.conversationSummary = conversationSummary; }

    public boolean isRecommended() { return recommended; }
    public void setRecommended(boolean recommended) { this.recommended = recommended; }

    public String getRecommendationReason() { return recommendationReason; }
    public void setRecommendationReason(String recommendationReason) { this.recommendationReason = recommendationReason; }
}
