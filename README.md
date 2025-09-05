# QRXA 后端服务系统

## 项目简介

QRXA 是一个基于 Spring Boot 2.7.0 的后端服务系统，提供完整的用户认证、授权、数据管理等功能。系统采用 RESTful API 设计风格，集成了多种现代化开发技术和工具，旨在提供高性能、可扩展的企业级应用开发基础框架。

## 技术架构

### 接口文档
- **Knife4j界面**：http://localhost:9004/doc.html
- **传统Swagger界面**：http://localhost:9004/swagger-ui.html
- **OpenAPI定义**：http://localhost:9004/v3/api-docs

### 核心框架

- **Spring Boot 2.7.0**: 提供应用基础框架和自动配置
- **Spring Security**: 提供安全认证和授权
- **MyBatis-Plus 3.5.2**: 增强的 MyBatis ORM 框架
- **Redis**: 提供缓存支持和分布式会话管理
- **JWT**: 基于 Token 的身份验证

### 数据存储

- **MySQL 8.0.29**: 关系型数据库
- **Druid 1.2.20**: 数据库连接池与监控
- **Redis**: 缓存和会话存储

### Web 服务器

- **Undertow**: 高性能、轻量级的 Web 服务器，替代默认的 Tomcat

### 工具集成

- **Knife4j 4.3.0**: API 文档生成和测试工具
- **Lombok**: 简化 Java 代码
- **Hutool 5.8.18**: Java 工具包集合
- **IP2region 2.7.0**: IP 地址定位库
- **Easy-Captcha 1.6.2**: 验证码生成工具
- **Passay 1.6.3**: 密码策略验证工具
- **OSHI 6.4.11**: 系统信息获取工具
- **FastJSON2 2.0.45**: JSON 解析和生成库

### 其他功能

- **邮件发送**: 集成 Spring Mail 与模板引擎
- **验证码**: 算术和字符验证码生成
- **文件上传**: 支持多种文件格式的上传和管理
- **全局异常处理**: 统一的异常处理机制
- **参数验证**: 请求参数校验
- **日志管理**: 基于 Logback 的日志配置

## 项目结构

```
src/main/
├── java/
│   └── net/qrxa/
│       ├── controller/          # 控制器层
│       │   ├── biz/             # 业务控制器
│       │   └── sys/             # 系统管理控制器
│       ├── service/             # 服务层接口
│       ├── mapper/              # MyBatis映射器
│       ├── model/               # 数据模型
│       │   ├── entity/          # 实体类
│       │   ├── dto/             # 数据传输对象
│       │   ├── vo/              # 视图对象
│       │   ├── request/         # 请求参数对象
│       │   ├── response/        # 响应结果对象
│       │   └── enums/           # 枚举类型
│       ├── security/            # 安全认证相关
│       │   ├── config/          # 安全配置
│       │   ├── filter/          # 安全过滤器
│       │   └── service/         # 安全服务
│       ├── framework/           # 框架基础组件
│       │   ├── common/          # 通用功能
│       │   │   ├── annotation/  # 自定义注解
│       │   │   ├── aspect/      # 切面
│       │   │   ├── exception/   # 异常处理
│       │   │   ├── enums/       # 枚举类
│       │   │   └── utils/       # 工具类
│       │   ├── config/          # 配置类
│       │   ├── aspectj/         # AOP切面
│       │   └── properties/      # 属性配置
│       └── Application.java     # 应用启动类
└── resources/
    ├── application.yml          # 应用配置文件
    ├── logback-spring.xml       # 日志配置
    ├── templates/               # 邮件模板等
    └── static/                  # 静态资源
```

## 系统特性

### 用户管理与认证

- 用户注册、登录、修改信息和注销
- 基于JWT的身份验证
- 支持密码强度校验和重置
- 验证码生成与校验
- 安全策略配置与管理

### 权限管理

- 基于角色的访问控制(RBAC)
- 权限粒度控制
- 灵活的权限分配机制
- API接口权限控制

### 日志管理

- 操作日志记录
- 登录日志审计
- 系统日志配置与管理

### 系统监控

- Druid数据库监控
- API访问统计
- 系统资源监控

### 邮件管理

- 邮件模板管理
- 验证码邮件发送
- 邮件发送限制和黑名单
- 自动封禁机制

### 数据安全

- 统一响应格式
- 全局异常处理
- 数据验证与过滤
- 请求限流机制

### API文档

- 集成Knife4j文档
- RESTful API设计
- 接口测试与调试工具

## 配置说明

### 数据库配置

系统默认使用MySQL数据库，通过Druid连接池管理连接。在`application.yml`中配置：

```yaml
spring:
  datasource:
    type: com.alibaba.druid.pool.DruidDataSource
    druid:
      url: jdbc:mysql://your-database-url:3306/qrxa
      username: your-username
      password: your-password
      driver-class-name: com.mysql.cj.jdbc.Driver
```

### Redis配置

系统使用Redis进行缓存和会话管理：

