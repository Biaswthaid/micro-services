# 快速启动指南

## 前置条件

在开始之前，请确保您的系统已安装以下软件：

- **JDK 17** 或更高版本
- **Maven 3.8+**
- **Docker** 和 **Docker Compose**
- **Git**（可选，用于版本控制）

## 第一步：启动基础设施

### 1. 创建必要的目录

在项目根目录下执行以下命令：

**Windows PowerShell:**
```powershell
New-Item -ItemType Directory -Force -Path docker/mysql/data
New-Item -ItemType Directory -Force -Path docker/redis/data
New-Item -ItemType Directory -Force -Path docker/rabbitmq/data
New-Item -ItemType Directory -Force -Path docker/nacos/logs
New-Item -ItemType Directory -Force -Path docker/prometheus/data
New-Item -ItemType Directory -Force -Path docker/grafana/data
```

**Linux/Mac:**
```bash
mkdir -p docker/{mysql/data,redis/data,rabbitmq/data,nacos/logs,prometheus/data,grafana/data}
```

### 2. 启动 Docker 容器

```bash
docker-compose up -d
```

这将启动以下服务：
- **MySQL** (端口: 3306) - 用户名: root, 密码: root123456
- **Redis** (端口: 6379) - 密码: redis123456
- **RabbitMQ** (端口: 5672, 管理界面: 15672) - 用户名: admin, 密码: admin123456
- **Nacos** (端口: 8848) - 访问 http://localhost:8848/nacos (默认用户名/密码: nacos/nacos)
- **SkyWalking OAP** (端口: 11800, 12800)
- **SkyWalking UI** (端口: 8080) - 注意：与网关端口冲突，需要修改
- **Prometheus** (端口: 9090)
- **Grafana** (端口: 3000) - 用户名: admin, 密码: admin123456

### 3. 验证基础设施

```bash
# 查看所有容器状态
docker-compose ps

# 查看日志
docker-compose logs -f
```

## 第二步：编译项目

```bash
# 在项目根目录执行
mvn clean install -DskipTests
```

这将编译所有模块并安装到本地 Maven 仓库。

## 第三步：配置各个服务

### 1. 创建配置文件

为每个服务创建 `src/main/resources/application.yml` 文件。

**示例 - user-service/application.yml:**

```yaml
server:
  port: 8081

spring:
  application:
    name: user-service
  datasource:
    type: com.alibaba.druid.pool.DruidDataSource
    driver-class-name: com.mysql.cj.jdbc.Driver
    url: jdbc:mysql://localhost:3306/db_user?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai
    username: root
    password: root123456
  data:
    redis:
      host: localhost
      port: 6379
      password: redis123456
      database: 0
  rabbitmq:
    host: localhost
    port: 5672
    username: admin
    password: admin123456

cloud:
  nacos:
    discovery:
      server-addr: localhost:8848
    config:
      server-addr: localhost:8848
      file-extension: yaml

mybatis-plus:
  configuration:
    map-underscore-to-camel-case: true
    log-impl: org.apache.ibatis.logging.stdout.StdOutImpl
  global-config:
    db-config:
      id-type: auto

logging:
  level:
    com.ecommerce: debug
```

### 2. 创建主启动类

为每个服务创建主启动类。

**示例 - user-service/src/main/java/com/ecommerce/user/UserServiceApplication.java:**

```java
package com.ecommerce.user;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
public class UserServiceApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(UserServiceApplication.class, args);
    }
}
```

## 第四步：启动服务

### 方式一：使用 Maven 启动（开发环境推荐）

```bash
# 进入服务目录
cd user-service

# 启动服务
mvn spring-boot:run
```

### 方式二：使用 IDE 启动

在 IDE 中运行各个服务的主启动类。

### 启动顺序建议

1. gateway-service (8080)
2. user-service (8081)
3. product-service (8082)
4. inventory-service (8083)
5. cart-service (8084)
6. order-service (8085)
7. payment-service (8086)
8. promotion-service (8087)
9. logistics-service (8088)
10. review-service (8089)

## 第五步：验证服务

### 1. 检查 Nacos 注册中心

访问 http://localhost:8848/nacos，登录后查看服务列表，确认所有服务已成功注册。

### 2. 测试 API

```bash
# 测试用户服务健康检查
curl http://localhost:8081/actuator/health

# 通过网关访问
curl http://localhost:8080/user-service/actuator/health
```

## 常见问题

### 1. 端口冲突

SkyWalking UI 默认使用 8080 端口，与网关冲突。可以修改 docker-compose.yml 中的 SkyWalking UI 端口：

```yaml
skywalking-ui:
  ports:
    - "8081:8080"  # 改为其他端口
```

### 2. MySQL 连接失败

确保 MySQL 容器已完全启动：

```bash
docker-compose logs mysql
```

### 3. Nacos 连接失败

检查 Nacos 是否正常运行：

```bash
curl http://localhost:8848/nacos/
```

### 4. Maven 编译失败

清理并重新编译：

```bash
mvn clean
mvn install -DskipTests
```

## 下一步

基础设施和基础框架已经搭建完成，接下来可以开始开发各个业务服务的核心功能：

1. **用户服务** - 实现注册、登录、JWT认证
2. **商品服务** - 实现商品CRUD、分类管理
3. **库存服务** - 实现库存扣减、防超卖
4. **购物车服务** - 实现Redis存储
5. **订单服务** - 实现下单、状态流转

详见 [tasks.md](tasks.md) 中的详细任务清单。

## 参考资源

- [Spring Cloud Alibaba 官方文档](https://spring-cloud-alibaba-group.github.io/github-pages/hoxton/en-us/index.html)
- [Nacos 官方文档](https://nacos.io/zh-cn/docs/what-is-nacos.html)
- [MyBatis Plus 官方文档](https://baomidou.com/)
- [Docker 官方文档](https://docs.docker.com/)

---

**祝您开发顺利！** 🚀
