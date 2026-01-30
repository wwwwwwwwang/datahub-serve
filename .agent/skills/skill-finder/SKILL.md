---
name: skill-finder
description: 从 skills.sh 网站搜索、评估和安装适合项目的 AI Agent Skills，自动根据项目技术栈筛选最相关的技能并安装到 .agent/skills 目录。
---

# Skill Finder

从 [skills.sh](https://skills.sh/) 网站搜索、评估和安装适合项目的 AI Agent Skills。

## When to Use This Skill

- 需要为项目寻找适合的开发技能/最佳实践指南
- 想要增强 AI 助手在特定技术领域的能力
- 设置新项目时需要引入标准化的开发规范
- 需要查找特定技术栈（如 Spring Boot、React、Vue 等）的最佳实践

## Process

### Step 1: 分析项目技术栈

首先分析项目的技术栈，确定关键技术:

```bash
# 检查项目配置文件
# Java/Maven: pom.xml
# Java/Gradle: build.gradle
# Node.js: package.json
# Python: requirements.txt, pyproject.toml
```

关键信息提取:
- 编程语言 (Java, TypeScript, Python 等)
- 核心框架 (Spring Boot, Next.js, FastAPI 等)
- 数据库 (MySQL, PostgreSQL, MongoDB 等)
- 其他关键依赖 (Redis, Kafka, GraphQL 等)

### Step 2: 搜索 skills.sh

访问 skills.sh 并搜索相关技能:

```
https://skills.sh/
```

**按技术领域分类的推荐 skills:**

| 技术领域 | 推荐 Skills |
|---------|-------------|
| **API 设计** | `api-design-principles`, `openapi-to-typescript` |
| **数据库** | `sql-optimization-patterns`, `postgresql-table-design`, `database-schema-designer` |
| **架构** | `architecture-patterns`, `microservices-patterns` |
| **认证** | `auth-implementation-patterns`, `better-auth-best-practices` |
| **测试** | `webapp-testing`, `e2e-testing-patterns`, `javascript-testing-patterns` |
| **代码质量** | `code-review-excellence`, `code-reviewer`, `component-refactoring` |
| **文档** | `crafting-effective-readmes` |
| **CI/CD** | `github-actions-templates` |
| **调试** | `debugging-strategies`, `systematic-debugging` |
| **前端** | `vue-best-practices`, `react-best-practices`, `frontend-design` |
| **全栈** | `nextjs-app-router-patterns`, `nuxt` |

### Step 3: 评估 Skill 相关性

对每个候选 skill 评估:

1. **技术匹配度**: 是否与项目技术栈匹配
2. **实用性**: 是否解决项目实际需要的问题
3. **质量**: 内容是否全面、示例是否实用
4. **适用性**: 是否需要调整以适配项目特定技术

**评估模板:**
```markdown
### [Skill Name]
- **来源**: [repo-owner/repo-name]
- **功能**: [简短描述]
- **用处**: [与项目的关联]
- **优势**: [主要价值]
- **推荐级别**: 高度推荐 / 推荐 / 可选
```

### Step 4: 获取 Skill 内容

从 skills.sh 获取每个 skill 的详细内容:

```
https://skills.sh/[owner]/[repo]/[skill-name]
```

使用 `read_url_content` 工具读取页面内容，并使用 `view_content_chunk` 获取完整内容。

### Step 5: 安装 Skills

将 skills 安装到项目的 `.agent/skills/` 目录:

**目录结构:**
```
.agent/
└── skills/
    └── [skill-name]/
        └── SKILL.md
```

**SKILL.md 格式:**
```markdown
---
name: [skill-name]
description: [一句话描述]
source: [owner/repo]
---

# [Skill Title]

[完整的技能内容...]
```

### Step 6: 适配技术栈

重要: 在安装时需要根据项目技术栈调整 skill 内容:

| 原始技术 | 目标技术 | 调整内容 |
|---------|---------|---------|
| Python/FastAPI | Java/Spring Boot | 代码示例转换为 Java |
| PostgreSQL | MySQL | SQL 语法和特性调整 |
| Express.js | Spring Security | 认证实现方式调整 |
| TypeScript | Java | 类型系统和代码风格调整 |

## Skills 来源库

常用的 skills 仓库:

| 仓库 | 类型 | 示例 Skills |
|------|------|------------|
| `wshobson/agents` | 通用开发 | api-design-principles, sql-optimization-patterns, architecture-patterns |
| `anthropics/skills` | AI/工具 | skill-creator, pdf, mcp-builder |
| `vercel-labs/agent-skills` | Web 开发 | react-best-practices, web-design-guidelines |
| `antfu/skills` | 前端工具 | vue, vite, unocss, pnpm |
| `expo/skills` | React Native | building-native-ui, expo-deployment |
| `erquhart/agent-drafts` | 文档 | crafting-effective-readmes |

## 安装命令参考

如果 npx 可用，也可以尝试:
```bash
npx -y skills add https://github.com/[owner]/[repo] --skill [skill-name]
```

但由于该工具不稳定，推荐手动创建 SKILL.md 文件。

## Best Practices

1. **按需安装**: 只安装项目真正需要的 skills
2. **适配技术栈**: 将示例代码转换为项目使用的语言/框架
3. **保持更新**: 定期检查 skills.sh 获取更新
4. **自定义扩展**: 根据项目特点扩展 skill 内容
5. **团队共享**: 将 `.agent/skills` 提交到版本控制

## Example: 为 Spring Boot 项目安装 Skills

```markdown
## 推荐安装的 skills:

1. api-design-principles - API 设计规范
2. sql-optimization-patterns - SQL 优化 (适配 MySQL)  
3. architecture-patterns - 架构模式 (Clean/Hexagonal/DDD)
4. auth-implementation-patterns - 认证授权 (适配 Spring Security)
5. crafting-effective-readmes - README 编写指南

## 安装步骤:

1. 访问 skills.sh 获取每个 skill 的内容
2. 创建 .agent/skills/[skill-name]/SKILL.md
3. 将内容适配为 Java/Spring Boot 代码示例
4. 添加项目特定的最佳实践
```

## Checklist

安装 skills 时确认:

- [ ] 已分析项目技术栈
- [ ] 已在 skills.sh 搜索相关技能
- [ ] 已评估每个 skill 的相关性
- [ ] 已获取完整的 skill 内容
- [ ] 已创建 .agent/skills/ 目录结构
- [ ] 已适配代码示例到项目技术栈
- [ ] 向用户说明安装的 skills 及其用途
