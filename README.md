# AI Teacher Server

## 1. 项目介绍

`ai-teacher-server` 是一个基于 `Spring Boot + MyBatis` 开发的 Web 服务端项目，面向 AI 教育类业务场景。

当前项目已完成 `user` 用户模块的基础能力开发，主要包括：

- 短信验证码发送
- 用户注册
- 用户登录
- 查看用户基础信息
- 编辑用户基础信息

项目在单模块 Maven 工程中采用 DDD 分层设计思想，按职责将代码划分为接口层、应用层、领域层和基础设施层，方便后续继续扩展更多业务模块。

当前已支持三种短信发送模式：

- `mock`：本地联调使用，接口返回调试验证码
- `aliyun`：接入阿里云短信
- `tencent`：接入腾讯云短信

同时项目已集成 Swagger/OpenAPI，便于接口调试与联调。

## 2. 项目模块划分

项目虽然是单模块 Maven 工程，但代码内部按 DDD 方式进行分层组织。

### 2.1 目录结构

```text
src/main/java/com/aiteacher/server
├── AiTeacherServerApplication.java
├── common
│   ├── api
│   ├── exception
│   ├── model
│   └── util
├── config
└── user
    ├── application
    │   ├── command
    │   ├── dto
    │   └── service
    ├── domain
    │   ├── model
    │   ├── repository
    │   └── service
    ├── infrastructure
    │   ├── persistence
    │   │   ├── mapper
    │   │   └── po
    │   ├── repository
    │   └── sms
    └── interfaces
        └── rest
```

### 2.2 分层说明

#### `common`

通用基础能力，包含：

- `api`：统一响应体
- `exception`：全局异常处理、业务异常定义
- `model`：通用枚举和模型
- `util`：工具类

#### `config`

项目级配置类，例如 Swagger/OpenAPI 配置。

#### `user/interfaces`

接口层，对外提供 REST API，负责接收请求、参数校验和返回结果。

#### `user/application`

应用层，负责业务流程编排和用例实现，例如：

- 发送短信验证码
- 用户注册
- 用户登录
- 查询和修改个人资料

#### `user/domain`

领域层，包含领域模型、仓储接口和领域服务，负责表达核心业务规则。

#### `user/infrastructure`

基础设施层，负责技术实现细节，包括：

- MyBatis 持久化实现
- Repository 实现
- 短信服务实现
- 第三方服务对接

## 3. 项目如何编译和运行

### 3.1 环境要求

- JDK 17
- Maven 3.8+
- MySQL 8.x

### 3.2 初始化数据库

1. 先创建数据库：

```sql
CREATE DATABASE ai_teacher DEFAULT CHARACTER SET utf8mb4;
```

2. 执行建表脚本：

```text
src/main/resources/schema.sql
```

默认包含以下表：

- `ai_user`
- `user_sms_code`
- `user_login_token`

### 3.3 修改配置文件

配置文件位置：

```text
src/main/resources/application.yml
```

重点配置项：

#### 数据库配置

```yml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/ai_teacher?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Shanghai
    username: root
    password: root
```

#### 短信配置

默认使用 mock 模式：

```yml
sms:
  provider: mock
```

可选值：

- `mock`
- `aliyun`
- `tencent`

如果使用阿里云短信：

```yml
sms:
  provider: aliyun
  aliyun:
    access-key-id: your-access-key-id
    access-key-secret: your-access-key-secret
    sign-name: your-sign-name
    template-code:
      REGISTER: your-register-template-code
      LOGIN: your-login-template-code
```

如果使用腾讯云短信：

```yml
sms:
  provider: tencent
  tencent:
    secret-id: your-secret-id
    secret-key: your-secret-key
    sdk-app-id: your-sdk-app-id
    sign-name: your-sign-name
    template-id:
      REGISTER: your-register-template-id
      LOGIN: your-login-template-id
```

### 3.4 编译项目

在项目根目录执行：

```bash
mvn clean package -DskipTests
```

编译成功后会在 `target/` 目录下生成 jar 包。

### 3.5 运行项目

方式一：使用 Maven 启动

```bash
mvn spring-boot:run
```

方式二：使用打包后的 jar 启动

```bash
java -jar target/ai-teacher-server-0.0.1-SNAPSHOT.jar
```

默认启动端口：

```text
8080
```

### 3.6 Swagger 文档地址

项目启动后可访问：

- Swagger UI: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
- OpenAPI JSON: [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)

### 3.7 当前已提供的用户接口

- `POST /api/users/sms-code/send`
- `POST /api/users/register`
- `POST /api/users/login`
- `GET /api/users/me`
- `PUT /api/users/me`
