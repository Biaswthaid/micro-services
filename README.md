# 电商微服务系统 (E-Commerce Microservices)

## 项目简介

这是一个基于 Spring Cloud Alibaba 的完整电商微服务系统，包含用户、商品、订单、支付、库存、购物车、营销、物流、评价等核心业务模块。

## 技术栈

- **Java**: 17
- **Spring Boot**: 3.2.0
- **Spring Cloud**: 2023.0.0
- **Spring Cloud Alibaba**: 2023.0.0.0-RC1
- **MySQL**: 8.2.0
- **Redis**: 7.x
- **RabbitMQ**: 3.12.x
- **Nacos**: 2.3.x (注册中心 + 配置中心)
- **MyBatis Plus**: 3.5.5
- **Druid**: 1.2.20 (数据库连接池)
- **Sentinel**: 流量控制、熔断降级
- **SkyWalking**: 链路追踪
- **Prometheus + Grafana**: 监控
- **Loki**: 日志收集
- **Docker + Kubernetes**: 容器化部署

## 项目结构

```
ecommerce-microservices/
├── common/                         # 公共模块
│   ├── common-core/                # 核心工具类、异常处理、统一返回
│   ├── common-api/                 # Feign接口定义、DTO
│   └── common-starter/             # Redis、MyBatis、RabbitMQ自动配置
├── gateway-service/                # API网关服务
├── user-service/                   # 用户服务
├── product-service/                # 商品服务
├── inventory-service/              # 库存服务
├── cart-service/                   # 购物车服务
├── order-service/                  # 订单服务
├── payment-service/                # 支付服务
├── promotion-service/              # 营销服务
├── logistics-service/              # 物流服务
├── review-service/                 # 评价服务
├── deploy/                         # K8s部署文件
├── docker-compose.yml              # 本地开发docker-compose
├── pom.xml                         # Maven父POM
├── architecture.md                 # 架构设计文档
├── tasks.md                        # 任务清单
└── README.md                       # 项目说明
```

## 服务端口规划

| 服务名称                | 端口    | 说明           |
|---------------------|-------|--------------|
| gateway-service     | 8080  | API网关        |
| user-service        | 8081  | 用户服务         |
| product-service     | 8082  | 商品服务         |
| inventory-service   | 8083  | 库存服务         |
| cart-service        | 8084  | 购物车服务        |
| order-service       | 8085  | 订单服务         |
| payment-service     | 8086  | 支付服务         |
| promotion-service   | 8087  | 营销服务         |
| logistics-service   | 8088  | 物流服务         |
| review-service      | 8089  | 评价服务         |
| nacos               | 8848  | 注册中心/配置中心    |
| rabbitmq-management | 15672 | RabbitMQ管理界面 |
| redis               | 6379  | Redis缓存      |
| mysql               | 3306  | MySQL数据库     |

## 快速开始

### 前置要求

- JDK 17+
- Maven 3.8+
- Docker & Docker Compose
- Kubernetes (可选，用于生产部署)

### 本地开发环境启动

#### 1. 启动基础设施（MySQL、Redis、RabbitMQ、Nacos）

```bash
docker-compose up -d
```

#### 2. 编译项目

```bash
mvn clean install -DskipTests
```

#### 3. 启动各个服务

按以下顺序启动服务：

1. 启动 gateway-service
2. 启动 user-service
3. 启动 product-service
4. 启动其他业务服务

每个服务的启动命令：

```bash
cd <service-name>
mvn spring-boot:run
```

或者直接运行主类。

### Docker 部署

```bash
# 构建所有服务的Docker镜像
docker-compose build

# 启动所有服务
docker-compose up -d
```

### Kubernetes 部署

```bash
# 部署基础设施
kubectl apply -f deploy/nacos/
kubectl apply -f deploy/mysql/
kubectl apply -f deploy/redis/
kubectl apply -f deploy/rabbitmq/

# 部署微服务
kubectl apply -f deploy/gateway/
kubectl apply -f deploy/services/
```

## 核心功能

### 用户服务
- 用户注册、登录（JWT认证）
- 用户信息管理
- 收货地址管理

### 商品服务
- 商品分类管理
- 商品SPU/SKU管理
- 商品搜索与筛选

### 库存服务
- 库存查询
- 库存扣减（防超卖）
- 库存回滚

### 购物车服务
- 添加/删除购物车商品
- 修改商品数量
- 购物车合并

### 订单服务
- 创建订单
- 订单查询
- 订单取消
- 订单状态流转

### 支付服务
- 对接支付宝/微信支付
- 支付回调处理
- 退款处理

### 营销服务
- 优惠券管理
- 秒杀活动
- 满减促销

### 物流服务
- 运单管理
- 物流轨迹查询
- 发货处理

### 评价服务
- 商品评价发布
- 评价查询
- 评价统计

## 关键技术实现

### 分布式事务
采用 Saga 模式 + RabbitMQ 实现最终一致性

### 防超卖
- Redis Lua 脚本原子扣减
- 数据库乐观锁
- 分布式锁（Redisson）

### 幂等性
- 唯一业务键
- Redis 去重
- 数据库唯一索引

### 限流熔断
使用 Sentinel 实现：
- 网关层全局限流
- 服务层细粒度限流
- 热点参数限流

## 开发计划

详见 [tasks.md](tasks.md)

## 架构设计

详见 [architecture.md](architecture.md)

## 贡献指南

欢迎提交 Issue 和 Pull Request！

## 许可证

MIT License
