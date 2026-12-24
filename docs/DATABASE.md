# 数据库设计 — 表结构与数据字典

> MySQL 8.0 / InnoDB / utf8mb4 / `serverTimezone=Asia/Shanghai`
> 库名：`textbook_market`
> 约定：表名小写下划线；主键 `id BIGINT AUTO_INCREMENT`；金额 `DECIMAL(10,2)`；时间 `DATETIME`；布尔 `TINYINT(1)`；软删除 `is_deleted`；乐观锁 `version`。
>
> **脚本位置**：`sql/init.sql`（建库建表+种子数据）、`sql/reset.sql`（开发期一键重建）、`sql/verify.sql`（结构与数据自检）。
> 执行：`mysql -uroot -p < sql/init.sql` → 自检：`mysql -uroot -p textbook_market < sql/verify.sql`
>
> **已落地校验结果（2026-10-22）**：10 张表建表成功；user 12 / category 5 / textbook 30 / textbook_image 60 / orders 25 / review 20 / favorite 15 / message 12 / report 5 / admin_log 6；
> 审核状态 APPROVED 25 + REJECTED 2 + PENDING 3；订单覆盖全部 9 种状态；外键一致性检查 7 项全部为 0 异常。

---

## 1. ER 图（PlantUML 源码）

`docs/diagrams/er.puml`

```plantuml
@startuml
entity "user" as user {
  id PK
  username UK
  password
  real_name
  student_no UK
  college
  phone
  email
  avatar
  role
  status
  credit_score
  created_at
}

entity "category" as category {
  id PK
  name UK
  type
  sort_order
  status
}

entity "textbook" as textbook {
  id PK
  seller_id FK
  category_id FK
  title
  isbn
  author
  publisher
  edition
  course_name
  college
  cover_url
  original_price
  price
  condition_level
  condition_desc
  description
  trade_method
  trade_place
  contact
  stock
  sales
  view_count
  audit_status
  audit_remark
  auditor_id FK
  audit_time
  version
  created_at
  updated_at
}

entity "textbook_image" as image {
  id PK
  textbook_id FK
  image_url
  sort_order
  created_at
}

entity "orders" as orders {
  id PK
  order_no UK
  textbook_id FK
  buyer_id FK
  seller_id FK
  quantity
  unit_price
  total_amount
  trade_method
  receiver_name
  receiver_phone
  address
  remark
  status
  cancel_reason
  refund_reason
  paid_at
  completed_at
  created_at
  updated_at
}

entity "review" as review {
  id PK
  order_id FK
  textbook_id FK
  reviewer_id FK
  reviewee_id FK
  rating
  content
  is_anonymous
  created_at
}

entity "favorite" as favorite {
  id PK
  user_id FK
  textbook_id FK
  created_at
}

entity "message" as message {
  id PK
  receiver_id FK
  sender_id FK
  type
  title
  content
  ref_type
  ref_id
  is_read
  created_at
}

entity "report" as report {
  id PK
  reporter_id FK
  target_type
  target_id
  reason
  content
  status
  handler_id FK
  handle_remark
  created_at
  handled_at
}

user ||--o{ textbook : "发布"
user ||--o{ orders : "购买"
user ||--o{ orders : "出售"
category ||--o{ textbook : "分类"
textbook ||--o{ image : "配图"
textbook ||--o{ orders : "被下单"
orders ||--o{ review : "产生"
textbook ||--o{ review : "被评价"
user ||--o{ favorite : "收藏"
user ||--o{ message : "收件"
user ||--o{ report : "举报"
@enduml
```

---

## 2. 表结构明细

### 2.1 `user` 用户表

| 字段 | 类型 | 约束 | 说明 |
|---|---|---|---|
| id | BIGINT | PK AUTO_INCREMENT | 主键 |
| username | VARCHAR(50) | NOT NULL UK | 登录账号（学号/工号） |
| password | VARCHAR(100) | NOT NULL | BCrypt 密文 |
| real_name | VARCHAR(50) | NOT NULL | 姓名 |
| student_no | VARCHAR(30) | NOT NULL UK | 学号 |
| college | VARCHAR(50) | | 学院 |
| phone | VARCHAR(20) | | 手机号 |
| email | VARCHAR(100) | | 邮箱 |
| avatar | VARCHAR(255) | | 头像 URL |
| role | ENUM('STUDENT','ADMIN') | NOT NULL DEFAULT 'STUDENT' | 角色 |
| status | ENUM('ACTIVE','BANNED') | NOT NULL DEFAULT 'ACTIVE' | 账号状态 |
| credit_score | DECIMAL(4,2) | DEFAULT 0 | 信用分（评价聚合） |
| created_at | DATETIME | NOT NULL DEFAULT CURRENT_TIMESTAMP | 注册时间 |
| updated_at | DATETIME | NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE | — |

