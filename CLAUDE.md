# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## 项目概览

这是一个基于微服务架构的智能代理统一管理平台，使用 Spring Boot 构建。平台包含以下核心服务：

- **Auth Service** (端口 8081): 认证和授权管理
- **Agent Service** (端口 8082): 代理生命周期管理和版本控制
- **Logging Service** (端口 8083): 日志收集、存储和追踪
- **Monitor Service** (端口 8084): 实时监控和告警
- **Cost Service** (端口 8085): 成本分析和报告

## 技术栈

- **后端**: Java 17, Spring Boot 3.2
- **数据库**: PostgreSQL 15
- **搜索引擎**: Elasticsearch 8.11
- **缓存**: Redis 7
- **消息队列**: Apache Kafka
- **容器化**: Docker, Docker Compose
- **安全**: JWT, Spring Security

## 常用命令

### 构建和运行

```bash
# 启动所有基础设施服务
./build-and-run.sh

# 仅启动基础设施 (PostgreSQL, Elasticsearch, Redis, Kafka)
docker-compose up -d postgres elasticsearch redis kafka zookeeper

# 启动所有应用服务
docker-compose up -d auth-service agent-service logging-service monitor-service cost-service

# 构建Java服务
mvn clean install -DskipTests

# 构建并运行单个服务
cd agent-service && mvn spring-boot:run
```

### 测试

```bash
# 运行所有测试
./run-tests.sh

# 运行特定服务的测试
cd agent-service && mvn test

# 运行单个测试类
mvn test -Dtest=AgentServiceTest

# 运行单个测试方法
mvn test -Dtest=AgentServiceTest#testCreateAgent
```

### 开发工具

```bash
# 查看服务日志
docker-compose logs -f auth-service
docker-compose logs -f agent-service

# 检查服务健康状态
curl http://localhost:8081/actuator/health
curl http://localhost:8082/actuator/health

# 停止所有服务
docker-compose down

# 清理Docker卷
docker-compose down -v
```

## 代码架构

### 服务结构

每个微服务遵循标准的Spring Boot结构：

```
service-name/
├── src/main/java/com/agentplatform/service-name/
│   ├── ServiceNameApplication.java     # 主应用类
│   ├── controller/                     # REST控制器
│   ├── service/                        # 业务逻辑层
│   ├── repository/                     # 数据访问层
│   ├── entity/                         # JPA实体
│   └── config/                         # 配置类
├── src/test/java/                      # 测试代码
└── src/main/resources/
    ├── application.yml                 # 服务配置
    └── data.sql                        # 初始化数据 (可选)
```

### 共享组件

`common/` 目录包含所有服务共享的组件：
- DTOs (数据传输对象)
- 异常处理
- 通用工具类
- 安全配置

### 配置文件结构

每个服务都有独立的 `application.yml` 配置：

```yaml
server:
  port: ${SERVICE_PORT}

spring:
  datasource:
    url: ${SPRING_DATASOURCE_URL}
    username: ${SPRING_DATASOURCE_USERNAME}
    password: ${SPRING_DATASOURCE_PASSWORD}
  redis:
    host: ${SPRING_REDIS_HOST}
    port: ${SPRING_REDIS_PORT}
```

## API 端点

### 认证服务 (8081)
- `POST /api/auth/login` - 用户登录
- `POST /api/auth/register` - 用户注册
- `POST /api/auth/refresh` - 刷新令牌

### 代理服务 (8082)
- `GET /api/agents` - 获取所有代理
- `POST /api/agents` - 创建新代理
- `GET /api/agents/{id}` - 获取特定代理
- `PUT /api/agents/{id}` - 更新代理
- `DELETE /api/agents/{id}` - 删除代理

### 日志服务 (8083)
- `GET /api/logs` - 查询日志
- `GET /api/logs/{id}` - 获取特定日志
- `GET /api/logs/trace/{traceId}` - 获取追踪日志

### 监控服务 (8084)
- `GET /api/metrics` - 获取监控指标
- `GET /api/alerts` - 获取告警信息
- `POST /api/alerts` - 创建告警

### 成本服务 (8085)
- `GET /api/costs` - 获取成本分析
- `GET /api/costs/reports` - 获取成本报告
- `POST /api/costs/analysis` - 执行成本分析

## 数据库结构

### PostgreSQL 表

主要实体包括：
- `agents` - 代理信息
- `agent_versions` - 代理版本
- `users` - 用户信息
- `monitoring_metrics` - 监控指标
- `cost_records` - 成本记录

### Elasticsearch 索引

- `logs-*` - 日志数据
- `traces-*` - 追踪数据

## 开发指南

