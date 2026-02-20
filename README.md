# 智能代理统一管理平台

## 项目概述

这是一个基于微服务架构的智能代理统一管理平台，为AI代理提供统一的管理、监控、日志记录和成本分析功能。平台采用Spring Boot构建，遵循现代云原生架构模式。

## 系统架构

平台包含以下核心服务：

- **认证服务** (端口 8081): 用户认证和授权管理
- **代理服务** (端口 8082): 代理生命周期管理和版本控制
- **日志服务** (端口 8083): 日志收集、存储和追踪跟踪
- **监控服务** (端口 8084): 实时监控和告警系统
- **成本服务** (端口 8085): 成本分析和报告生成

## 技术栈

- **后端框架**: Java 17, Spring Boot 3.2
- **数据库**: PostgreSQL 15
- **搜索引擎**: Elasticsearch 8.11
- **缓存系统**: Redis 7
- **消息队列**: Apache Kafka
- **容器化**: Docker, Docker Compose
- **安全框架**: JWT, Spring Security
- **配置管理**: 集中式配置文件管理

## 快速开始

### 环境要求

- Docker 和 Docker Compose
- Java 17 (开发环境)
- Maven 3.8+

### 启动步骤

1. **克隆项目并进入目录**
   ```bash
   cd agent-platform
   ```

2. **使用Docker Compose启动所有服务**
   ```bash
   docker-compose up -d
   ```

3. **构建Java服务** (可选，Docker Compose会自动构建)
   ```bash
   mvn clean install -DskipTests
   ```

4. **访问各服务**
   - 认证服务: http://localhost:8081
   - 代理服务: http://localhost:8082
   - 日志服务: http://localhost:8083
   - 监控服务: http://localhost:8084
   - 成本服务: http://localhost:8085

### API 使用示例

#### 用户认证
```bash
# 注册新用户
curl -X POST http://localhost:8081/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "password": "password",
    "email": "admin@example.com",
    "role": "ADMIN",
    "department": "IT"
  }'

# 用户登录
curl -X POST http://localhost:8081/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "password": "password"
  }'
```

#### 代理管理
```bash
# 创建新代理 (需要认证)
curl -X POST http://localhost:8082/agents \
  -H "Content-Type: application/json" \
  -H "X-User-Id: 1" \
  -d '{
    "name": "MyAgent",
    "description": "示例AI代理",
    "endpointUrl": "http://agent-endpoint.com",
    "framework": "LANGCHAIN"
  }'
```

#### 日志收集
```bash
# 提交日志记录
curl -X POST http://localhost:8083/logs/collect \
  -H "Content-Type: application/json" \
  -d '{
    "traceId": "trace-123",
    "agentId": "agent-1",
    "userId": "user-1",
    "requestTime": "2024-01-01T10:00:00",
    "responseTime": "2024-01-01T10:00:01",
    "status": "SUCCESS",
    "inputTokens": 100,
    "outputTokens": 200,
    "cost": 0.05
  }'
```

## 服务详解

### 认证服务
- 用户注册和身份认证
- JWT令牌管理
- 基于角色的访问控制(RBAC)
- 密码加密存储

### 代理服务
- 代理的增删改查操作
- 版本管理和控制
- 灰度发布配置
- 代理状态跟踪

### 日志服务
- 日志收集和存储
- Elasticsearch集成
- 追踪和跨度跟踪
- 日志搜索和导出功能

### 监控服务
- 实时指标收集
- 告警规则管理
- 通知配置
- Prometheus集成

### 成本服务
- 成本计算和跟踪
- Token使用分析
- 成本趋势报告
- 预算管理

## 配置管理

项目已实现配置文件的集中管理，通过共享配置减少重复配置项。

### 配置架构

- **共享配置**: 位于`common/src/main/resources/`目录
  - `application-common.yml`: Redis、日志、管理端点等通用配置
  - `application-datasource.yml`: PostgreSQL和JPA配置

- **服务配置**: 各服务的`application.yml`文件
  - 引入共享配置
  - 保留服务特有配置

### 主要配置选项

- 数据库连接设置
- Redis配置
- Elasticsearch连接地址
- JWT密钥和过期时间
- 日志级别设置

详细配置管理说明请参考 [CONFIGURATION-GUIDE.md](CONFIGURATION-GUIDE.md)

## 开发指南

### 源码构建

1. **构建所有模块**
   ```bash
   mvn clean install
   ```

2. **单独运行服务**
   ```bash
   cd auth-service
   mvn spring-boot:run
   ```

### 测试

使用Maven运行测试：
```bash
mvn test
```

### 代码质量

项目采用以下工具和规范：
- Lombok减少样板代码
- MapStruct对象映射
- Spring Boot数据验证
- 完善的异常处理机制

## 部署说明

### 生产环境注意事项

- 使用正确的TLS/SSL证书
- 配置外部数据库实例
- 设置适当的监控和告警
- 实现服务网格进行服务间通信
- 使用外部密钥管理

### 系统扩展

微服务架构支持独立扩展：
- 根据代理使用情况扩展代理服务
- 根据日志量扩展日志服务
- 根据指标收集需求扩展监控服务

## 贡献指南

1. Fork项目仓库
2. 创建功能分支
3. 实现您的更改
4. 添加相应的测试
5. 提交拉取请求

## 许可证

本项目采用MIT许可证 - 详见LICENSE文件。

## 技术支持

如需技术支持和疑问解答：
- 在GitHub仓库中创建Issue
- 查看`docs/`目录中的文档
- 参考Spring Doc生成的API文档