索引：`uk_username(username)`、`uk_student_no(student_no)`、`idx_role(role)`、`idx_status(status)`

### 2.2 `category` 教材类别表

| 字段 | 类型 | 约束 | 说明 |
|---|---|---|---|
| id | BIGINT | PK | — |
| name | VARCHAR(50) | NOT NULL UK | 类别名 |
| type | ENUM('COURSE','EXAM','COMPETITION','TOOL','OTHER') | NOT NULL DEFAULT 'COURSE' | 大类 |
| sort_order | INT | DEFAULT 0 | 排序值 |
| status | TINYINT(1) | DEFAULT 1 | 1 启用 0 停用 |
| created_at | DATETIME | DEFAULT CURRENT_TIMESTAMP | — |

预置数据：课程教材、考研专区、竞赛书籍、工具书/考证、其他闲置

### 2.3 `textbook` 教材表（核心）

| 字段 | 类型 | 约束 | 说明 |
|---|---|---|---|
| id | BIGINT | PK | — |
| seller_id | BIGINT | NOT NULL FK→user.id | 卖家 |
| category_id | BIGINT | NOT NULL FK→category.id | 类别 |
| title | VARCHAR(100) | NOT NULL | 书名 |
| isbn | VARCHAR(20) | | ISBN |
| author | VARCHAR(100) | | 作者 |
| publisher | VARCHAR(100) | | 出版社 |
| edition | VARCHAR(30) | | 版次（如 第3版） |
| course_name | VARCHAR(100) | | 对应课程名 |
| college | VARCHAR(50) | | 所属学院 |
| cover_url | VARCHAR(255) | | 封面图 URL |
| original_price | DECIMAL(10,2) | DEFAULT 0 | 原价 |
| price | DECIMAL(10,2) | NOT NULL | 售价 |
| condition_level | ENUM('NEW','ALMOST_NEW','GOOD','FAIR','POOR') | NOT NULL DEFAULT 'GOOD' | 成色 |
| condition_desc | VARCHAR(200) | | 成色补充描述 |
| description | TEXT | | 教材介绍 |
| trade_method | ENUM('PICKUP','EXPRESS') | DEFAULT 'PICKUP' | 交易方式 |
| trade_place | VARCHAR(100) | | 交易地点（宿舍楼/校区） |
| contact | VARCHAR(50) | | 联系方式 |
| stock | INT | NOT NULL DEFAULT 1 | 库存（默认单件） |
| sales | INT | NOT NULL DEFAULT 0 | 成交量 |
| view_count | INT | NOT NULL DEFAULT 0 | 浏览量 |
| audit_status | ENUM('PENDING','APPROVED','REJECTED','OFF_SHELF') | NOT NULL DEFAULT 'PENDING' | 审核状态 |
| audit_remark | VARCHAR(255) | | 驳回理由 |
| auditor_id | BIGINT | FK→user.id | 审核人 |
| audit_time | DATETIME | | 审核时间 |
| version | INT | NOT NULL DEFAULT 0 | 乐观锁版本号 |
| created_at | DATETIME | NOT NULL DEFAULT CURRENT_TIMESTAMP | 发布时间 |
| updated_at | DATETIME | NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE | — |

索引：
```
idx_title(title), idx_isbn(isbn), idx_price(price),
idx_seller(seller_id), idx_category(category_id),
idx_audit_status(audit_status), idx_created_at(created_at),
idx_course(course_name), idx_college(college)
```

### 2.4 `textbook_image` 教材图片表

