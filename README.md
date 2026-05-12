# LangGraph4j 入门示例 - AI-to-AI 招聘平台

[![Java](https://img.shields.io/badge/Java-17-orange)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.0.6-brightgreen)](https://spring.io/projects/spring-boot)
[![LangGraph4j](https://img.shields.io/badge/LangGraph4j-1.6.0--rc2-blue)](https://github.com/bsorrentino/langgraph4j)
[![LangChain4j](https://img.shields.io/badge/LangChain4j-0.36.2-purple)](https://github.com/langchain4j/langchain4j)

本项目是一个基于 **LangGraph4j** 和 **LangChain4j** 的 Java 入门学习项目，通过 Spring Boot 构建，包含两部分内容：

1. **LangGraph4j 学习示例（示例 1~5）**：由浅入深的 5 个示例，帮助零基础的开发者快速掌握 LangGraph4j 的核心概念——状态（State）、节点（Node）、边（Edge）和状态图（StateGraph）。
2. **AI-to-AI 招聘平台 Demo（示例 6）**：一个完整的多 Agent 协作工作流演示，也是本项目的核心创意与最终目标。

> **给学习者的提示**：如果你之前没有接触过 LangGraph4j，建议按照示例 1→2→3→4→5 的顺序阅读代码，每个示例都建立在前一个示例的基础上。示例 6 是这些技术的综合应用，展示了如何用 LangGraph4j 构建一个真实的 AI Agent 协作系统。

---

## 目录

- [项目概述](#项目概述)
- [技术栈](#技术栈)
- [快速开始](#快速开始)
- [核心概念](#核心概念)
- [六大示例详解](#六大示例详解)
  - [示例1：简单顺序流程](#示例1简单顺序流程)
  - [示例2：条件分支流程](#示例2条件分支流程)
  - [示例3：循环与重试机制](#示例3循环与重试机制)
  - [示例4：并行执行机制](#示例4并行执行机制)
  - [示例5：通义千问 AI 模型集成](#示例5通义千问-ai-模型集成)
  - [示例6：AI-to-AI 招聘平台](#示例6ai-to-ai-招聘平台)
- [项目结构](#项目结构)
- [配置说明](#配置说明)
- [许可证](#许可证)

---

## 为什么做 AI-to-AI 招聘平台？

### 现有产品的痛点

以 Boss 直聘为代表的招聘平台，求职者和招聘者都面临着高昂的时间与机会成本困境：

- **求职者**：必须大量海投简历，精投定投几乎没有意义。因为招聘者不一定看，看了也不一定回，回了也不一定过筛，过筛也不一定要你。求职者只能用海投的方式来平衡高昂的时间成本。
- **招聘者**：面对海量简历，必须一个个去筛选。即便用一些硬性条件（如学历）过滤，也不一定能找到合适的候选人。找到了还行的候选人，也不一定能招到——因为求职者同时在大量海投，可能已经被别的公司招走。

**结果**：很多人花几个月甚至一年才能找到合适的工作或候选人。人们的时间被大幅度浪费。

### AI-to-AI 的解决思路

让 AI 代替人类完成招聘流程中重复、低效的环节：

1. **求职者**只需上传简历，让自己的 AI Agent 了解个人信息和能力范围。
2. **求职者的 AI** 主动搜索匹配的岗位并投递，代替人工海投。
3. **招聘者**只需发布岗位要求，让自己的 AI Agent 负责简历筛选。
4. **招聘者的 AI** 筛选通过后，与求职者的 AI 进行深度沟通，交换关键信息。
5. **双方 AI 完成匹配**后，把结果反馈给人类，快速进入面试或其他招聘流程。

### 我们的目标

传统招聘软件以"用户使用时长"为指标，导致人们的时间被无限消耗。我们要做的是**给人们节约时间**——让用户有更多时间去创造、去休息、去好好品尝一杯奶茶，去好好吃一顿麦当劳。

> 灵感来源于 [心识宇宙](https://www.mindverse.ai/) 的 Second Me 理念：让 AI 成为人类的延伸，替人完成繁琐的事务性工作。

---

## 项目概述

本项目包含 **5 个 LangGraph4j 学习示例** + **1 个 AI-to-AI 招聘平台 Demo**：

| 示例 | 主题 | 核心能力 | 学习建议 |
|------|------|----------|----------|
| 示例1 | 简单顺序流程 | 基础节点与边的连接 | 零基础入门 |
| 示例2 | 条件分支流程 | `addConditionalEdges` 条件路由 | 理解分支逻辑 |
| 示例3 | 循环与重试机制 | 状态循环、重试计数 | 掌握循环控制 |
| 示例4 | 并行执行机制 | 多节点并行、异步执行 | 学习异步编程 |
| 示例5 | 通义千问 AI 集成 | LangChain4j + 阿里云 DashScope | 接入大模型 |
| **示例6** | **AI-to-AI 招聘平台** | **完整的多 Agent 协作工作流** | **综合实战** |

> **学习路径建议**：按 1→2→3→4→5→6 的顺序阅读。前 5 个示例是"LangGraph4j 语法课"，示例 6 是"毕业设计"。每个示例的代码都有详细的中文注释，建议直接阅读源码配合本 README 理解。

---

## 技术栈

- **Java 17** - 编程语言
- **Spring Boot 4.0.6** - 应用框架
- **LangGraph4j 1.6.0-rc2** - 有状态工作流引擎
- **LangChain4j 0.36.2** - LLM 应用开发框架
- **LangChain4j DashScope 0.36.2** - 阿里云通义千问集成
- **Maven** - 构建工具

---

## 快速开始

### 1. 克隆项目

```bash
git clone <your-repo-url>
cd atoademo
```

### 2. 配置 API Key（可选，用于 AI 示例）

如果你希望运行示例5和示例6的 AI 功能，需要配置通义千问的 API Key：

**方式一：环境变量（推荐）**
```bash
export DASHSCOPE_API_KEY=your-api-key-here
```

**方式二：配置文件**
编辑 `src/main/resources/application.properties`：
```properties
dashscope.api-key=your-api-key-here
```

> 获取 API Key：[阿里云 DashScope 控制台](https://dashscope.console.aliyun.com/)

### 3. 编译运行

```bash
./mvnw spring-boot:run
```

或 Windows：
```bash
mvnw.cmd spring-boot:run
```

---

## 核心概念

LangGraph4j 的四大核心概念：

### 1. State（状态）
节点之间共享的数据容器，相当于工作流中的"背包"。所有节点都可以读取和更新状态。

```java
public class SimpleState extends AgentState {
    public static final String INPUT_KEY = "input";
    public static final String LAST_NODE_KEY = "lastNode";
    // ...
}
```

### 2. Node（节点）
执行具体任务的处理单元，相当于"处理站"。节点接收当前状态，执行逻辑，返回状态更新。

```java
public class SimpleNode implements NodeAction<SimpleState> {
    @Override
    public Map<String, Object> apply(SimpleState state) {
        // 处理逻辑...
        return Map.of("key", "value"); // 返回状态更新
    }
}
```

### 3. Edge（边）
定义节点之间的连接关系，相当于"路径"。

```java
stateGraph
    .addEdge(START, "nodeA")      // 从入口到 nodeA
    .addEdge("nodeA", "nodeB")    // 从 nodeA 到 nodeB
    .addEdge("nodeB", END);        // 从 nodeB 到出口
```

### 4. StateGraph（状态图）
将节点和边组织起来的容器，编译后生成可执行的工作流应用。

```java
var app = stateGraph.compile();
var result = app.invoke(initialData).get();
```

---

## 六大示例详解

### 示例1：简单顺序流程

**流程图：**
```
START → start → process → end → END
```

**特点：** 线性执行，没有分支，从起点到终点一路执行。

**代码位置：** `AtoademoApplication.runSimpleGraph()`

---

### 示例2：条件分支流程

**流程图：**
```
START → validator ─┬──→ success → END
                   └──→ failure → END
```

**特点：** 根据验证结果决定走哪条路径。使用 `addConditionalEdges` 实现条件路由。

**代码位置：** `AtoademoApplication.runConditionalGraph()`

---

### 示例3：循环与重试机制

**流程图：**
```
START → dataValidator ─┬──→ dataProcessor → END
                       │
                       └──→ userDecision ─┬──→ dataInput → dataValidator
                                          └──→ END
```

**特点：** 支持循环重试，直到数据有效或用户选择退出。展示了如何使用状态实现循环逻辑。

**代码位置：** `AtoademoApplication.runLoopRetryGraph()`

---

### 示例4：并行执行机制

**流程图：**
```
START → [开始] ─┬──→ [任务A] ──┐
                ├──→ [任务B] ──┼──→ [汇总] → END
                └──→ [任务C] ──┘
```

**特点：**
- 任务 A、B、C 并行执行，互不等待
- 所有任务完成后，才会执行汇总节点
- 总耗时接近最长任务的耗时，而非三个任务之和

**关键实现：** 使用 `AsyncNodeAction` 直接实现异步节点，无需 `node_async()` 包装。

**代码位置：** `AtoademoApplication.runParallelGraph()`

---

### 示例5：通义千问 AI 模型集成

**流程图：**
```
START → [通义千问] → END
```

**特点：**
- 集成阿里云通义千问（Qwen）大语言模型
- 通过 LangChain4j 的 `ChatLanguageModel` 接口调用
- 支持模型配置和 API Key 管理

**代码位置：** `AtoademoApplication.runQwenGraph()`

---

### 示例6：AI-to-AI 招聘平台（核心 Demo）

> **注意**：这是本项目的**核心创意与最终目标**，前 5 个示例都是为理解这个 Demo 而设计的学习阶梯。

**流程图：**
```
START → [求职者AI评估] ─┬──(投递)──→ [招聘者AI筛选] ─┬──(通过)──→ [AI对话] → END
                        │                            │
                        └──(不投递)──→ END           └──(未通过)──→ END
```

**完整流程：**
1. **算法推送岗位** → 给求职者AI推荐岗位列表
2. **求职者AI评估** → 评估匹配度，决定是否投递（60分以上投递）
3. **招聘者AI筛选** → 筛选简历，决定是否通过初筛（65分以上通过）
4. **AI深度对话** → 双方AI进行多轮对话，深入了解
5. **生成匹配报告** → 综合评分，给出最终推荐

**核心特性：**
- **双 AI Agent 协作**：求职者AI和招聘者AI各自独立决策
- **AI + 规则降级**：优先使用 AI 模型评估，失败时自动降级为规则算法
- **状态驱动**：所有数据通过 `RecruitmentState` 在节点间传递
- **可视化报告**：生成格式化的匹配结果报告

**数据模型：**
- `Resume` - 求职者简历
- `JobPosting` - 招聘岗位
- `MatchResult` - 匹配结果报告

**与前 5 个示例的关系：**

| 示例 | 对应 Demo 中的技术点 |
|------|---------------------|
| 示例1（顺序流程） | `RecruitmentState` 在节点间的传递 |
| 示例2（条件分支） | 求职者AI是否投递、招聘者AI是否通过初筛 |
| 示例3（循环重试） | 对多个岗位逐一执行匹配流程 |
| 示例4（并行执行） | AI 模型调用与规则评估的异步执行 |
| 示例5（AI 集成） | 通义千问模型在三个招聘节点中的调用 |

**代码位置：** `AtoademoApplication.runRecruitmentGraph()`

---

## 项目结构

```
atoademo/
├── src/main/java/org/example/atoademo/
│   ├── AtoademoApplication.java          # 主应用类，包含6个示例
│   ├── config/
│   │   └── DashScopeConfig.java          # 通义千问模型配置
│   ├── state/
│   │   └── SimpleState.java              # 基础状态类
│   ├── node/
│   │   ├── SimpleNode.java               # 基础节点
│   │   ├── ValidatorNode.java            # 验证节点
│   │   ├── DataValidatorNode.java        # 数据验证节点
│   │   ├── DataProcessorNode.java        # 数据处理节点
│   │   ├── UserDecisionNode.java         # 用户决策节点
│   │   ├── DataInputNode.java            # 数据输入节点
│   │   ├── ParallelTaskNode.java         # 并行任务节点
│   │   ├── SummaryNode.java              # 汇总节点
│   │   └── QwenNode.java                 # 通义千问节点
│   ├── edge/
│   │   └── ConditionalEdge.java          # 条件边
│   └── recruitment/                      # AI-to-AI 招聘平台
│       ├── model/
│       │   ├── Resume.java               # 简历模型
│       │   ├── JobPosting.java           # 岗位模型
│       │   └── MatchResult.java          # 匹配结果模型
│       ├── state/
│       │   └── RecruitmentState.java     # 招聘流程状态
│       └── node/
│           ├── SeekerEvaluateNode.java   # 求职者AI评估节点
│           ├── RecruiterScreenNode.java  # 招聘者AI筛选节点
│           └── AIConversationNode.java   # AI对话节点
├── src/main/resources/
│   └── application.properties            # 配置文件
├── pom.xml                               # Maven 配置
└── README.md                             # 本文件
```

---

## 配置说明

### application.properties

```properties
# 通义千问 API Key 配置
dashscope.api-key=your-api-key-here
```

### DashScopeConfig.java

配置类支持以下模型：
- `qwen-turbo` - 速度快，性价比高
- `qwen-plus` - 能力更强，速度稍慢
- `qwen-max` - 能力最强
- `qwen-long` - 长文本支持

```java
@Bean
public ChatLanguageModel qwenChatModel() {
    return QwenChatModel.builder()
            .apiKey(dashScopeApiKey)
            .modelName("qwen-turbo")
            .build();
}
```

---

## 许可证

本项目仅供学习参考使用。

---

## 相关链接

- [LangGraph4j GitHub](https://github.com/bsorrentino/langgraph4j)
- [LangChain4j GitHub](https://github.com/langchain4j/langchain4j)
- [阿里云 DashScope](https://dashscope.console.aliyun.com/)
- [Spring Boot 官方文档](https://spring.io/projects/spring-boot)
