# 智能体统一管理与运营中台 - MVP Demo搭建计划

## 1. 项目概述

基于PRD文档，本计划旨在快速搭建一个可演示的MVP（最小可行产品），展示智能体统一管理与运营中台的核心功能。MVP版本将聚焦于PRD中V1.0的核心功能点，确保在有限时间内交付一个功能完整、可运行的演示系统。

## 2. 核心目标

- ✅ 展示智能体接入注册功能
- ✅ 实现基础权限管理
- ✅ 提供监控仪表盘
- ✅ 演示日志溯源功能
- ✅ 展示成本分析能力

## 3. 技术架构选型

### 3.1 后端技术栈
- **框架**: Spring Boot 3.x (Java 17)
- **数据库**: PostgreSQL + Elasticsearch (日志存储)
- **缓存**: Redis
- **监控**: Prometheus + Grafana (可选)
- **认证**: Spring Security + JWT
- **API文档**: SpringDoc OpenAPI 3

### 3.2 前端技术栈
- **框架**: Vue 3 + TypeScript
- **状态管理**: Pinia
- **UI组件**: Element Plus
- **图表**: ECharts
- **构建工具**: Vite

### 3.3 部署架构
- **容器化**: Docker + Docker Compose
- **本地开发**: 单机部署所有服务

## 4. MVP功能模块规划

### 4.1 第一阶段：基础架构 (预计时间：2天)

#### 4.1.1 后端基础服务
- [ ] 项目初始化与Maven配置
- [ ] 数据库设计与建表
- [ ] 用户认证与权限系统
- [ ] 基础CRUD API开发
- [ ] 日志采集SDK设计

#### 4.1.2 前端基础框架
- [ ] Vue项目初始化
- [ ] 路由配置 (Vue Router)
- [ ] 状态管理设置 (Pinia)
- [ ] UI组件库集成 (Element Plus)
- [ ] 登录页面开发

### 4.2 第二阶段：核心功能 (预计时间：5天)

#### 4.2.1 智能体管理模块
- [ ] 智能体注册表单 (手动注册)
- [ ] 智能体列表页面
- [ ] 智能体详情页面
- [ ] 版本管理基础功能
- [ ] 智能体状态管理

#### 4.2.2 监控仪表盘
- [ ] 全局监控概览页面
- [ ] 实时指标展示
- [ ] 调用趋势图表
- [ ] 基础告警展示

#### 4.2.3 日志溯源系统
- [ ] 日志采集接口
- [ ] 日志查询页面
- [ ] 调用链ID查询功能
- [ ] 日志详情展示

### 4.3 第三阶段：增强功能 (预计时间：3天)

#### 4.3.1 成本分析模块
- [ ] 成本统计接口
- [ ] 成本展示页面
- [ ] 简单报表导出

#### 4.3.2 告警系统
- [ ] 基础告警规则配置
- [ ] 告警通知模拟
- [ ] 告警历史记录

## 5. 数据库设计

### 5.1 核心表结构

#### 用户表 (users)
```sql
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    email VARCHAR(100),
    role VARCHAR(20) NOT NULL, -- ADMIN, DEVELOPER, OBSERVER
    department VARCHAR(50),
    created_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP DEFAULT NOW()
);
```

#### 智能体表 (agents)
```sql
CREATE TABLE agents (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    endpoint_url VARCHAR(255),
    health_check_url VARCHAR(255),
    framework VARCHAR(50), -- LangChain, Dify
    status VARCHAR(20) DEFAULT 'INACTIVE', -- ACTIVE, INACTIVE, MAINTENANCE
    owner_id BIGINT REFERENCES users(id),
    created_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP DEFAULT NOW()
);
```

#### 智能体版本表 (agent_versions)
```sql
CREATE TABLE agent_versions (
    id BIGSERIAL PRIMARY KEY,
    agent_id BIGINT REFERENCES agents(id),
    version VARCHAR(50) NOT NULL,
    config JSONB,
    prompt_template TEXT,
    is_active BOOLEAN DEFAULT false,
    created_at TIMESTAMP DEFAULT NOW()
);
```