| 字段 | 类型 | 约束 | 说明 |
|---|---|---|---|
| id | BIGINT | PK | — |
| textbook_id | BIGINT | NOT NULL FK→textbook.id ON DELETE CASCADE | 所属教材 |
| image_url | VARCHAR(255) | NOT NULL | 图片 URL |
| sort_order | INT | DEFAULT 0 | 排序（0 为封面） |
| created_at | DATETIME | DEFAULT CURRENT_TIMESTAMP | — |

索引：`idx_textbook(textbook_id)`

### 2.5 `orders` 订单表

> 表名 `orders` 避开 MySQL 保留字 `order`。

| 字段 | 类型 | 约束 | 说明 |
|---|---|---|---|
| id | BIGINT | PK | — |
| order_no | VARCHAR(32) | NOT NULL UK | 业务订单号 `TB+yyyyMMddHHmmssSSS+5位序列+3位随机`（共 27 位） |
| textbook_id | BIGINT | NOT NULL FK→textbook.id | 教材 |
| buyer_id | BIGINT | NOT NULL FK→user.id | 买家 |
| seller_id | BIGINT | NOT NULL FK→user.id | 卖家 |
| quantity | INT | NOT NULL DEFAULT 1 | 数量 |
| unit_price | DECIMAL(10,2) | NOT NULL | 成交单价（下单快照） |
| total_amount | DECIMAL(10,2) | NOT NULL | 订单总额 |
| trade_method | ENUM('PICKUP','EXPRESS') | NOT NULL | 交易方式快照 |
| receiver_name | VARCHAR(50) | | 收货/取货人 |
| receiver_phone | VARCHAR(20) | | 联系电话 |
| address | VARCHAR(255) | | 取货/收货地址 |
| remark | VARCHAR(255) | | 买家备注 |
| status | ENUM('PENDING_CONFIRM','PENDING_PAYMENT','PENDING_DELIVER','PENDING_REVIEW','COMPLETED','CANCELLED','REJECTED','REFUNDING','REFUNDED') | NOT NULL | 订单状态 |
| cancel_reason | VARCHAR(255) | | 取消/拒绝理由 |
| refund_reason | VARCHAR(255) | | 退款理由 |
| paid_at | DATETIME | | 付款时间 |
| completed_at | DATETIME | | 完成时间 |
| created_at | DATETIME | NOT NULL DEFAULT CURRENT_TIMESTAMP | 下单时间 |
| updated_at | DATETIME | NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE | — |

索引：`uk_order_no(order_no)`、`idx_buyer(buyer_id)`、`idx_seller(seller_id)`、`idx_textbook(textbook_id)`、`idx_status(status)`、`idx_created_at(created_at)`

### 2.6 `review` 评价表

| 字段 | 类型 | 约束 | 说明 |
|---|---|---|---|
| id | BIGINT | PK | — |
| order_id | BIGINT | NOT NULL FK→orders.id | 订单 |
| textbook_id | BIGINT | NOT NULL FK→textbook.id | 教材 |
| reviewer_id | BIGINT | NOT NULL FK→user.id | 评价人 |
| reviewee_id | BIGINT | NOT NULL FK→user.id | 被评价人（对方） |
| rating | TINYINT | NOT NULL | 1~5 星 |
| content | VARCHAR(500) | | 评价内容 |
| is_anonymous | TINYINT(1) | DEFAULT 0 | 是否匿名 |
| created_at | DATETIME | DEFAULT CURRENT_TIMESTAMP | — |

索引：`uk_order_reviewer(order_id, reviewer_id)`（保证一单一评）、`idx_textbook(textbook_id)`、`idx_reviewee(reviewee_id)`、`idx_reviewer(reviewer_id)`

### 2.7 `favorite` 收藏表

| 字段 | 类型 | 约束 | 说明 |
|---|---|---|---|
| id | BIGINT | PK | — |
| user_id | BIGINT | NOT NULL FK→user.id | — |
| textbook_id | BIGINT | NOT NULL FK→textbook.id | — |
| created_at | DATETIME | DEFAULT CURRENT_TIMESTAMP | — |

索引：`uk_user_book(user_id, textbook_id)`、`idx_textbook(textbook_id)`

### 2.8 `message` 消息表

