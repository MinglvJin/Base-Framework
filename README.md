# Base Framework

Spring Boot 4.0 + Java 21 轻量级后端基础框架，提供开箱即用的统一响应、全局异常处理、MyBatis-Plus 数据库访问、JWT 认证鉴权（RBAC）、链路追踪和操作日志。

## 技术栈

| 技术 | 版本 | 说明 |
|------|------|------|
| Spring Boot | 4.0.6 | Servlet 栈（WebMVC），虚拟线程 |
| Java | 21 | Records, Pattern Matching, Virtual Threads |
| MyBatis-Plus | 3.5.15 | Boot 4 原生 Starter |
| Spring Security | 7.x | 无状态 JWT 认证 |
| JJWT | 0.12.6 | HMAC-SHA JWT |
| H2 | managed | 开发数据库 |
| MySQL | managed | 生产数据库 |

## 快速开始

```bash
# 克隆项目
git clone <repo-url>
cd base-framework

# 启动（dev 环境：H2 内存数据库 + DEBUG 日志 + 虚拟线程）
mvn spring-boot:run -Dspring-boot.run.profiles=dev

# 运行测试（98 个测试）
mvn test

# 生产构建（默认无 profile，需配置 JWT_SECRET 等环境变量）
mvn clean package
java -jar target/base-framework-*.jar --spring.profiles.active=prod
```

启动后访问：
- 应用：`http://localhost:8080`
- H2 控制台：`http://localhost:8080/h2-console`（JDBC URL: `jdbc:h2:mem:baseframework`）

## 登录测试

内置管理员账号：`admin` / `admin123`

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'
```

响应示例：
```json
{
  "code": 200,
  "message": "Success",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiJ9...",
    "userId": 1,
    "username": "admin"
  },
  "timestamp": 1778342339000
}
```

使用 Token 访问受保护接口：
```bash
curl http://localhost:8080/api/products \
  -H "Authorization: Bearer <token>"
```

## 项目结构

```
com.ander
├── BaseFrameworkApplication.java     ← 启动类，组件扫描根
├── baseframework                     ← 框架基础设施
│   ├── common                        # 统一响应体、错误码、业务异常
│   │   ├── result/Result.java
│   │   └── exception/
│   ├── web                           # 全局异常拦截器
│   │   └── handler/
│   ├── data                          # MyBatis-Plus 配置、实体基类、自动填充
│   │   ├── config/
│   │   ├── entity/BaseEntity.java
│   │   └── handler/
│   ├── logging                       # 链路追踪、访问日志、操作日志
│   │   ├── filter/
│   │   ├── annotation/
│   │   └── aspect/
│   └── security                      # JWT 认证、RBAC 权限、Spring Security
│       ├── config/
│       ├── controller/
│       ├── entity/  (User, Role, Permission…)
│       ├── filter/
│       ├── jwt/
│       └── aspect/
└── example                           ← 示例业务模块（展示框架用法）
    ├── entity/Product.java
    ├── mapper/ProductMapper.java
    ├── dto/
    ├── service/ProductService.java
    └── controller/ProductController.java
