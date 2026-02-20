# 配置文件集中管理指南

## 概述

本项目已实现配置文件的集中管理，通过共享配置文件减少重复配置，提高维护效率。所有微服务现在都使用统一的配置管理机制。

## 配置架构

### 共享配置文件

#### `common/src/main/resources/application-common.yml`
包含所有服务共享的基础配置：
- Redis连接配置
- 基础日志级别
- Actuator管理端点配置

#### `common/src/main/resources/application-datasource.yml`
包含使用PostgreSQL服务的通用数据源配置：
- PostgreSQL连接信息
- JPA/Hibernate配置

### 服务特定配置

各服务保留自己的`application.yml`文件，仅包含：
- 服务端口
- 应用名称
- 特有配置（如JWT、Elasticsearch等）
- 共享配置引入声明

## 配置引入机制

所有服务通过以下方式引入共享配置：

```yaml
spring:
  config:
    import:
      - classpath:application-common.yml      # 通用配置
      - classpath:application-datasource.yml  # 数据源配置（如需要）
```

## 各服务配置说明

### auth-service (8081)
**共享配置**: common + datasource
**特有配置**:
- JWT认证配置
- Spring Security调试日志

### agent-service (8082)
**共享配置**: common + datasource
**特有配置**:
- Hibernate JSON类型支持

### logging-service (8083)
**共享配置**: common (不包含datasource)
**特有配置**:
- Elasticsearch连接配置
- Elasticsearch调试日志

### monitor-service (8084)
**共享配置**: common + datasource
**特有配置**:
- Prometheus监控配置
- 指标导出配置

### cost-service (8085)
**共享配置**: common + datasource
**特有配置**: 无（基础配置已满足需求）

## 配置优先级

Spring Boot配置加载顺序（从高到低）：
1. 服务特定的`application.yml`
2. `application-datasource.yml`（如引入）
3. `application-common.yml`

**注意**: 后面的配置会覆盖前面的同名配置项。

## 开发指南

### 添加新的共享配置

1. 确定配置项是否被多个服务使用
2. 如果是，添加到相应的共享配置文件：
   - 基础配置 → `application-common.yml`
   - 数据源相关 → `application-datasource.yml`
3. 在各服务中移除重复配置

### 添加服务特有配置

直接在对应服务的`application.yml`中添加，无需修改共享配置。

### 环境特定配置

创建环境特定的配置文件：
- `application-dev.yml` - 开发环境
- `application-test.yml` - 测试环境
- `application-prod.yml` - 生产环境

使用方式：
```yaml
spring:
  config:
    import:
      - classpath:application-common.yml
      - classpath:application-datasource.yml
      - classpath:application-${spring.profiles.active}.yml
```

## 配置验证

运行验证脚本检查配置正确性：

```bash
bash verify-configs.sh
```

## 常见问题

### Q: 如何为新的微服务添加配置？
A: 参考现有服务，创建`application.yml`并引入相应的共享配置。

### Q: 如何覆盖共享配置中的某个配置项？
A: 在服务的`application.yml`中重新定义该配置项即可覆盖。

### Q: 配置修改后需要重新构建吗？
A: 是的，需要重新构建common模块：`cd common && mvn install`

### Q: 如何调试配置加载问题？
A: 启用Spring Boot的调试模式：`--debug` 或设置 `logging.level.org.springframework.boot=DEBUG`

## 最佳实践

1. **保持共享配置通用性**：只在多个服务都需要的配置才放入共享文件
2. **避免敏感信息硬编码**：考虑使用环境变量或配置中心管理敏感数据
3. **定期审查配置**：检查是否有新的重复配置可以提取
4. **文档化配置变更**：修改共享配置时更新相关文档

## 后续优化方向

1. **环境变量管理**：将数据库密码、密钥等敏感信息移入环境变量
2. **配置中心集成**：考虑引入Spring Cloud Config实现更高级的配置管理
3. **配置验证**：添加自动化配置验证和测试
4. **配置热更新**：实现配置动态更新能力