| 字段 | 类型 | 约束 | 说明 |
|---|---|---|---|
| id | BIGINT | PK | — |
| receiver_id | BIGINT | NOT NULL FK→user.id | 接收人 |
| sender_id | BIGINT | FK→user.id | 发送人（系统消息为 NULL） |
| type | ENUM('ORDER','AUDIT','SYSTEM','REVIEW','REPORT') | NOT NULL DEFAULT 'SYSTEM' | 消息类型 |
| title | VARCHAR(100) | NOT NULL | 标题 |
| content | VARCHAR(500) | | 内容 |
| ref_type | VARCHAR(20) | | 关联类型（ORDER/TEXTBOOK/REVIEW） |
| ref_id | BIGINT | | 关联主键 |
| is_read | TINYINT(1) | DEFAULT 0 | 已读标记 |
| created_at | DATETIME | DEFAULT CURRENT_TIMESTAMP | — |

索引：`idx_receiver(receiver_id, is_read)`、`idx_created_at(created_at)`

### 2.9 `report` 举报表

| 字段 | 类型 | 约束 | 说明 |
|---|---|---|---|
| id | BIGINT | PK | — |
| reporter_id | BIGINT | NOT NULL FK→user.id | 举报人 |
| target_type | ENUM('TEXTBOOK','USER','REVIEW') | NOT NULL | 举报对象类型 |
| target_id | BIGINT | NOT NULL | 举报对象 ID |
| reason | VARCHAR(50) | NOT NULL | 举报理由（枚举/字典） |
| content | VARCHAR(500) | | 补充说明 |
| status | ENUM('PENDING','HANDLED','IGNORED') | NOT NULL DEFAULT 'PENDING' | 处理状态 |
| handler_id | BIGINT | FK→user.id | 处理人 |
| handle_remark | VARCHAR(255) | | 处理结果说明 |
| created_at | DATETIME | DEFAULT CURRENT_TIMESTAMP | — |
| handled_at | DATETIME | | 处理时间 |

索引：`idx_status(status)`、`idx_reporter(reporter_id)`、`idx_target(target_type, target_id)`

### 2.10 `admin_log` 管理操作日志表（可选，强烈建议）

| 字段 | 类型 | 说明 |
|---|---|---|
| id | BIGINT PK | — |
| admin_id | BIGINT FK→user.id | 管理员 |
| action | VARCHAR(50) | 操作名（BOOK_AUDIT / ORDER_CLOSE / USER_BAN ...） |
| target_type | VARCHAR(20) | 对象类型 |
| target_id | BIGINT | 对象 ID |
| detail | VARCHAR(500) | 详情 |
| ip | VARCHAR(50) | 来源 IP |
| created_at | DATETIME | — |

---

## 3. 枚举字典（Java 侧一一对应）

| 枚举 | 取值 |
|---|---|
| `OrderStatus` | PENDING_CONFIRM / PENDING_PAYMENT / PENDING_DELIVER / PENDING_REVIEW / COMPLETED / CANCELLED / REJECTED / REFUNDING / REFUNDED |
| `AuditStatus` | PENDING / APPROVED / REJECTED / OFF_SHELF |
| `ConditionLevel` | NEW 全新 / ALMOST_NEW 九成新 / GOOD 八成新 / FAIR 七成新 / POOR 六成新及以下 |
| `CategoryType` | COURSE / EXAM / COMPETITION / TOOL / OTHER |
| `MessageType` | ORDER / AUDIT / SYSTEM / REVIEW / REPORT |
| `TradeMethod` | PICKUP 校内自取 / EXPRESS 邮寄 |
| `UserRole` | STUDENT / ADMIN |
| `UserStatus` | ACTIVE / BANNED |

---

## 4. 关键 SQL 片段（供 Mapper XML 直接取用）

### 4.1 库存乐观锁扣减（防超卖）

```sql
UPDATE textbook
SET stock = stock - #{quantity},
    sales = sales + #{quantity},
    version = version + 1
WHERE id = #{id}
  AND version = #{version}
  AND stock >= #{quantity}
```
影响行数 = 0 → 抛出「教材已被抢走，请刷新后重试」。

### 4.2 教材列表动态查询

