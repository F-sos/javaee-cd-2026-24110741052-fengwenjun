# DEPLOY.md - 校园二手教材交易系统部署说明

## 1. 项目与环境
- 项目：textbook-market（校园二手教材交易系统）
- 技术栈：Java 21、Spring Boot 3.2.0、Thymeleaf、MyBatis-Plus 3.5.7、MySQL 8.0、Maven 3.9+、HikariCP、BCrypt
- 默认端口：`8080`
- 默认数据库：`textbook_market`（`localhost:3306`，用户名`root`，密码`6666`，可在 `src/main/resources/application.yml` 修改）

## 2. 前置依赖
1. 安装 JDK 21，并确认 `java -version`。
2. 安装 Maven 3.9+，并确认 `mvn -v`。
3. 安装并启动 MySQL 8.0，确保可使用 `mysql` 客户端或图形工具连接。

## 3. 数据库初始化
在项目根目录执行：

```powershell
mysql -uroot -p6666 < sql\init.sql
```

说明：`sql/init.sql` 会创建数据库、表结构和种子数据；如需重置可执行 `sql/reset.sql`，验证可执行 `sql/verify.sql`。

## 4. 配置检查
编辑 `src/main/resources/application.yml`，按本机环境修改：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/textbook_market?...
    username: root
    password: 你的MySQL密码
server:
  port: 8080
```

上传目录默认 `./uploads`，应用需要该目录写权限。

## 5. 构建与启动
### 方式A：脚本启动（Windows）
```powershell
.\start.bat
```
停止：
```powershell
.\stop.bat
```

### 方式B：Maven打包运行
```powershell
mvn clean package -DskipTests
java -jar target\textbook-market.jar
```

### 方式C：开发模式
```powershell
mvn spring-boot:run
```

## 6. 访问验证
- 首页：`http://localhost:8080/`
- 教材广场：`http://localhost:8080/books`
- 登录页：`http://localhost:8080/login`
- 管理后台：`http://localhost:8080/admin`

演示账号：
| 角色 | 账号 | 密码 |
|---|---|---|
| 管理员 | admin | admin123 |
| 学生 | 2021001 | 123456 |

## 7. 常见故障排查
| 问题 | 排查 | 处理 |
|---|---|---|
| 端口8080占用 | `netstat -ano | findstr :8080` | 修改`server.port`或停止占用进程 |
| 数据库连接失败 | 检查MySQL服务、账号密码、库是否初始化 | 启动MySQL，执行`sql/init.sql`，修正`application.yml` |
| 中文乱码 | 检查DB编码与终端编码 | DB使用utf8mb4，命令行执行`chcp 65001` |
| 图片无法访问 | 检查uploads目录 | 确认项目根目录存在`uploads`且有写权限 |
| Maven构建失败 | `mvn -v`/网络/依赖 | 检查JDK21、Maven配置、镜像仓库 |

## 8. 版本与说明
本项目当前实现基于 Spring Boot 3.2.0 + Thymeleaf + MyBatis-Plus，部署形态为可执行Jar；实验报告中如涉及JavaEE8/Tomcat9作业要求，将以“实际项目如实记录并说明差异”的方式注明。

## 9. GitHub仓库
- 仓库地址：https://github.com/F-sos/javaee-cd-2026-24110741052-fengwenjun
- 分支：main

