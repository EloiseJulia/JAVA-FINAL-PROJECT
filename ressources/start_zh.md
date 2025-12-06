# 餐厅预订系统 - 入门指南 🚀

**重要：** 在开始项目之前，请完整阅读此文件。

---

## 📋 快速概述

您将：

1. ✅ 接受 Gitee 邀请（48 小时内）
2. ✅ 克隆项目仓库
3. ✅ 创建您的个人分支（您的学号）
4. ✅ 设计您的系统（先在纸上！）
5. ✅ 实现您的解决方案
6. ✅ 彻底测试
7. ✅ 记录您的工作
8. ✅ 推送您完成的工作

---

## 🎯 分步说明

### 步骤 1：接受 Gitee 邀请 ⏰

**截止日期：收到邀请后 48 小时内**

1. 点击邀请链接
2. 接受邀请加入项目仓库

⚠️ **关键：** 如果您在 48 小时内不接受，您将失去分数！

---

### 步骤 2：克隆仓库 💻

接受邀请后：

```bash
# 克隆项目仓库
git clone git@gitee.com:professor_baptiste/java-final-project.git

# 进入仓库文件夹
cd java-final-project
```

**注意：** `java-final-project` 是 Git 仓库。您的 Spring Boot 项目将在此文件夹内创建。

---

### 步骤 3：创建您的个人分支 🌿

**重要：** 每个学生必须在自己以学号命名的分支上工作。

```bash
# 创建并切换到您的分支（替换为您的实际学号）
git checkout -b YOUR-STUDENT-ID

# 示例：如果您的学号是 "202300000"
git checkout -b 202300000
```

**分支命名规则：**

- ✅ 仅使用您的学号
- ✅ 无前缀，无后缀，只有 ID
- ❌ 不是 `student-202300000` 或 `202300000-final`

---

### 步骤 4：创建您的 Spring Boot 项目 💪

**选项 A：使用 Spring Initializr（推荐）**