```sql
SELECT t.id, t.title, t.cover_url, t.price, t.original_price,
       t.condition_level, t.audit_status, t.stock, t.sales, t.created_at,
       c.name AS category_name, u.real_name AS seller_name, u.college AS seller_college
FROM textbook t
LEFT JOIN category c ON t.category_id = c.id
LEFT JOIN user u ON t.seller_id = u.id
WHERE t.audit_status = 'APPROVED'
  AND t.is_deleted = 0
<if test="keyword != null and keyword != ''">
  AND (t.title LIKE CONCAT('%', #{keyword}, '%')
    OR t.isbn LIKE CONCAT('%', #{keyword}, '%')
    OR t.author LIKE CONCAT('%', #{keyword}, '%')
    OR t.course_name LIKE CONCAT('%', #{keyword}, '%'))
</if>
<if test="categoryId != null"> AND t.category_id = #{categoryId} </if>
<if test="college != null and college != ''"> AND t.college = #{college} </if>
<if test="courseName != null and courseName != ''"> AND t.course_name LIKE CONCAT('%',#{courseName},'%') </if>
<if test="minPrice != null"> AND t.price &gt;= #{minPrice} </if>
<if test="maxPrice != null"> AND t.price &lt;= #{maxPrice} </if>
<if test="conditionLevel != null and conditionLevel != ''"> AND t.condition_level = #{conditionLevel} </if>
<if test="tradeMethod != null and tradeMethod != ''"> AND t.trade_method = #{tradeMethod} </if>
ORDER BY
<choose>
  <when test="sort == 'price_asc'">t.price ASC, t.id DESC</when>
  <when test="sort == 'price_desc'">t.price DESC, t.id DESC</when>
  <when test="sort == 'sales'">t.sales DESC, t.id DESC</when>
  <when test="sort == 'rating'">t.id DESC</when>
  <otherwise>t.created_at DESC, t.id DESC</otherwise>
</choose>
```

### 4.3 教材评分聚合

```sql
SELECT ROUND(AVG(rating), 1) AS avg_rating,
       COUNT(*)                AS review_count,
       SUM(CASE WHEN rating >= 4 THEN 1 ELSE 0 END) AS good_count
FROM review
WHERE textbook_id = #{textbookId}
```

### 4.4 订单详情（联表）

```sql
SELECT o.*, t.title, t.cover_url, t.isbn, t.condition_level,
       b.real_name AS buyer_name, b.student_no AS buyer_no,
       s.real_name AS seller_name, s.student_no AS seller_no
FROM orders o
JOIN textbook t ON o.textbook_id = t.id
JOIN user b ON o.buyer_id = b.id
JOIN user s ON o.seller_id = s.id
WHERE o.order_no = #{orderNo}
```

### 4.5 后台统计看板

```sql
-- 概览
SELECT
  (SELECT COUNT(*) FROM textbook WHERE is_deleted = 0) AS book_total,
  (SELECT COUNT(*) FROM textbook WHERE audit_status = 'APPROVED' AND stock > 0) AS book_on_sale,
  (SELECT COUNT(*) FROM textbook WHERE audit_status = 'PENDING') AS book_pending,
  (SELECT COUNT(*) FROM orders) AS order_total,
  (SELECT COUNT(*) FROM orders WHERE status = 'COMPLETED') AS order_completed,
  (SELECT COALESCE(SUM(total_amount),0) FROM orders WHERE status = 'COMPLETED') AS gmv,
  (SELECT COUNT(*) FROM user WHERE role = 'STUDENT') AS student_total,
  (SELECT COUNT(*) FROM review) AS review_total,
  (SELECT ROUND(AVG(rating),2) FROM review) AS avg_rating;

-- 热门教材 Top10
SELECT t.id, t.title, COUNT(o.id) AS order_count
FROM orders o JOIN textbook t ON o.textbook_id = t.id
WHERE o.status = 'COMPLETED'
GROUP BY t.id, t.title ORDER BY order_count DESC LIMIT 10;

-- 类别分布
SELECT c.name, COUNT(t.id) AS cnt
FROM category c LEFT JOIN textbook t ON t.category_id = c.id
GROUP BY c.id, c.name ORDER BY cnt DESC;
```

---

## 5. 初始化数据（`sql/init.sql` 附带的种子数据）

