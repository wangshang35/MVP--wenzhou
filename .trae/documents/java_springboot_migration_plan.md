# Java Spring Boot 后端改造方案架构

## 1. 项目概述

本方案旨在将温州银行小微客户经理展业工作台的后端系统从 **Node.js + Express.js** 架构迁移至 **Java + Spring Boot** 架构。

### 1.1 现状分析

| 维度 | 当前状态 |
|------|----------|
| **框架** | Express.js 4.x |
| **语言** | JavaScript (ES6+) |
| **数据库** | MySQL 8.0.46 |
| **认证** | JWT |
| **文档** | Swagger |

### 1.2 改造目标

1. 提升系统稳定性和安全性，满足金融行业要求
2. 增强事务管理能力
3. 便于后续微服务化演进
4. 保持 API 接口兼容性

---

## 2. 技术选型

### 2.1 核心技术栈

| 分类 | 技术 | 版本 | 说明 |
|------|------|------|------|
| 语言 | Java | 21 (LTS) | 长期支持版本，性能稳定 |
| 框架 | Spring Boot | 3.2.x | 社区成熟，生态完善 |
| ORM | Spring Data JPA | 3.2.x | 与 MySQL 8.0.46 无缝衔接 |
| 安全 | Spring Security | 6.2.x | 企业级安全框架 |
| JWT | jjwt | 0.12.x | JSON Web Token 实现 |
| 文档 | SpringDoc OpenAPI | 2.3.x | API 文档自动生成 |
| 连接池 | HikariCP | 5.x | Spring Boot 默认连接池 |

### 2.2 可选技术栈

| 分类 | 技术 | 适用场景 |
|------|------|----------|
| 缓存 | Redis | 会话管理、数据缓存 |
| 消息队列 | RabbitMQ/Kafka | 异步任务处理 |
| 分布式追踪 | Zipkin | 微服务链路追踪 |
| 配置中心 | Spring Cloud Config | 分布式配置管理 |

---

## 3. 架构设计

### 3.1 整体架构图

```
┌───────────────────────────────────────────────────────────────────────┐
│                        客户端层                                      │
│  ┌─────────────┐    ┌─────────────┐                                 │
│  │   PC 前端    │    │  移动端前端  │                                 │
│  └──────┬──────┘    └──────┬──────┘                                 │
└─────────┼──────────────────┼─────────────────────────────────────────┘
          │                  │
          ▼                  ▼
┌───────────────────────────────────────────────────────────────────────┐
│                        API 网关层                                    │
│           Spring Boot + Spring Security                              │
│  ┌────────────────────────────────────────────────────────────────┐  │
│  │  CORS | JWT认证 | 限流 | 请求日志 | 异常处理                     │  │
│  └────────────────────────────────────────────────────────────────┘  │
└───────────────────────────────────────────────────────────────────────┘
                              │
          ┌───────────────────┼───────────────────┐
          ▼                   ▼                   ▼
┌───────────────────┐ ┌───────────────────┐ ┌───────────────────┐
│    业务模块层     │ │    系统模块层     │ │    工具模块层     │
│  Customers       │ │  Users           │ │  Utils           │
│  Visits          │ │  Roles           │ │  Config          │
│  Team            │ │  Menus           │ │  Exception      │
│  Trajectory      │ │  Orgs            │ │  Validator      │
│  Tasks           │ │  Teams           │ │                 │
│  Templates       │ │  Parameters      │ │                 │
│  Pool            │ │  Dictionaries    │ │                 │
│                  │ │  Logs            │ │                 │
└───────────────────┘ └───────────────────┘ └───────────────────┘
                              │
                              ▼
┌───────────────────────────────────────────────────────────────────────┐
│                        数据访问层                                    │
│              Spring Data JPA + HikariCP                              │
└───────────────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌───────────────────────────────────────────────────────────────────────┐
│                        数据库层                                      │
│                        MySQL 8.0.46                                  │
└───────────────────────────────────────────────────────────────────────┘
```

### 3.2 模块划分

| 模块 | 包路径 | 职责说明 |
|------|--------|----------|
| **controller** | `com.wzhoubank.controller` | REST API 控制层，处理 HTTP 请求 |
| **service** | `com.wzhoubank.service` | 业务逻辑层，核心业务处理 |
| **repository** | `com.wzhoubank.repository` | 数据访问层，MySQL 操作（JPA） |
| **entity** | `com.wzhoubank.entity` | 数据实体模型 |
| **dto** | `com.wzhoubank.dto` | 数据传输对象（请求/响应） |
| **config** | `com.wzhoubank.config` | 配置类（安全、数据源等） |
| **security** | `com.wzhoubank.security` | 安全相关（JWT、过滤器） |
| **exception** | `com.wzhoubank.exception` | 异常处理（全局异常、自定义异常） |
| **util** | `com.wzhoubank.util` | 工具类 |

