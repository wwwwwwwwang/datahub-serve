---
name: crafting-effective-readmes
description: Create effective README documentation that answers questions your audience will have about your project.
source: erquhart/agent-drafts
---

# Crafting Effective READMEs

## Overview

READMEs answer questions your audience will have. Different audiences need different information - a contributor to an OSS project needs different context than future-you opening a config folder.

**Always ask: Who will read this, and what do they need to know?**

## Process

### Step 1: Identify the Task

Ask: "What README task are you working on?"

### Step 2: Task-Specific Questions

**Creating initial README:**
1. What type of project? (see Project Types below)
2. What problem does this solve in one sentence?
3. What's the quickest path to "it works"?
4. Anything notable to highlight?

**Adding a section:**
1. What needs documenting?
2. Where should it go in the existing structure?
3. Who needs this info most?

**Updating existing content:**
1. What changed?
2. Read current README, identify stale sections
3. Propose specific edits

**Reviewing/refreshing:**
1. Read current README
2. Check against actual project state (package.json, pom.xml, main files, etc.)
3. Flag outdated sections
4. Update "Last reviewed" date if present

### Step 3: Always Ask

After drafting, ask: "Anything else to highlight or include that I might have missed?"

## Project Types

### Backend API Project (like DataHub)

推荐结构:

```markdown
# 项目名称

简短描述 (1-2 句)

## 技术栈

| 类别 | 技术 | 版本 |
|------|------|------|
| 核心框架 | ... | ... |

## 项目结构

简要的目录结构说明

## 核心功能

### 🔐 模块1
- 功能点列表

### 📊 模块2
- 功能点列表

## 快速开始

### 环境要求
- 必需的依赖列表

### 本地开发

​```bash
# 最少必要的步骤
​```

### 访问地址
- API 文档地址等

## 配置说明

配置文件说明表格

## 部署

### 构建产物

​```bash
# 构建命令
​```

### 服务配置示例

## License
```

### OSS Project

- Banner/Logo (optional)
- Badges (build, coverage, npm version)
- One-liner description
- Key features (bullet list)
- Quick start (npm install, basic usage)
- Full documentation link
- Contributing guidelines
- License

### Personal/Internal Project

- What it does
- How to run it
- Key configuration
- Notes for future reference

## Essential Sections (All Types)

Every README needs at minimum:

1. **Name** - Self-explanatory title
2. **Description** - What + why in 1-2 sentences
3. **Usage** - How to use it (examples help)

## Style Guide

### Do's

- ✅ 使用表格展示结构化信息 (技术栈、配置等)
- ✅ 使用 emoji 增加可读性 (🔐📊🤖📱)
- ✅ 代码块要有语法高亮
- ✅ 命令示例要可直接复制运行
- ✅ 保持简洁，不要过度解释显而易见的内容

### Don'ts

- ❌ 不要写过长的段落
- ❌ 不要包含敏感信息 (API keys, passwords)
- ❌ 不要使用过时的信息
- ❌ 不要假设读者知道项目背景
- ❌ 不要在快速开始中包含太多步骤

## Common Mistakes

1. **Too much detail in quick start** - Get to "hello world" fast
2. **Outdated installation steps** - Keep in sync with actual requirements
3. **Missing prerequisites** - List all dependencies
4. **No examples** - Show, don't just tell
5. **Wall of text** - Use formatting, lists, code blocks

## README Checklist

- [ ] Title and one-line description
- [ ] Quick start that actually works
- [ ] Technology stack listed
- [ ] Prerequisites documented
- [ ] Configuration explained
- [ ] Key commands documented
- [ ] Contact/contributing info (for OSS)
- [ ] License (for OSS)
- [ ] No hardcoded secrets
- [ ] Code examples are syntax-highlighted
- [ ] All internal links work
- [ ] Screenshots for UI projects (if applicable)

## Resources

- [makeareadme.com](https://www.makeareadme.com/)
- [Awesome README](https://github.com/matiassingers/awesome-readme)