```yaml
spring:
  redis:
    host: your-redis-host
    password: your-redis-password
    port: 6379
    database: 0
```

### 安全配置

安全相关的配置项：

```yaml
qrxa:
  security:
    ignore:
      - /doc.html
      - /v3/api-docs/**
      - /swagger-ui/**
      # 其他不需要认证的路径
  jwt:
    secret: your-jwt-secret
    expiration: 18000000  # JWT过期时间(毫秒)
```

### 邮件配置

邮件服务配置：

```yaml
spring:
  mail:
    host: smtp.example.com
    port: 465
    username: your-email@example.com
    password: your-email-password
    properties:
      mail:
        smtp:
          auth: true
          ssl:
            enable: true
```

### 文件上传配置

```yaml
qrxa:
  storage:
    upload:
      path: /path/to/upload/directory/
      url-prefix: /upload
      suffix: .jpg, .jpeg, .png, .gif, .pdf, .doc, .docx
```

## 安装与部署

### 环境要求

- JDK 1.8+
- Maven 3.6+
- MySQL 8.0+
- Redis 5.0+

### 本地开发

1. 克隆项目到本地

```bash
git clone https://github.com/yourusername/qrxa.git
cd qrxa
```

2. 配置数据库和Redis

修改 `src/main/resources/application.yml` 文件中的数据库和Redis连接信息

3. 编译项目

```bash
mvn clean package -DskipTests
```

4. 运行项目

```bash
java -jar target/qrx-serve.jar
```

### 生产环境部署

1. 安装必要的软件

```bash
# 安装JDK
apt-get update
apt-get install -y openjdk-8-jdk

# 安装MySQL (如果需要)
apt-get install -y mysql-server

# 安装Redis (如果需要)
apt-get install -y redis-server
```

2. 配置数据库

```sql
CREATE DATABASE qrxa DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
CREATE USER 'qrxauser'@'localhost' IDENTIFIED BY 'your_password';
GRANT ALL PRIVILEGES ON qrxa.* TO 'qrxauser'@'localhost';
FLUSH PRIVILEGES;
```

3. 部署项目

```bash
# 创建目录
mkdir -p /opt/qrxa
# 复制JAR包
cp qrx-serve.jar /opt/qrxa/
# 创建存储目录
mkdir -p /mnt/data/qrxa/storage/
```

4. 创建系统服务

创建 `/etc/systemd/system/qrxa.service` 文件：

```
[Unit]
Description=QRXA Application
After=syslog.target network.target

[Service]
User=root
WorkingDirectory=/opt/qrxa
ExecStart=/bin/java -Xms512m -Xmx1024m -jar qrx-serve.jar
SuccessExitStatus=143
TimeoutStopSec=10
Restart=on-failure
RestartSec=5

[Install]
WantedBy=multi-user.target
```

5. 启动服务

```bash
systemctl daemon-reload
systemctl enable qrxa.service
systemctl start qrxa.service
```

## API接口说明

系统提供了完整的RESTful API，主要分为以下几个模块：

### 认证接口

- `POST /auth/login`: 用户登录
- `POST /auth/register`: 用户注册
- `POST /auth/sendCode`: 发送重置密码验证码
- `POST /auth/resetPassword`: 重置密码
- `GET /auth/captcha`: 获取验证码

### 用户管理接口

- `GET /sys/user/list`: 获取用户列表
- `GET /sys/user/info/{id}`: 获取用户详情
- `POST /sys/user/add`: 添加用户
- `PUT /sys/user/update`: 更新用户信息
- `DELETE /sys/user/delete/{id}`: 删除用户

### 角色权限接口

- `GET /sys/role/list`: 获取角色列表
- `POST /sys/role/add`: 添加角色
- `GET /sys/permission/list`: 获取权限列表
- `POST /sys/permission/add`: 添加权限

### 文件管理接口

- `POST /file/imgUpload`: 上传图片文件
- `GET /storage/{fileName}`: 访问上传的文件

### 系统监控接口

- `GET /sys/data/server`: 获取服务器信息
- `GET /sys/operationLog/list`: 获取操作日志

### API文档

在开发环境中，可以通过以下URL访问API文档：

- Knife4j文档：`http://localhost:9004/doc.html`
- Swagger UI：`http://localhost:9004/swagger-ui.html`

## 贡献指南

### 代码规范

- 遵循阿里巴巴Java开发手册规范
- 使用统一的代码格式化工具
- 提交代码前进行本地测试

### 提交流程

1. Fork 本仓库
2. 创建您的特性分支 (`git checkout -b feature/AmazingFeature`)
3. 提交您的更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 开启一个 Pull Request

### 版本控制

项目使用[语义化版本控制](https://semver.org/)。版本格式为：`主版本号.次版本号.修订号`。

## 许可证

本项目采用 MIT 许可证 - 详见 LICENSE 文件

## 联系方式

- 项目维护者: 您的名字
- 邮箱: your.email@example.com 