---

## 4. 目录结构

```
backend-java/                              # Maven 后端应用根目录
  ├── src/
  │   └── main/
  │       ├── java/
  │       │   └── com/wzhoubank/
  │       │       ├── WzhoubankApplication.java  # Spring Boot 启动类
  │       │       ├── controller/                # REST API 控制层
  │       │       │   ├── system/                # 系统管理模块
  │       │       │   │   ├── UserController.java
  │       │       │   │   ├── RoleController.java
  │       │       │   │   ├── MenuController.java
  │       │       │   │   ├── OrgController.java
  │       │       │   │   ├── TeamController.java
  │       │       │   │   ├── ParamController.java
  │       │       │   │   ├── DictController.java
  │       │       │   │   └── LogController.java
  │       │       │   ├── CustomerController.java
  │       │       │   ├── VisitController.java
  │       │       │   ├── TeamController.java
  │       │       │   ├── TrajectoryController.java
  │       │       │   ├── TaskController.java
  │       │       │   ├── TemplateController.java
  │       │       │   ├── AuditController.java
  │       │       │   └── AuthController.java
  │       │       ├── service/                   # 业务逻辑层
  │       │       │   ├── impl/                  # 实现类
  │       │       │   ├── UserService.java
  │       │       │   ├── RoleService.java
  │       │       │   └── ...
  │       │       ├── repository/                # 数据访问层
  │       │       │   ├── UserRepository.java
  │       │       │   ├── RoleRepository.java
  │       │       │   └── ...
  │       │       ├── entity/                    # 数据实体
  │       │       │   ├── User.java
  │       │       │   ├── Role.java
  │       │       │   └── ...
  │       │       ├── dto/                       # 数据传输对象
  │       │       │   ├── request/               # 请求DTO
  │       │       │   │   ├── UserCreateRequest.java
  │       │       │   │   ├── LoginRequest.java
  │       │       │   │   └── ...
  │       │       │   └── response/              # 响应DTO
  │       │       │       ├── ApiResponse.java
  │       │       │       ├── PageResponse.java
  │       │       │       └── ...
  │       │       ├── config/                    # 配置类
│       │       │   ├── SecurityConfig.java
│       │       │   ├── WebConfig.java
│       │       │   ├── DataSourceConfig.java
│       │       │   └── OpenApiConfig.java
  │       │       ├── security/                  # 安全模块
  │       │       │   ├── JwtTokenProvider.java
  │       │       │   ├── JwtAuthenticationFilter.java
  │       │       │   └── UserDetailsServiceImpl.java
  │       │       ├── exception/                 # 异常处理
  │       │       │   ├── GlobalExceptionHandler.java
  │       │       │   ├── BusinessException.java
  │       │       │   └── ResourceNotFoundException.java
  │       │       └── util/                      # 工具类
  │       │           ├── PasswordUtil.java
  │       │           └── ...
  │       └── resources/
  │           ├── application.yml                # 主配置文件
  │           ├── application-dev.yml            # 开发环境配置
  │           ├── application-prod.yml           # 生产环境配置
  │           └── schema/                        # 数据库初始化脚本
  └── pom.xml                                    # Maven 依赖管理
```

---

## 5. 关键设计

### 5.1 API 接口规范

#### 5.1.1 统一响应格式

```json
{
  "code": 200,
  "message": "success",
  "data": {},
  "timestamp": "2024-01-01T12:00:00Z"
}
```

| 字段 | 类型 | 说明 |
|------|------|------|
| `code` | Integer | 业务状态码（200=成功，4xx=客户端错误，5xx=服务端错误） |
| `message` | String | 响应消息 |
| `data` | Object | 响应数据（可为 null） |
| `timestamp` | String | 响应时间戳（ISO 8601） |

