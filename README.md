# Prompt Lab：Prompt 自动化工程平台

> 录入 Prompt 模板 + 测试集 → 多模型并发跑批 → 自动评估 → 生成对比报告
> 技术栈：Spring Boot 3 + Redis（任务队列）+ DeepSeek/通义/豆包 API + 简单 HTML 前端

## 解决什么问题

大多数人调 Prompt 是"改一句 → 手动测 → 改一句"，没有量化：
- 这次改 Prompt 到底变好还是变坏？
- 同一个测试集，豆包 vs DeepSeek 谁答得好？
- 改了 10 版 Prompt，哪版命中率最高？

本项目把"调 Prompt"变成**可量化的工程化流程**。

## MVP 功能（7 天）

### API
| 方法 | 路径 | 功能 |
|---|---|---|
| POST | `/api/prompts` | 创建 Prompt 模板（名称 + 模板文本 + 变量占位符） |
| GET | `/api/prompts` | 列出所有 Prompt 版本 |
| GET | `/api/prompts/{id}` | 查看某个 Prompt |
| POST | `/api/testsets` | 创建测试集（JSONL：每行 {"input": "...", "expected": "..."}） |
| POST | `/api/eval/run` | 触发批量评测（Prompt + 测试集 + 模型列表）→ 返回 evalId |
| GET | `/api/eval/{id}` | 查评测状态和结果 |
| GET | `/api/eval/{id}/report.md` | 导出 Markdown 对比报告 |

### 评估器
1. **JSON Schema 校验**：输出能不能被解析？
2. **关键词覆盖率**：expected 里的关键词出现在输出里的比例
3. **LLM-as-judge**：用另一个模型当裁判，"你觉得这两个回答哪个好"

### 技术亮点（面试讲）
- 多模型并发跑批：CompletableFuture + 线程池 + 令牌桶限流，429 自动指数退避
- Prompt 版本 diff 追踪：每次改动自动 diff，跑同一测试集 → 命中率曲线看效果
- 异步任务队列：Redis 存任务状态和中间结果

## 项目结构
```
prompt-lab/
├── pom.xml                    # Spring Boot 3.4.1
├── README.md
├── start.bat                  # 双击启动
├── src/main/java/.../promptlab/
│   ├── PromptLabApplication.java
│   ├── controller/PromptController.java
│   ├── controller/EvalController.java
│   ├── service/ModelCaller.java      # 多模型统一调用（策略模式）
│   ├── service/EvalService.java      # 三层评估器
│   ├── service/ReportService.java    # Markdown 报告
│   ├── repository/PromptRepository.java
│   ├── repository/EvalRepository.java
│   ├── entity/Prompt.java
│   ├── entity/TestSet.java
│   ├── entity/EvalRun.java
│   ├── entity/EvalResult.java
│   └── dto/...
└── src/main/resources/
    └── application.yml
```
