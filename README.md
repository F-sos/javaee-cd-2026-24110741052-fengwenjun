# 校园二手教材交易系统（textbook-market）

基于 Spring Boot 3 + Thymeleaf + MyBatis-Plus + MySQL 8 的校园二手教材交易平台。项目覆盖教材发布、审核、检索、下单交易、订单流转、评价、收藏、消息、举报和后台管理等完整业务流程。

> 课程说明：本项目为 JavaEE 课程实验/课程项目源码，按**实际实现**如实记录。实际技术栈为 Spring Boot 3.2.0 + Thymeleaf + MyBatis-Plus + MySQL 8.0，与部分实验模板默认的 JavaEE8(Servlet/JSP)+Tomcat9 口径不同。

## GitHub 仓库

- [https://github.com/F-sos/textbook-market](https://github.com/F-sos/javaee-cd-2026-24110741052-fengwenjun)

## 技术栈

| 类别 | 技术 |
|---|---|
| 语言/运行时 | Java 21 |
| 后端框架 | Spring Boot 3.2.0 (Spring MVC) |
| 模板引擎 | Thymeleaf |
| ORM | MyBatis-Plus 3.5.7 + XML Mapper |
| 数据库 | MySQL 8.0（utf8mb4） |
| 连接池 | HikariCP |
| 安全 | BCrypt（spring-security-crypto）、Session 登录态 |
| 校验 | Bean Validation |
| 构建 | Maven 3.9+ |

## 功能模块

### 前台
- 用户注册、登录、退出、个人资料/密码修改
- 教材浏览：关键词、分类、学院、价格、成色、交易方式筛选
- 教材详情：图片、卖家信息、评分、收藏、举报
- 教材发布/编辑/上下架/删除
- 订单流程：下单、卖家确认/拒绝、付款、交付、确认收货、取消、退款申请
- 评价：已完成订单双向评价，一单一评
- 收藏、站内消息、举报

### 后台
- 数据看板
- 教材审核
- 订单仲裁
- 用户管理（封禁/恢复、重置密码）
- 评价管理、举报处理、分类管理、操作日志

## 项目结构

```text
textbook-market-1.0.0/
├─ docs/                     # 需求、数据库、开发文档
├─ sql/                      # init/reset/verify SQL脚本
├─ src/main/java/com/campus/textbook/
│  ├─ common/                # 统一返回、异常、分页、枚举
│  ├─ config/                # WebMvc、MyBatis-Plus、文件存储配置
│  ├─ controller/            # MVC控制器
│  ├─ dto/                   # 入参对象
│  ├─ entity/                # 实体
│  ├─ interceptor/           # 登录/管理员拦截器
│  ├─ mapper/                # MyBatis Mapper接口
│  ├─ service/               # 业务逻辑
│  ├─ util/                  # 工具类
│  └─ vo/                    # 页面/接口展示对象
├─ src/main/resources/
│  ├─ mapper/                # MyBatis XML
│  ├─ static/                # CSS/JS/图片
│  ├─ templates/             # Thymeleaf页面
│  └─ application.yml
├─ DEPLOY.md
├─ pom.xml
└─ start.bat / stop.bat
```

## 快速开始

### 1. 环境准备

- JDK 21
- Maven 3.9+
- MySQL 8.0

### 2. 初始化数据库

```powershell
mysql -uroot -p6666 < sql\init.sql
```

如本机MySQL密码不同，请修改 `src/main/resources/application.yml`：

```yaml
spring:
  datasource:
    username: root
    password: 你的密码
```

### 3. 启动项目

```powershell
# 方式1：Maven
mvn spring-boot:run

# 方式2：打包运行
mvn clean package -DskipTests
java -jar target\textbook-market.jar

# 方式3：Windows脚本
.\start.bat
```

访问：http://localhost:8080

## 演示账号

| 角色 | 账号 | 密码 |
|---|---|---|
| 管理员 | admin | admin123 |
| 学生 | 2021001 | 123456 |

> 账号来自 `sql/init.sql` 种子数据，仅用于本地/课程演示。

## 部署说明

详细部署、验证和故障排查见 [DEPLOY.md](./DEPLOY.md)。

## 课程实验说明

- 报告中的截图/流程按实际项目运行情况记录。
- 实验中涉及 AI 辅助的内容，遵循“AI生成 -> 人工审查 -> 运行验证 -> 记录采纳/修改原因”的流程。
- 同伴互评、双向确认、最终演示等外部证据需在实验报告中单独补充。

## 许可证

课程学习项目，未附加开源许可证；如需开源请补充 LICENSE。