#### 5.1.2 分页响应格式

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "items": [],
    "total": 100,
    "page": 1,
    "pageSize": 20,
    "totalPages": 5
  },
  "timestamp": "2024-01-01T12:00:00Z"
}
```

#### 5.1.3 错误响应格式

```json
{
  "code": 400,
  "message": "参数校验失败",
  "data": null,
  "errors": [
    { "field": "userName", "message": "用户名不能为空" }
  ],
  "timestamp": "2024-01-01T12:00:00Z"
}
```

### 5.2 安全认证设计

#### 5.2.1 JWT 认证流程

```
┌─────────────────┐     POST /api/auth/login     ┌─────────────────┐
│    客户端        │ ────────────────────────────► │    服务端        │
│                 │                                │                 │
│                 │ ◄───────────────────────────── │                 │
│                 │    返回 JWT Token             │                 │
└─────────────────┘                                └────────┬────────┘
                                                          │
                                                          ▼
┌─────────────────┐     请求头携带 Token           ┌─────────────────┐
│    客户端        │ ────────────────────────────► │    服务端        │
│ Authorization:  │                                │                 │
│ Bearer xxxxxx   │                                │ JwtFilter验证    │
└─────────────────┘                                └─────────────────┘
```

#### 5.2.2 安全配置要点

| 配置项 | 说明 |
|--------|------|
| 放行路径 | `/api/auth/login`, `/api/health`, `/api-docs/**` |
| Token 过期时间 | 访问令牌 15 分钟，刷新令牌 7 天 |
| 密码加密 | BCrypt（强度 10-12） |
| 请求限流 | 60 秒内最多 200 次请求 |

### 5.3 数据库设计原则

#### 5.3.1 实体映射策略

采用 JPA 实体映射，每个 Entity 对应 MySQL 中的一张表：

| MySQL 表名 | Java Entity | 说明 |
|------------|-------------|------|
| `sys_users` | `User.java` | 用户表 |
| `sys_roles` | `Role.java` | 角色表 |
| `sys_menus` | `Menu.java` | 菜单表 |
| `sys_organizations` | `Organization.java` | 组织表 |
| `sys_teams` | `Team.java` | 团队表 |
| `biz_customers` | `Customer.java` | 客户表 |
| `biz_visits` | `Visit.java` | 拜访记录表 |
| `biz_trajectory` | `Trajectory.java` | 轨迹表 |
| `biz_tasks` | `Task.java` | 任务表 |
| `sys_user_roles` | `UserRole.java` | 用户角色关联表 |
| `sys_role_menus` | `RoleMenu.java` | 角色菜单关联表 |

#### 5.3.2 索引设计

为高频查询字段建立索引：

| 表名 | 索引字段 | 索引类型 | 说明 |
|------|----------|----------|------|
| sys_users | `user_name`, `email`, `mobile` | 普通索引 | 登录查询优化 |
| sys_users | `user_name` | 唯一索引 | 用户名唯一约束 |
| sys_roles | `role_code` | 唯一索引 | 角色编码唯一约束 |
| biz_customers | `customer_no`, `manager_id` | 复合索引 | 客户经理查询优化 |
| biz_visits | `visit_date`, `customer_id` | 复合索引 | 拜访记录查询优化 |
| sys_organizations | `org_code` | 唯一索引 | 组织编码唯一约束 |

---

## 6. 部署与集成

### 6.1 环境配置

#### 6.1.1 application.yml（主配置）

```yaml
server:
  port: 8080

spring:
  profiles:
    active: dev
  datasource:
    url: ${DB_URL}
    username: ${DB_USERNAME}
    password: ${DB_PASSWORD}
    driver-class-name: com.mysql.cj.jdbc.Driver
  jpa:
    hibernate:
      ddl-auto: validate
    show-sql: false
    properties:
      hibernate:
        dialect: org.hibernate.dialect.MySQL8Dialect
        format_sql: true

jwt:
  secret: ${JWT_SECRET}
  expiration: 900000
  refresh-expiration: 604800000

logging:
  level:
    com.wzhoubank: DEBUG
    org.springframework.security: INFO
```

#### 6.1.2 application-dev.yml（开发环境）

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/wzhoubank?useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true
    username: root
    password: password
  jpa:
    show-sql: true

jwt:
  secret: dev-secret-key-for-wzhoubank-2024

logging:
  level:
    com.wzhoubank: DEBUG
```

#### 6.1.3 application-prod.yml（生产环境）

```yaml
spring:
  datasource:
    url: ${DB_URL}
    username: ${DB_USERNAME}
    password: ${DB_PASSWORD}
  jpa:
    hibernate:
      ddl-auto: none

jwt:
  secret: ${JWT_SECRET}

logging:
  level:
    com.wzhoubank: INFO
```

### 6.2 启动方式

#### 开发态运行

```bash
mvn spring-boot:run
```

#### 打包构建

```bash
mvn clean package
```

#### 运行打包后的 Jar

```bash
java -jar target/wzhoubank-backend-1.0.0.jar
```

#### Docker 部署

```dockerfile
FROM openjdk:21-jdk-slim
WORKDIR /app
COPY target/wzhoubank-backend-1.0.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

---

## 7. API 兼容性保障

### 7.1 接口迁移策略

| 阶段 | 任务 | 说明 |
|------|------|------|
| 第一阶段 | 搭建基础框架 | Spring Boot 环境、安全配置、基础工具类 |
| 第二阶段 | 迁移核心接口 | 用户认证、用户管理、角色管理 |
| 第三阶段 | 迁移业务接口 | 客户管理、拜访管理、团队管理 |
| 第四阶段 | 迁移系统接口 | 参数管理、字典管理、日志管理 |
| 第五阶段 | 性能测试 | 压力测试、接口调优 |

### 7.2 接口兼容性原则

1. **保持 URL 不变**：沿用原 Express.js 的 API 路径
2. **保持请求格式不变**：JSON 格式不变
3. **保持响应格式不变**：统一响应结构不变
4. **版本控制**：新增接口使用 `/api/v2/` 前缀

---

## 8. 监控与运维

### 8.1 健康检查端点

| 端点 | 说明 |
|------|------|
| `GET /api/health` | 系统健康状态 |
| `GET /api/metrics` | 性能指标（需引入 Micrometer） |

### 8.2 日志规范

| 日志级别 | 使用场景 |
|----------|----------|
| DEBUG | 开发调试信息 |
| INFO | 业务流程记录 |
| WARN | 异常但可恢复的情况 |
| ERROR | 不可恢复的错误 |

---

## 9. 代码质量保障

### 9.1 代码规范

- 遵循 Google Java 代码规范
- 使用 Lombok 简化代码
- 使用 Spring Boot 推荐的注解风格

### 9.2 测试策略

| 测试类型 | 覆盖范围 | 工具 |
|----------|----------|------|
| 单元测试 | Service 层、工具类 | JUnit 5 + Mockito |
| 集成测试 | Controller 层、数据库交互 | Spring Boot Test |
| 接口测试 | API 功能验证 | Postman / RestAssured |

---

## 10. 风险评估与应对

| 风险 | 等级 | 应对措施 |
|------|------|----------|
| 团队技术转型 | 中 | 提供 Spring Boot + JPA 培训，配备技术顾问 |
| API 兼容性问题 | 高 | 保持接口契约不变，进行接口测试 |
| 数据库迁移 | 高 | 制定详细的数据迁移方案，使用 ETL 工具转换 MongoDB 数据到 MySQL |
| 性能差异 | 中 | 进行压力测试，优化 SQL 查询，建立合适的索引 |
| 部署环境差异 | 低 | 使用 Docker 容器化部署，统一环境配置 |

---

## 附录：模块功能清单

### 系统管理模块

| API 路径 | 方法 | 功能 |
|----------|------|------|
| `/api/system/users` | GET/POST | 用户列表/创建 |
| `/api/system/users/{userId}` | GET/PUT/DELETE | 用户详情/更新/删除 |
| `/api/system/roles` | GET/POST | 角色列表/创建 |
| `/api/system/roles/{roleId}` | GET/PUT/DELETE | 角色详情/更新/删除 |
| `/api/system/menus` | GET | 菜单列表 |
| `/api/system/orgs` | GET/POST | 组织列表/创建 |
| `/api/system/teams` | GET/POST | 团队列表/创建 |
| `/api/system/parameters` | GET | 参数列表 |
| `/api/system/dictionaries` | GET | 字典列表 |
| `/api/system/logs` | GET | 日志列表 |

### 业务功能模块

| API 路径 | 方法 | 功能 |
|----------|------|------|
| `/api/customers` | GET/POST | 客户列表/创建 |
| `/api/customers/{id}` | GET/PUT/DELETE | 客户详情/更新/删除 |
| `/api/visits` | GET/POST | 拜访列表/创建 |
| `/api/visits/{id}` | GET/PUT | 拜访详情/更新 |
| `/api/team` | GET | 团队信息 |
| `/api/trajectory` | GET/POST | 轨迹列表/上报 |
| `/api/tasks` | GET/POST | 任务列表/创建 |
| `/api/templates` | GET/POST | 模板列表/创建 |
| `/api/auth/login` | POST | 用户登录 |
| `/api/auth/refresh` | POST | 刷新 Token |