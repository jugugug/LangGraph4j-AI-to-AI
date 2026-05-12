package org.example.atoademo.recruitment.model; // 声明这个类所在的包路径

// 导入 Java 序列化接口
import java.io.Serializable;

/**
 * 岗位数据模型 - 代表一个招聘者发布的岗位信息
 * 
 * 实现 Serializable 接口是因为 LangGraph4j 需要序列化状态对象
 */
public class JobPosting implements Serializable {

    // 序列化版本号
    private static final long serialVersionUID = 1L;
    
    // 岗位名称（如：高级Java开发工程师）
    private String title;
    
    // 公司名称
    private String companyName;
    
    // 公司规模（如：500-1000人）
    private String companySize;
    
    // 工作地点（如：北京、上海、远程）
    private String location;
    
    // 薪资范围（如：25K-40K）
    private String salaryRange;
    
    // 学历要求（如：本科及以上）
    private String educationRequired;
    
    // 工作经验要求（如：3年以上）
    private String experienceRequired;
    
    // 技能要求（如：Java, Spring Boot, 微服务）
    private String skillsRequired;
    
    // 岗位职责描述
    private String jobDescription;
    
    // 加分项（非必须但有更好）
    private String bonusPoints;

    /**
     * 无参构造函数
     */
    public JobPosting() {
    }

    /**
     * 全参构造函数
     */
    public JobPosting(String title, String companyName, String companySize,
                      String location, String salaryRange, String educationRequired,
                      String experienceRequired, String skillsRequired,
                      String jobDescription, String bonusPoints) {
        this.title = title;
        this.companyName = companyName;
        this.companySize = companySize;
        this.location = location;
        this.salaryRange = salaryRange;
        this.educationRequired = educationRequired;
        this.experienceRequired = experienceRequired;
        this.skillsRequired = skillsRequired;
        this.jobDescription = jobDescription;
        this.bonusPoints = bonusPoints;
    }

    /**
     * 将岗位信息转换为文本描述，方便 AI 阅读和理解
     * 
     * @return 岗位的文本描述
     */
    public String toText() {
        return String.format(
            "【招聘岗位】\n" +
            "岗位名称: %s\n" +
            "公司名称: %s\n" +
            "公司规模: %s\n" +
            "工作地点: %s\n" +
            "薪资范围: %s\n" +
            "学历要求: %s\n" +
            "经验要求: %s\n" +
            "技能要求: %s\n" +
            "岗位职责: %s\n" +
            "加分项: %s",
            title, companyName, companySize, location, salaryRange,
            educationRequired, experienceRequired, skillsRequired,
            jobDescription, bonusPoints
        );
    }

    // ==================== Getter 和 Setter 方法 ====================

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }

    public String getCompanySize() { return companySize; }
    public void setCompanySize(String companySize) { this.companySize = companySize; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getSalaryRange() { return salaryRange; }
    public void setSalaryRange(String salaryRange) { this.salaryRange = salaryRange; }

    public String getEducationRequired() { return educationRequired; }
    public void setEducationRequired(String educationRequired) { this.educationRequired = educationRequired; }

    public String getExperienceRequired() { return experienceRequired; }
    public void setExperienceRequired(String experienceRequired) { this.experienceRequired = experienceRequired; }

    public String getSkillsRequired() { return skillsRequired; }
    public void setSkillsRequired(String skillsRequired) { this.skillsRequired = skillsRequired; }

    public String getJobDescription() { return jobDescription; }
    public void setJobDescription(String jobDescription) { this.jobDescription = jobDescription; }

    public String getBonusPoints() { return bonusPoints; }
    public void setBonusPoints(String bonusPoints) { this.bonusPoints = bonusPoints; }
}