### 添加新功能

1. 在相应的服务中创建新的实体类
2. 创建对应的Repository接口
3. 实现Service业务逻辑
4. 创建Controller REST端点
5. 编写单元测试和集成测试

### 代码风格

- 使用Java 17特性（记录类、模式匹配等）
- 遵循Spring Boot最佳实践
- 使用Lombok减少样板代码
- 实现适当的异常处理
- 添加详细的JavaDoc注释

### 测试策略

- 单元测试：测试业务逻辑 (@Service测试)
- 集成测试：测试数据库操作和API端点
- 使用TestContainers进行数据库集成测试
- 确保测试覆盖率至少达到80%

## 调试技巧

### 常见问题解决

1. **服务无法启动**：检查端口冲突和依赖服务状态
2. **数据库连接失败**：验证PostgreSQL连接配置
3. **Elasticsearch连接失败**：检查Elasticsearch服务状态
4. **Redis连接失败**：验证Redis配置和服务状态

### 日志分析

- 查看Docker容器日志：`docker-compose logs -f service-name`
- 检查应用日志级别设置
- 使用Kibana分析Elasticsearch中的日志

## 部署说明

### 环境变量

确保设置以下环境变量：

```bash
# 数据库配置
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/agent_platform
SPRING_DATASOURCE_USERNAME=admin
SPRING_DATASOURCE_PASSWORD=password

# Redis配置
SPRING_REDIS_HOST=localhost
SPRING_REDIS_PORT=6379

# Elasticsearch配置
SPRING_ELASTICSEARCH_URIS=http://localhost:9200
```

### 生产部署

- 使用Docker Swarm或Kubernetes进行生产部署
- 配置适当的监控和告警
- 实现CI/CD流水线
- 使用环境特定的配置文件

## 版本控制工作流

### Git 仓库信息

- **远程仓库**: https://github.com/MoJi-X/agent-platform-demo.git
- **当前分支**: java-mvp-v0.1
- **Git用户**: loiter (1378409548@qq.com)

### 自动提交规范

Claude Code 在进行代码修改时将自动执行以下版本控制流程：

#### 自动提交触发条件

当进行以下操作时，将自动创建git提交：
- 创建新文件
- 修改现有代码文件
- 重构代码结构
- 添加新功能
- 修复bug
- 更新配置文件

#### 提交信息格式

提交信息将遵循以下格式：
```
<Type>: <Subject>

<Body>

Co-Authored-By: Claude Opus 4.5 <noreply@anthropic.com>
```

**Type 类型**:
- `feat`: 新功能
- `fix`: 错误修复
- `docs`: 文档更新
- `style`: 代码格式调整
- `refactor`: 代码重构
- `test`: 测试相关
- `chore`: 构建过程或辅助工具的变动

**Subject 主题**:
- 简明扼要地描述更改内容
- 使用中文描述
- 不超过50个字符

**Body 正文**:
- 详细描述更改的具体内容
- 说明修改原因和影响
- 列出新增或修改的文件

#### 示例提交信息

```
feat: 添加用户认证功能

- 实现JWT令牌生成和验证
- 添加用户登录和注册接口
- 配置Spring Security安全框架
- 创建用户权限管理模块

影响文件:
- auth-service/src/main/java/com/agentplatform/auth/service/AuthService.java
- auth-service/src/main/java/com/agentplatform/auth/controller/AuthController.java
- auth-service/src/main/java/com/agentplatform/auth/config/SecurityConfig.java

Co-Authored-By: Claude Opus 4.5 <noreply@anthropic.com>
```

#### 分支管理策略

- **主分支**: `java-mvp-v0.1` - 当前开发分支
- **功能分支**: 新功能开发时创建临时分支
- **发布分支**: 版本发布时创建

#### 常用Git命令

```bash
# 查看当前状态
git status

# 查看提交历史
git log --oneline

# 查看分支信息
git branch -a

# 推送到远程仓库
git push origin java-mvp-v0.1

# 拉取最新代码
git pull origin java-mvp-v0.1
```

#### 版本控制最佳实践

1. **频繁提交**: 每次完成一个小功能或修复就提交
2. **清晰描述**: 提交信息要清晰描述更改内容
3. **原子提交**: 每次提交只包含相关的更改
4. **及时推送**: 提交后及时推送到远程仓库
5. **分支保护**: 重要分支设置保护规则

#### 忽略文件配置

已配置的 `.gitignore` 文件将自动忽略：
- Maven构建输出 (`target/`)
- IDE配置文件 (`.idea/`, `*.iml`)
- 日志文件 (`logs/`, `*.log`)
- 敏感配置文件
- 操作系统临时文件