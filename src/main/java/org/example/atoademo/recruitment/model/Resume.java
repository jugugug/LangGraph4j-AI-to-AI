package org.example.atoademo.recruitment.model; // 声明这个类所在的包路径

// 导入 Java 序列化接口
// LangGraph4j 的状态序列化器要求所有存储在状态中的对象必须实现 Serializable
import java.io.Serializable;

/**
 * 简历数据模型 - 代表一个求职者的完整简历信息
 * 
 * 这个类包含了求职者的所有关键信息
 * AI 会根据这些信息来评估岗位匹配度
 * 
 * 实现 Serializable 接口是因为 LangGraph4j 需要序列化状态对象
 */
public class Resume implements Serializable {

    // 序列化版本号，用于确保序列化和反序列化的兼容性
    private static final long serialVersionUID = 1L;
    
    // 求职者姓名
    private String name;
    
    // 年龄
    private int age;
    
    // 最高学历（如：本科、硕士、博士）
    private String education;
    
    // 毕业院校
    private String university;
    
    // 工作年限（单位：年）
    private int yearsOfExperience;
    
    // 技能列表（如：Java, Python, 微服务, Spring Boot）
    private String skills;
    
    // 工作经历摘要
    private String experience;
    
    // 期望薪资范围（如：25K-30K）
    private String expectedSalary;
    
    // 期望岗位类型（如：后端开发、前端开发、数据工程师）
    private String expectedPosition;
    
    // 自我评价 / 个人优势
    private String selfSummary;

    /**
     * 无参构造函数 - Spring 等框架需要
     */
    public Resume() {
    }

    /**
     * 全参构造函数
     */
    public Resume(String name, int age, String education, String university,
                  int yearsOfExperience, String skills, String experience,
                  String expectedSalary, String expectedPosition, String selfSummary) {
        this.name = name;
        this.age = age;
        this.education = education;
        this.university = university;
        this.yearsOfExperience = yearsOfExperience;
        this.skills = skills;
        this.experience = experience;
        this.expectedSalary = expectedSalary;
        this.expectedPosition = expectedPosition;
        this.selfSummary = selfSummary;
    }

    /**
     * 将简历转换为文本描述，方便 AI 阅读和理解
     * 
     * @return 简历的文本描述
     */
    public String toText() {
        return String.format(
            "【求职者简历】\n" +
            "姓名: %s\n" +
            "年龄: %d岁\n" +
            "学历: %s\n" +
            "毕业院校: %s\n" +
            "工作年限: %d年\n" +
            "技能: %s\n" +
            "工作经历: %s\n" +
            "期望薪资: %s\n" +
            "期望岗位: %s\n" +
            "自我评价: %s",
            name, age, education, university, yearsOfExperience,
            skills, experience, expectedSalary, expectedPosition, selfSummary
        );
    }

    // ==================== Getter 和 Setter 方法 ====================
    // 每个字段都有对应的 getter 和 setter 方法
    // getter 用于读取字段值，setter 用于设置字段值

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }

    public String getEducation() { return education; }
    public void setEducation(String education) { this.education = education; }

    public String getUniversity() { return university; }
    public void setUniversity(String university) { this.university = university; }

    public int getYearsOfExperience() { return yearsOfExperience; }
    public void setYearsOfExperience(int yearsOfExperience) { this.yearsOfExperience = yearsOfExperience; }

    public String getSkills() { return skills; }
    public void setSkills(String skills) { this.skills = skills; }

    public String getExperience() { return experience; }
    public void setExperience(String experience) { this.experience = experience; }

    public String getExpectedSalary() { return expectedSalary; }
    public void setExpectedSalary(String expectedSalary) { this.expectedSalary = expectedSalary; }

    public String getExpectedPosition() { return expectedPosition; }
    public void setExpectedPosition(String expectedPosition) { this.expectedPosition = expectedPosition; }

    public String getSelfSummary() { return selfSummary; }
    public void setSelfSummary(String selfSummary) { this.selfSummary = selfSummary; }
}
