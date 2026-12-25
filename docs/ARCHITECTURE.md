# 架构设计说明

## 1. 总体分层

本项目采用 Spring Boot + Thymeleaf + MyBatis-Plus 的 MVC 分层架构：

- `controller/`：接收请求、参数绑定/校验、页面跳转与视图返回。
- `service/`：核心业务规则、事务边界、订单状态机、归属/权限校验。
- `mapper/` + `resources/mapper/`：数据访问；基础 CRUD 由 MyBatis-Plus 提供，复杂查询在 XML 中维护。
- `entity/` `dto/` `vo/`：分别承载数据表实体、请求入参、页面/接口展示对象。
- `common/` `config/` `interceptor/`：统一返回/异常/枚举、MVC 与上传配置、登录与管理员拦截。

依赖方向：Controller -> Service -> Mapper -> DB。横切能力由拦截器和全局异常处理统一收口。

## 2. 关键调用链（创建订单）

`POST /orders`（`OrderController#create`）  
-> `AuthInterceptor` 校验登录/封禁  
-> Controller 做 `@Valid` + `BindingResult` 参数校验  
-> `OrderService#create`（`@Transactional`）校验教材状态、卖家归属、数量、交易方式/地址  
-> `orderMapper.deductStock` 原子扣减库存（防超卖）  
-> 插入订单并发送站内消息  
-> 返回订单号，重定向到 `/orders/{orderNo}`

最可能失败点：并发下单时原子扣库存影响行数为 0（库存不足或商品状态变化），Service 抛业务异常并回滚事务。

## 3. 权限与安全

- 登录与会话：Session 保存登录用户；`AuthInterceptor` 拦截需登录路径，封禁账号拒绝访问。
- 管理员权限：`AdminInterceptor` 拦截 `/admin/**`，非管理员禁止访问后台。
- 参数与业务校验：Bean Validation + Service 业务规则（状态机、归属、数量、地址等）。
- 敏感信息：密码 BCrypt 加密存储；异常由 `GlobalExceptionHandler` 统一转换为可控提示。

## 4. 数据库与文档

- 建表与种子数据：`sql/init.sql`（重置 `sql/reset.sql`，校验 `sql/verify.sql`）。
- 表结构/字段/索引说明：`docs/DATABASE.md`（含“索引设计”章节）。
- 需求与权限矩阵：`docs/REQUIREMENTS.md`。
- 部署说明：`DEPLOY.md`。
