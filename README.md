# DataHub 后端服务

DataHub 是一个基于 Spring Boot 的智能数据管理平台，集成了 AI 推理能力（DJL + ONNX Runtime）和大语言模型（火山引擎豆包），提供数据集管理、模型管理和智能检测等功能。

## 技术栈

| 类别 | 技术 | 版本 |
|------|------|------|
| **核心框架** | Spring Boot | 2.7.18 |
| **JDK** | OpenJDK | 17+ |
| **ORM** | MyBatis-Plus | 3.5.5 |
| **数据库** | MySQL | 8.0.33 |
| **缓存** | Redis | - |
| **连接池** | Druid | 1.2.23 |
| **Web 服务器** | Undertow | - |
| **安全框架** | Spring Security + JWT (Hutool) | - |
| **API 文档** | Knife4j (OpenAPI 3) | 4.5.0 |

### AI/ML 组件

| 组件 | 用途 | 版本 |
|------|------|------|
| DJL (Deep Java Library) | 深度学习框架 | 0.31.0 |
| ONNX Runtime Engine | 模型推理引擎 | 0.31.0 |
| 火山引擎 Ark SDK | 豆包大模型调用 | 0.2.31 |

## 项目结构

```
src/main/java/net/qrxa/
├── Application.java              # 启动类
├── controller/                   # 控制器层 (15个)
│   ├── AuthController            # 认证：登录/注册/密码重置
│   ├── UserController            # 用户管理
│   ├── RoleController            # 角色管理
│   ├── PermissionController      # 权限管理
│   ├── DataSetController         # 数据集管理
│   ├── DataItemController        # 数据项管理
│   ├── DataFieldController       # 数据字段管理
│   ├── DataSetFieldController    # 数据集字段关联
│   ├── DataController            # 数据通用接口
│   ├── ModelCheckLogController   # 模型检测日志
│   ├── AppVersionController      # APP版本管理
│   ├── UserFeedbackController    # 用户反馈
│   ├── OperationLogController    # 操作日志
│   └── VerificationController    # 验证码服务
├── service/                      # 业务逻辑层
├── mapper/                       # MyBatis 映射器
├── model/                        # 数据模型
│   ├── entity/                   # 实体类
│   ├── dto/                      # 数据传输对象
│   ├── vo/                       # 视图对象
│   └── request/response/         # 请求/响应对象
└── framework/                    # 框架组件
    ├── config/                   # 配置类
    │   ├── async/                # 异步配置
    │   ├── email/                # 邮件配置
    │   └── ...
    └── common/                   # 通用功能
        ├── annotation/           # 自定义注解 (@Log, @RateLimiter, @VerifyCode等)
        ├── aspect/               # AOP切面
        ├── cache/                # 缓存服务
        ├── constants/            # 常量定义
        ├── enums/                # 枚举类
        ├── excel/                # Excel导入导出
        ├── exception/            # 全局异常处理
        ├── filter/               # 过滤器 (TraceId等)
        ├── openai/               # 大模型集成 (豆包)
        ├── security/             # 安全相关 (JWT, RBAC)
        ├── storage/              # 文件存储服务
        │   └── chunk/            # 分片上传模块（支持断点续传）
        ├── utils/                # 工具类
        └── verification/         # 验证码服务
```

## 核心功能

### 🔐 用户与权限
- 用户注册/登录（JWT 双令牌机制）
- RBAC 权限控制
- 验证码（图形/邮箱）

### 📊 数据管理
- 数据集 (DataSet) 管理
- 数据项 (DataItem) 管理
- 自定义字段 (DataField) 配置

### 🤖 AI 能力
- ONNX 模型管理与推理
- YOLOv5 目标检测
- 豆包大模型对话（支持深度思考模式）

### 📱 其他
- APP 版本管理
- 用户反馈系统
- 操作日志审计

### 📤 文件存储
- 普通文件上传/下载
- **大文件分片上传**（支持断点续传）
  - 默认分片大小：5MB
  - Redis 存储上传状态，24小时自动过期
  - MD5 校验确保文件完整性

#### 分片上传 API

| 接口 | 方法 | 说明 |
|------|------|------|
| `/storage/chunk/init` | POST | 初始化分片上传，返回uploadId |
| `/storage/chunk/upload/{uploadId}/{chunkIndex}` | POST | 上传单个分片 |
| `/storage/chunk/merge/{uploadId}` | POST | 合并所有分片 |
| `/storage/chunk/progress/{uploadId}` | GET | 获取上传进度 |
| `/storage/chunk/cancel/{uploadId}` | DELETE | 取消上传 |

## 快速开始

### 环境要求

- JDK 17+
- Maven 3.6+
- MySQL 8.0+
- Redis 5.0+

### 本地开发

```bash
# 克隆项目
git clone <repository-url>
cd datahub-serve

# 配置数据库和 Redis
# 修改 src/main/resources/application-mysql.yml
# 修改 src/main/resources/application-redis.yml

# 编译运行
mvn clean package -DskipTests
java -jar target/datahub-serve.jar
```

### 访问地址

- **API 文档 (Knife4j)**：`http://localhost:9009/doc.html`
- **Swagger UI**：`http://localhost:9009/swagger-ui.html`
- **OpenAPI JSON**：`http://localhost:9009/v3/api-docs`

## 配置说明

项目采用 YAML 配置分离：

| 文件 | 说明 |
|------|------|
| `application.yml` | 主配置（服务器/Spring 通用） |
| `application-qrxa.yml` | 业务配置（JWT/邮件/存储/AI） |
| `application-mysql.yml` | MySQL 数据源 |
| `application-redis.yml` | Redis 缓存 |
| `application-knife4j.yml` | API 文档 |
| `application-mybatis-plus.yml` | ORM 配置 |

## 部署

### 构建产物

```bash
mvn clean package -DskipTests
# 输出：target/datahub-serve.jar
```

### Systemd 服务

```ini
[Unit]
Description=DataHub API Service
After=network.target mysql.service redis.service

[Service]
Type=simple
User=root
WorkingDirectory=/opt/datahub
ExecStart=/usr/bin/java -Xms512m -Xmx1024m -jar datahub-serve.jar
Restart=on-failure
RestartSec=10

[Install]
WantedBy=multi-user.target
```

## License

MIT License