1. 访问 [https://start.spring.io/](https://start.spring.io/)
2. 配置：
   - 项目：Maven
   - 语言：Java
   - Spring Boot：3.x（最新稳定版）
   - Group：`com.restaurant`
   - Artifact：`reservation-api`
   - 打包：Jar
   - Java：21
3. 添加依赖：
   - Spring Web
   - Spring Data JPA
   - H2 Database
   - Validation
4. 生成并下载
5. 解压到您的仓库文件夹

**选项 B：使用 IDE**

在您的 IDE 中使用相同配置创建新的 Spring Boot 项目。

---

### 步骤 5：在编码之前先设计！📝

**停止！暂时不要编写任何代码。**

在接触键盘之前：

1. **绘制您的实体图**

   - 您需要哪些实体？
   - 关系是什么？
   - 每个实体有哪些字段？

2. **规划您的 API**

   - 您将创建哪些端点？
   - 使用什么 HTTP 方法？
   - 使用什么请求/响应格式？

3. **思考业务规则**
   - 如何防止重复预订？
   - 如何检查可用性？
   - 哪些状态转换是有效的？

**如果您无法绘制它，您就无法构建它。**

---

### 步骤 6：定期提交！📝

**🔴 关键：您的提交是您成绩的一部分（15 分）！**

### 为什么提交很重要

Baptiste 教授将审查：

- ✅ 您的提交频率（建议至少 10 次提交）
- ✅ 您的提交消息（必须使用英语）
- ✅ 通过提交看到的项目演进

### 良好的提交实践

```bash
# 创建实体类后
git add .
git commit -m "Add Restaurant and Table entities with JPA mapping"

# 实现服务后
git add .
git commit -m "Implement ReservationService with availability check"

# 修复错误后
git add .
git commit -m "Fix double-booking validation in createReservation"

# 添加异常处理后
git add .
git commit -m "Add GlobalExceptionHandler for custom exceptions"
```

### 提交消息规则

**✅ 良好的提交消息（英语）：**

- `"Add Restaurant entity with validation"`
- `"Implement availability checking logic"`
- `"Fix bug in time slot overlap detection"`
- `"Add DTOs for reservation requests"`
- `"Create GlobalExceptionHandler"`

**❌ 糟糕的提交消息：**

- `"update"`（不描述性）
- `"添加代码"`（不是英语）
- `"asdfasdf"`（无意义）
- `"final"`（不描述性）
- `"changes"`（太模糊）

### 应该多久提交一次？

**在以下情况后提交：**

- ✅ 创建新类
- ✅ 实现功能
- ✅ 修复错误
- ✅ 添加验证
- ✅ 任何工作检查点

**经验法则：** 如果您完成了有意义且有效的工作，就提交它！

---

### 步骤 7：将您的工作推送到 Gitee 🚀

每次编码会话后，推送您的提交：

```bash
# 检查您在哪个分支上
git branch

# 将您的分支推送到 Gitee
git push origin YOUR-STUDENT-ID

# 示例：
git push origin 202300000
```

**频繁推送：**

- 工作时至少每天一次
- 完成主要功能后
- 休息前
- 一天结束时

---

### 步骤 8：创建您的 README.md 📄

您的项目必须包含一个 README.md，其中包含：

```markdown
# 餐厅预订 API

## 作者

- 姓名：[您的姓名]
- 学号：[您的 ID]

## 项目描述

简要描述您的 API 的功能。

## 如何运行

1. 克隆仓库
2. 导航到项目文件夹
3. 运行：`mvn spring-boot:run`
4. API 可在以下地址访问：http://localhost:8080

## API 端点

### 餐厅

| 方法 | 端点              | 描述           |
| ---- | ----------------- | -------------- |
| GET  | /api/restaurants  | 获取所有餐厅   |
| ...  | ...               | ...            |

### 预订

| 方法 | 端点              | 描述       |
| ---- | ----------------- | ---------- |
| POST | /api/reservations | 创建预订   |
| ...  | ...               | ...        |

## 设计决策

解释您的关键架构选择：

- 为什么您以这种方式构建实体？
- 可用性检查如何工作？
- 您实现了什么状态流程？

## 挑战与解决方案

您遇到了什么问题以及如何解决它们？
```

---

## ⚠️ 重要警告

### 1. 永远不要在 `main` 分支上工作 ❌

```bash
# ❌ 错误 - 不要这样做！
git checkout main
git commit -m "my changes"

# ✅ 正确 - 始终在您的分支上工作
git checkout 202300000
git commit -m "Add ReservationService"
```

### 2. 不要忘记 .gitignore 📋

创建一个 `.gitignore` 文件：

```gitignore
# Maven
target/
*.jar

# IDE
.idea/
*.iml
.vscode/
.DS_Store

# Build
build/
out/

# Logs
*.log
```

### 3. 提交消息必须使用英语 🇬🇧

**为什么？** 专业软件开发使用英语。

### 4. 不要等到最后一天 ⏰

**❌ 不好：**

```
第 1-6 天：[无提交]
第 7 天："完成项目"（1 次提交）
```

**✅ 好：**

```
第 1 天："Initial Spring Boot setup"
第 1 天："Add entity classes"
第 2 天："Implement repositories"
第 2 天："Add RestaurantService"
第 3 天："Add ReservationService with validation"
...
第 7 天："Final testing and documentation"
```

---

## 🎯 完整工作流示例

```bash
# 第 1 天：设置
git clone [repository-url]
cd java-final-project
git checkout -b 202300000

# 创建 Spring Boot 项目
# 添加到 .gitignore
git add .
git commit -m "Initial Spring Boot project setup"
git push origin 202300000

# 第 2 天：实体
# 创建 Restaurant.java, Table.java 等
git add .
git commit -m "Add core entity classes with JPA mapping"
git push origin 202300000

# 第 3 天：仓库和服务
# 创建仓库和业务逻辑
git add .
git commit -m "Implement ReservationService with availability check"
git push origin 202300000

# 第 4 天：控制器和 DTO
# 创建 API 端点
git add .
git commit -m "Add ReservationController with full CRUD"
git push origin 202300000

# 第 5 天：异常处理
git add .
git commit -m "Add GlobalExceptionHandler and custom exceptions"
git push origin 202300000

# 第 6 天：测试和完善
# 创建 api-tests.http
git add .
git commit -m "Add comprehensive API tests"
git push origin 202300000

# 第 7 天：文档
# 编写 README.md
git add .
git commit -m "Add complete README documentation"
git push origin 202300000
```

---

## 📊 与 Git 相关的评分（总分 15 分）

**Git 工作流和版本控制：15 分**

- **提交频率：**

  - 10+ 次提交：满分
  - 7-9 次提交：部分分数
  - 4-6 次提交：低分
  - <4 次提交：最低分

- **提交质量：**

  - 所有消息使用英语：必需
  - 消息清晰且描述性：必需

- **项目演进：**
  - 教授可以跟踪您的开发
  - 提交显示逻辑进展
  - 每次提交代表有意义的工作

---

## ✅ 提交前检查清单

### Git 检查清单

- [ ] 在我的个人分支上工作（我的学号）
- [ ] 至少 10 次有意义的提交
- [ ] 所有提交消息使用英语
- [ ] 所有提交消息都是描述性的
- [ ] 所有提交已推送到 Gitee
- [ ] .gitignore 已配置

### 代码检查清单

- [ ] 项目编译无错误
- [ ] 所有必需功能已实现
- [ ] 业务规则已强制执行
- [ ] 遵循 Clean Code 原则
- [ ] 异常处理完成
- [ ] 验证有效

### 文档检查清单

- [ ] 已编写 README.md
- [ ] API 端点已记录
- [ ] 设计决策已解释
- [ ] 包含 api-tests.http

### 最终检查

- [ ] 阅读评分标准
- [ ] 测试了所有场景
- [ ] 在截止日期前推送最终版本

---

## 🆘 常见问题和解决方案

### 问题 1："我无法推送到 Gitee"

**可能的原因：**

1. 未接受邀请 → 去接受它
2. 错误的仓库 URL → 与教授确认
3. 不在您的分支上 → 运行 `git checkout YOUR-STUDENT-ID`
4. 身份验证问题 → 配置 Git 凭据

### 问题 2："我用中文写了提交消息"

**解决方案：**

```bash
# 更改最后一次提交消息
git commit --amend -m "New message in English"
git push origin YOUR-STUDENT-ID --force
```

⚠️ 仅对最近的提交执行此操作！

### 问题 3："我不小心在 main 分支上工作了"

**解决方案：**

```bash
# 从当前位置创建您的分支
git checkout -b YOUR-STUDENT-ID
git push origin YOUR-STUDENT-ID
```

### 问题 4："我的项目无法启动"

**检查：**

1. 是否安装了 Java 21？
2. 是否安装了 Maven？
3. 依赖是否已下载？（`mvn clean install`）
4. application.properties 是否已配置？

---

## 📞 需要帮助？

**如果您遇到困难：**

1. 再次查看此 README
2. 查看提示文档
3. 在线搜索
4. 询问同学
5. 联系 Baptiste 教授

**记住：** 确保您理解您编写的所有代码 - 您的提交和代码质量反映了您的学习！

---

## 🎓 总结

**基本步骤：**

1. ✅ **接受邀请**（48 小时内）
2. ✅ **创建您的分支**（您的学号）
3. ✅ **先设计**（在纸上！）
4. ✅ **逐步编码**（经常提交）
5. ✅ **彻底测试**（正常路径 + 错误）
6. ✅ **记录您的工作**（README.md）
7. ✅ **推送所有内容**（截止日期前）

**您的提交讲述了您如何构建项目的故事。**

**让它成为一个专业的故事！📖**

---

**祝您的最终项目好运！🚀💪**