```

## API 端点

### Auth

| Method | Path | Auth | Description |
|--------|------|------|-------------|
| POST | `/api/auth/login` | 无 | 登录，返回 JWT Token |

### 商品管理（示例模块）

| Method | Path | Permission | Description |
|--------|------|------------|-------------|
| GET | `/api/products` | PRODUCT:READ | 分页列表（支持 keyword 搜索） |
| GET | `/api/products/{id}` | PRODUCT:READ | 查询详情 |
| POST | `/api/products` | PRODUCT:CREATE | 创建商品 |
| PUT | `/api/products/{id}` | PRODUCT:UPDATE | 更新商品 |
| PUT | `/api/products/{id}/toggle-active` | PRODUCT:UPDATE | 上下架切换 |
| DELETE | `/api/products/{id}` | PRODUCT:DELETE | 删除商品 |

### 测试端点

| Method | Path | Permission | Description |
|--------|------|------------|-------------|
| GET | `/api/test/public` | 无 | 公开端点 |
| GET | `/api/test/protected` | USER:READ | 需要 USER:READ 权限 |
| DELETE | `/api/test/admin` | USER:DELETE | 需要 USER:DELETE 权限 |

## 框架能力一览

### 统一响应体

所有接口返回统一格式 `Result<T>`：

```json
{"code":200, "message":"Success", "data":{...}, "timestamp":1778342339000}
```

### 全局异常处理

- 业务异常 → `BusinessException(ErrorCode)` → 自动转为 `Result`
- 参数校验 → `@Valid` + Jakarta Validation → `Result(code=4000)`
- 权限不足 → `@RequirePermission` → `Result(code=4003)`
- 未登录 → Spring Security 拦截 → 403

### 链路追踪

- 每个请求自动生成 `traceId`，注入 MDC + 响应头 `X-Trace-Id`
- 上游传入 `X-Trace-Id` 头时自动复用，支持分布式追踪
- 访问日志：`ACCESS GET /api/products -> 200 [15ms]`

### 操作日志

```java
@OperationLog(module = "Product", operation = "Create")
@PostMapping
public Result<ProductResponse> create(@Valid @RequestBody ProductRequest request) { ... }
```

自动记录：类名、方法名、模块、操作、耗时、结果。

### 权限校验

```java
@RequirePermission("PRODUCT:DELETE")
@DeleteMapping("/{id}")
public Result<Void> delete(@PathVariable Long id) { ... }
```

权限粒度：`模块:操作`（如 `USER:CREATE`、`PRODUCT:READ`）。支持 5 表 RBAC 模型。

### 数据访问

继承 `BaseEntity` 获得 `id`、`createTime`、`updateTime`、`creatorId` 自动填充：

```java
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("example_product")
public class Product extends BaseEntity { ... }
```

继承 `BaseMapper<T>` 获得 CRUD + 分页 + Lambda 查询：

```java
@Mapper
public interface ProductMapper extends BaseMapper<Product> { }
```

## 扩展方式（模式 A）

业务代码放在 `com.ander` 下的新包中，Spring Boot 自动扫描：

```
com.ander
├── baseframework/          ← 框架（不动）
└── myapp/                  ← 你的业务模块
    ├── controller/
    ├── service/
    ├── mapper/
    ├── entity/
    └── dto/
```

参考 `com.ander.example` 包的实现即可。

## 配置

### application.yml（共享配置）
```yaml
spring.threads.virtual.enabled: true     # 虚拟线程
jwt.validity-ms: 86400000              # Token 有效期 24h
# jwt.secret 不在此处配置，由 profile 或环境变量注入
```

### application-dev.yml
- H2 内存数据库
- SQL 自动初始化（schema.sql + data.sql）
- DEBUG 日志 + MyBatis SQL 输出
- JWT 密钥自动注入（default dev secret，可通过 `JWT_SECRET` 环境变量覆盖）

### application-prod.yml
- MySQL（通过 `DB_USERNAME` / `DB_PASSWORD` 环境变量配置）
- INFO 日志
- SQL 初始化关闭（建议使用 Flyway 迁移）
- **必须配置 `JWT_SECRET` 环境变量**，否则启动失败

## 测试

98 个测试，覆盖：

| 测试类 | 数量 | 内容 |
|--------|------|------|
| `ResultTest` | 12 | 统一响应体 |
| `BusinessExceptionTest` | 7 | 业务异常 |
| `GlobalExceptionHandlerTest` | 8 | 异常处理 |
| `DataIntegrationTest` | 10 | MyBatis-Plus CRUD |
| `TraceIdFilterTest` | 4 | 链路追踪 |
| `AccessLogFilterTest` | 3 | 访问日志 |
| `JwtTokenProviderTest` | 13 | JWT 令牌 |
| `SecurityIntegrationTest` | 20 | 安全集成（登录 + 权限 + 上下文隔离） |
| `ProductIntegrationTest` | 11 | 示例模块端到端 |
| `BaseFrameworkApplicationTests` | 1 | 上下文加载 |
| `SensitiveDataMaskerTest` | 9 | 请求体脱敏（password/token/secret） |

```bash
mvn test                           # 全量
mvn test -Dtest=ClassName#method   # 单个方法
```

## License

MIT
