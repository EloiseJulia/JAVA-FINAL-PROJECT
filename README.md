# 🍽️ 餐厅预订 API (Reservation API)

这是一个基于 Spring Boot 3、Maven 和 JPA 构建的 RESTful API 服务，用于管理餐厅、桌子、客户以及核心的座位预订业务。

## 🚀 技术栈

* **后端框架:** Spring Boot 3.2+
* **构建工具:** Maven
* **数据库:** H2 Database (开发/内存模式)
* **持久层:** Spring Data JPA / Hibernate
* **核心依赖:** Lombok, Spring Web, Validation (Jakarta EE)
* **API 文档:** Postman 或 cURL (可扩展 Swagger)

## 🎯 核心功能

本项目实现了以下关键业务逻辑：

1.  **资源管理:** 创建和查询餐厅、桌子、客户。
2.  **预订创建:** 客户可以为特定餐厅、时间、人数进行预订。
3.  **冲突检查:** **核心功能**：确保在同一时间段内，同一张桌子不会被重复预订。
4.  **预订取消:** 支持取消已确认的预订。
5.  **规范化错误处理:** 使用自定义异常 (`ResourceNotFoundException`) 实现精确的 `404` 错误响应。

## 🛠️ 本地运行

### 1. 克隆项目

```bash
git clone git clone https://gitee.com/professor_baptiste/java-final-project.git
cd reservation-api