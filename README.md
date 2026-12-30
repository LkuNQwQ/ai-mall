# AI 智选电商商城（`ai-mall`）

> 基于原「苍穹外卖（`sky-take-out`）」业务架构全面升级重构为 **AI 驱动的现代化电商商城系统**，最大限度复用并演化原有 B/C 双端完整交易链路、权限隔离、AOP 切面、缓存与实时通信设计，并融合 **Spring Boot 3.4 + Spring AI 1.0 + Redisson 防超卖库存锁**。

## 一、从苍穹外卖到电商商城的演进映射

| 原苍穹外卖模块 | 升级后电商商城模块 | 核心演进点 |
| :--- | :--- | :--- |
| `Employee`（员工） | `Merchant`（商家后台运营账号） | 升级 JJWT 0.12 + JDK 17，密码脱敏与密码修改 |
| `Category`（菜品/套餐分类） | `Category`（商品类目 / 组合套装类目） | 保留关联防误删校验，升级 MyBatis-Plus 3.5 |
| `Dish` + `DishFlavor` | `Product`（商品 SPU）+ `ProductSpec`（规格） | 扩展品牌、副标题、实时库存、累计销量与多条件检索 |
| `Setmeal` + `SetmealDish` | `Bundle`（组合套装）+ `BundleProduct` | 保留商品下架联动下架套装与 `@Cacheable`/`@CacheEvict` |
| `Orders`（外卖接单派送） | `Orders`（电商交易履约） | 状态机升级为待付款→待发货→已发货→已完成/取消/退款；新增运费满99包邮、物流单号、**Redisson MultiLock + SQL 原子扣库存防超卖**及取消/定时关单自动回滚库存 |
| `OrderTask` + `WebSocket` | 订单超时释放库存 + 新订单/催发货提醒 | 升级至 `jakarta.websocket` + `ConcurrentHashMap` |
| 新增模块 | **Spring AI 1.0 智能导购 & RAG 客服** | `ChatClient` + `MessageWindowChatMemory` 多轮记忆 + `@Tool`（查商品/推套装/查订单/自动加购）+ `SimpleVectorStore` RAG 知识检索（含无 Key 自动降级）+ SSE 流式输出 |

## 二、技术栈一览

- **运行环境**：JDK 17+ / Maven 3.9+
- **核心框架**：Spring Boot 3.4.5、Spring MVC、Spring AOP、Spring Cache、Spring Task、Jakarta WebSocket
- **数据层**：MySQL 8、MyBatis-Plus 3.5.10（含 `mybatis-plus-jsqlparser` 分页插件）
- **缓存与高并发**：Spring Data Redis、Redisson 3.41.0（MultiLock 分布式锁防止并发超卖）
- **AI 框架**：Spring AI 1.0.0（OpenAI 兼容协议，支持 DeepSeek / 阿里云百炼通义千问 / Ollama / OpenAI 无缝切换）
- **接口文档与报表**：Knife4j 4.5.0（OpenAPI 3，启动访问 `http://localhost:8080/doc.html`）、Apache POI 5.3.0

## 三、快速启动

1. 执行初始化脚本：[sql/ai_mall.sql](sql/ai_mall.sql)（默认商家账号 `admin` / `123456`）。
2. 启动 MySQL 与 Redis，并在环境变量或 [application.yml](mall-server/src/main/resources/application.yml) 中配置数据库、Redis 及大模型 API Key（如 `OPENAI_API_KEY`、`OPENAI_BASE_URL`）。
3. 启动 `com.mall.MallServerApplication`，访问 `http://localhost:8080/doc.html` 调试分组接口。

## 四、接口文档

- [商家端接口文档（Merchant API）](docs/商家端接口文档.md)
- [客户端接口文档（Client & Spring AI API）](docs/客户端接口文档.md)