#### 调用日志表 (调用Elasticsearch存储)
```json
{
  "trace_id": "uuid",
  "agent_id": "string",
  "user_id": "string",
  "request_time": "timestamp",
  "response_time": "timestamp",
  "duration": "integer",
  "status": "string",
  "error_message": "text",
  "input_tokens": "integer",
  "output_tokens": "integer",
  "cost": "decimal"
}
```

## 6. API接口设计

### 6.1 认证相关
- `POST /api/auth/login` - 用户登录
- `POST /api/auth/refresh` - 刷新Token
- `GET /api/auth/me` - 获取当前用户信息

### 6.2 智能体管理
- `GET /api/agents` - 获取智能体列表
- `POST /api/agents` - 创建智能体
- `GET /api/agents/{id}` - 获取智能体详情
- `PUT /api/agents/{id}` - 更新智能体
- `DELETE /api/agents/{id}` - 删除智能体
- `GET /api/agents/{id}/versions` - 获取版本列表
- `POST /api/agents/{id}/versions` - 创建版本

### 6.3 监控相关
- `GET /api/monitoring/overview` - 获取监控概览
- `GET /api/monitoring/agents/{id}/metrics` - 获取智能体指标
- `GET /api/monitoring/costs` - 获取成本分析

### 6.4 日志相关
- `POST /api/logs/collect` - 日志采集
- `GET /api/logs/search` - 日志搜索
- `GET /api/logs/trace/{traceId}` - 调用链查询

## 7. 前端页面规划

### 7.1 登录页面
- 用户名/密码登录
- 角色选择展示

### 7.2 仪表盘页面
- 核心指标卡片
- 调用趋势图
- 告警概览

### 7.3 智能体管理页面
- 智能体列表
- 智能体创建表单
- 智能体详情页
- 版本管理

### 7.4 日志查询页面
- 搜索过滤器
- 日志列表
- 调用链详情

### 7.5 成本分析页面
- 成本趋势图
- 成本明细表
- 导出功能

## 8. 开发环境搭建

### 8.1 后端环境
```bash
# 创建Spring Boot项目
spring init --dependencies=web,data-jpa,security,postgresql,redis elasticsearch-demo

# 配置数据库
spring.datasource.url=jdbc:postgresql://localhost:5432/agent_platform
spring.elasticsearch.uris=http://localhost:9200
```

### 8.2 前端环境
```bash
# 创建Vue项目
npm create vite@latest frontend -- --template vue-ts
cd frontend
npm install element-plus pinia echarts axios @element-plus/icons-vue
```

### 8.3 数据库初始化
```bash
# 启动PostgreSQL和Elasticsearch
docker-compose up -d postgres elasticsearch kibana
```

## 9. 测试策略

### 9.1 单元测试
- 后端Service层单元测试
- 前端组件单元测试

### 9.2 集成测试
- API接口集成测试
- 数据库操作测试

### 9.3 演示测试
- 端到端用户流程测试
- 性能基准测试

## 10. 交付物清单

### 10.1 代码交付
- 完整的后端源代码
- 完整的前端源代码
- Docker配置文件
- 数据库初始化脚本

### 10.2 文档交付
- API文档 (OpenAPI 3.0)
- 部署文档
- 用户操作手册
- 演示脚本

### 10.3 演示环境
- 本地Docker环境
- 预置演示数据
- 演示账号

## 11. 风险评估

### 11.1 技术风险
- Elasticsearch配置复杂度
- 实时数据同步延迟
- 权限系统设计复杂度

### 11.2 时间风险
- 功能范围蔓延
- 集成测试时间不足
- 演示环境稳定性

### 11.3 缓解措施
- 采用简化架构，避免过度设计
- 优先保证核心功能完整性
- 准备备用演示方案

## 12. 成功标准

- ✅ 能够成功注册和管理智能体
- ✅ 能够展示实时监控数据
- ✅ 能够通过调用链ID查询日志
- ✅ 能够展示基础成本分析
- ✅ 演示环境稳定运行30分钟以上

---

*本计划基于PRD V1.1版本制定，重点关注MVP核心功能的快速实现，为后续迭代开发奠定基础。*