| 数据 | 数量 | 说明 |
|---|---|---|
| 管理员 | 2 | `admin` / `admin123`（BCrypt 密文） |
| 学生 | 10 | `2021001`~`2021010`，密码统一 `123456` |
| 教材类别 | 5 | 课程教材/考研专区/竞赛书籍/工具书/其他闲置 |
| 教材 | 30 | 覆盖 5 个类别、5 档成色、3 个学院、含 3 条待审核、2 条已驳回 |
| 教材图片 | 60 | 每本 2 张，复用占位图 URL |
| 订单 | 18 | 覆盖全部 9 种订单状态 |
| 评价 | 20 | 覆盖 1~5 星 |
| 收藏 | 15 | — |
| 消息 | 12 | — |
| 举报 | 5 | 含待处理/已处理/已忽略 |

> 占位图方案：使用 `https://placehold.co/400x520/EEE/888?text=Book` 或本地 `static/img/placeholder.png`。离线环境改用本地占位图。

---

## 6. 数据库初始化执行方式

```powershell
# Windows 命令行
mysql -uroot -p < C:\Users\lenovo\textbook-market\sql\init.sql
```
或在 MySQL Workbench / Navicat 中执行 `sql/init.sql` 整个脚本（含 `CREATE DATABASE IF NOT EXISTS`）。


## 7. 索引设计

| 表 | 索引 | 字段 | 类型 | 用途 |
|---|---|---|---|---|
| user | uk_username | username | UNIQUE | 登录账号唯一、登录查询 |
| user | uk_student_no | student_no | UNIQUE | 学号唯一校验 |
| user | idx_role | role | INDEX | 按角色筛选用户 |
| user | idx_status | status | INDEX | 按账号状态筛选 |
| user | idx_college | college | INDEX | 按学院统计/筛选 |
| category | uk_category_name | name | UNIQUE | 类别名唯一 |
| category | idx_type | type | INDEX | 按大类筛选 |
| category | idx_sort | sort_order | INDEX | 分类排序 |
| textbook | idx_seller | seller_id | INDEX | 查询我的发布/卖家教材 |
| textbook | idx_category | category_id | INDEX | 按分类筛选教材 |
| textbook | idx_title | title | INDEX | 标题关键词检索辅助 |
| textbook | idx_isbn | isbn | INDEX | ISBN 查询 |
| textbook | idx_price | price | INDEX | 价格区间/排序 |
| textbook | idx_course | course_name | INDEX | 按课程名筛选 |
| textbook | idx_college | college | INDEX | 按学院筛选 |
| textbook | idx_audit_status | audit_status | INDEX | 前台已上架筛选、后台待审核筛选 |
| textbook | idx_created_at | created_at | INDEX | 最新发布排序 |
| textbook_image | idx_textbook | textbook_id | INDEX | 按教材加载图片 |
| orders | uk_order_no | order_no | UNIQUE | 订单号唯一查询 |
| orders | idx_buyer | buyer_id | INDEX | 我的购买订单 |
| orders | idx_seller | seller_id | INDEX | 我的卖出订单 |
| orders | idx_textbook | textbook_id | INDEX | 按教材查订单 |
| orders | idx_status | status | INDEX | 按状态筛选订单 |
| orders | idx_created_at | created_at | INDEX | 按时间排序 |
| review | uk_order_reviewer | order_id, reviewer_id | UNIQUE | 一单一评约束 |
| review | idx_textbook | textbook_id | INDEX | 教材评价聚合 |
| review | idx_reviewer | reviewer_id | INDEX | 我发出的评价 |
| review | idx_reviewee | reviewee_id | INDEX | 我收到的评价 |
| favorite | uk_user_book | user_id, textbook_id | UNIQUE | 防止重复收藏 |
| favorite | idx_fav_textbook | textbook_id | INDEX | 统计教材收藏数 |
| message | idx_receiver_read | receiver_id, is_read | INDEX | 未读消息查询 |
| message | idx_created_at | created_at | INDEX | 消息时间排序 |
| report | idx_status | status | INDEX | 后台待处理举报 |
| report | idx_reporter | reporter_id | INDEX | 我的举报记录 |
| report | idx_target | target_type, target_id | INDEX | 按对象定位举报 |
| admin_log | idx_admin | admin_id | INDEX | 按管理员查询日志 |
| admin_log | idx_action | action | INDEX | 按操作类型审计 |

说明：以上索引与 `sql/init.sql` 保持一致，覆盖登录唯一性校验、教材筛选排序、订单查询、评价聚合、消息未读、举报处理和后台审计等高频场景；金额/长文本字段不单独建索引。
