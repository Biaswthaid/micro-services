# 电商微服务系统架构设计

## 一、系统架构图

```mermaid
graph TB
    subgraph "客户端层"
        Web[Web前端]
        App[移动App]
        MiniProgram[小程序]
    end

    subgraph "API网关层"
        Gateway[Spring Cloud Gateway]
    end

    subgraph "核心业务服务层"
        UserSvc[用户服务]
        ProductSvc[商品服务]
        OrderSvc[订单服务]
        PaymentSvc[支付服务]
        InventorySvc[库存服务]
        CartSvc[购物车服务]
        PromotionSvc[营销服务]
        LogisticsSvc[物流服务]
        ReviewSvc[评价服务]
    end

    subgraph "基础设施层"
        Nacos[Nacos注册/配置中心]
        RabbitMQ[RabbitMQ消息队列]
        Redis[Redis缓存]
        MySQL[(MySQL数据库)]
    end

    subgraph "可观测性层"
        SkyWalking[SkyWalking链路追踪]
        Prometheus[Prometheus监控]
        Grafana[Grafana可视化]
        Loki[Loki日志收集]
    end

    Web --> Gateway
    App --> Gateway
    MiniProgram --> Gateway
    
    Gateway --> UserSvc
    Gateway --> ProductSvc
    Gateway --> OrderSvc
    Gateway --> PaymentSvc
    Gateway --> CartSvc
    Gateway --> PromotionSvc
    Gateway --> LogisticsSvc
    Gateway --> ReviewSvc
    
    OrderSvc --> InventorySvc
    OrderSvc --> PaymentSvc
    OrderSvc --> LogisticsSvc
    
    UserSvc --- Nacos
    ProductSvc --- Nacos
    OrderSvc --- Nacos
    PaymentSvc --- Nacos
    InventorySvc --- Nacos
    CartSvc --- Nacos
    PromotionSvc --- Nacos
    LogisticsSvc --- Nacos
    ReviewSvc --- Nacos
    Gateway --- Nacos
    
    OrderSvc --- RabbitMQ
    PaymentSvc --- RabbitMQ
    InventorySvc --- RabbitMQ
    LogisticsSvc --- RabbitMQ
    
    ProductSvc --- Redis
    CartSvc --- Redis
    UserSvc --- Redis
    
    UserSvc --- MySQL
    ProductSvc --- MySQL
    OrderSvc --- MySQL
    PaymentSvc --- MySQL
    InventorySvc --- MySQL
    CartSvc --- MySQL
    PromotionSvc --- MySQL
    LogisticsSvc --- MySQL
    ReviewSvc --- MySQL
    
    UserSvc --- SkyWalking
    ProductSvc --- SkyWalking
    OrderSvc --- SkyWalking
    PaymentSvc --- SkyWalking
    InventorySvc --- SkyWalking
    CartSvc --- SkyWalking
    PromotionSvc --- SkyWalking
    LogisticsSvc --- SkyWalking
    ReviewSvc --- SkyWalking
    Gateway --- SkyWalking
```

## 二、服务详细说明

### 1. API网关服务 (gateway-service)
**职责**：
- 统一入口，路由转发
- 身份认证与鉴权（JWT）
- 限流熔断（Sentinel）
- 请求日志记录
- 跨域处理

**技术栈**：Spring Cloud Gateway + Spring Security + Sentinel

---

### 2. 用户服务 (user-service)
**职责**：
- 用户注册、登录、登出
- 用户信息管理（昵称、头像、手机号等）
- 收货地址管理
- 用户权限管理
- JWT Token 生成与验证

**数据库表**：
- `users` - 用户基本信息
- `user_addresses` - 收货地址
- `user_roles` - 用户角色

**缓存策略**：
- 用户信息缓存（TTL: 30分钟）
- Token 黑名单缓存（TTL: 根据Token过期时间）

---

### 3. 商品服务 (product-service)
**职责**：
- 商品分类管理
- 商品SPU/SKU管理
- 商品详情查询
- 商品搜索（可集成 Elasticsearch）
- 商品上下架

**数据库表**：
- `categories` - 商品分类
- `products` - 商品SPU
- `product_skus` - 商品SKU
- `product_images` - 商品图片
- `product_specs` - 商品规格参数

**缓存策略**：
- 热门商品缓存（TTL: 1小时）
- 商品分类缓存（TTL: 24小时）
- 商品详情缓存（TTL: 30分钟）

---

### 4. 库存服务 (inventory-service)
**职责**：
- 库存查询
- 库存扣减（下单时）
- 库存回滚（取消订单时）
- 库存预警
- 库存流水记录

**数据库表**：
- `inventory` - 库存信息
- `inventory_logs` - 库存变动流水

**关键技术点**：
- 使用 Redis Lua 脚本实现原子性库存扣减
- 通过 RabbitMQ 异步同步到 MySQL
- 防止超卖：分布式锁 + 乐观锁

---

### 5. 购物车服务 (cart-service)
**职责**：
- 添加商品到购物车
- 修改购物车商品数量
- 删除购物车商品
- 查询购物车列表
- 合并游客购物车和用户购物车

**数据库表**：
- `cart_items` - 购物车项

**缓存策略**：
- 购物车数据主要存储在 Redis（Hash结构）
- 定期异步持久化到 MySQL

---

### 6. 订单服务 (order-service)
**职责**：
- 创建订单
- 订单查询（按状态、时间等）
- 订单取消
- 订单确认收货
- 订单状态流转

**数据库表**：
- `orders` - 订单主表
- `order_items` - 订单明细
- `order_status_logs` - 订单状态流水

**分布式事务**：
- 采用 Saga 模式或基于 RabbitMQ 的最终一致性
- 订单创建流程：
  1. 创建订单（状态：待支付）
  2. 调用库存服务扣减库存
  3. 发送延迟消息到 RabbitMQ（30分钟后检查支付状态）
  4. 如果未支付，自动取消订单并回滚库存

---

### 7. 支付服务 (payment-service)
**职责**：
- 对接支付渠道（支付宝、微信支付）
- 支付回调处理
- 支付状态查询
- 退款处理
- 支付流水记录

**数据库表**：
- `payments` - 支付记录
- `payment_channels` - 支付渠道配置
- `refunds` - 退款记录

**消息队列**：
- 支付成功后发送消息到 RabbitMQ
- 订单服务消费消息，更新订单状态为"已支付"
- 物流服务消费消息，准备发货

---

### 8. 营销服务 (promotion-service)
**职责**：
- 优惠券管理（发放、领取、使用）
- 秒杀活动管理
- 满减活动
- 积分管理
- 促销活动

**数据库表**：
- `coupons` - 优惠券模板
- `user_coupons` - 用户优惠券
- `seckill_activities` - 秒杀活动
- `seckill_products` - 秒杀商品
- `promotions` - 促销活动

**缓存策略**：
- 秒杀商品库存缓存到 Redis
- 使用 Redis Lua 脚本实现原子性扣减
- 优惠券信息缓存

---

### 9. 物流服务 (logistics-service)
**职责**：
- 物流公司管理
- 运单管理
- 物流轨迹查询（对接第三方物流API）
- 发货处理
- 签收确认

**数据库表**：
- `logistics_companies` - 物流公司
- `shipments` - 运单
- `logistics_tracks` - 物流轨迹

**消息队列**：
- 消费支付成功消息，自动生成运单
- 更新物流状态后发送消息通知订单服务

---

### 10. 评价服务 (review-service)
**职责**：
- 商品评价发布
- 评价查询（按商品、按用户）
- 评价回复
- 评价点赞
- 评价统计（平均分、好评率）

**数据库表**：
- `reviews` - 评价
- `review_images` - 评价图片
- `review_likes` - 评价点赞

**缓存策略**：
- 商品评价统计缓存（TTL: 1小时）

---

## 三、服务间通信方式

### 同步通信（REST/gRPC）
- 网关 → 各业务服务
- 订单服务 → 库存服务（查询库存）
- 订单服务 → 用户服务（验证用户）

### 异步通信（RabbitMQ）
- 订单服务 → 支付服务（创建支付单）
- 支付服务 → 订单服务（支付成功回调）
- 支付服务 → 物流服务（触发发货）
- 库存服务 → 订单服务（库存扣减结果）
- 物流服务 → 订单服务（物流状态更新）

---

## 四、数据库设计原则

### Database per Service
每个服务拥有独立的数据库，实现物理隔离：
- `db_user` - 用户服务数据库
- `db_product` - 商品服务数据库
- `db_order` - 订单服务数据库
- `db_payment` - 支付服务数据库
- `db_inventory` - 库存服务数据库
- `db_cart` - 购物车服务数据库
- `db_promotion` - 营销服务数据库
- `db_logistics` - 物流服务数据库
- `db_review` - 评价服务数据库

---

## 五、关键技术实现

### 1. 分布式事务
**场景**：下单扣库存
**方案**：Saga 模式 + RabbitMQ 最终一致性
- 订单服务创建订单
- 调用库存服务扣减库存
- 如果失败，发送补偿消息回滚订单

### 2. 防超卖
**方案**：
- Redis Lua 脚本原子扣减库存
- 数据库乐观锁（version字段）
- 分布式锁（Redisson）

### 3. 幂等性
**场景**：支付回调、消息重复消费
**方案**：
- 唯一业务键（如订单号、支付流水号）
- Redis 记录已处理的请求
- 数据库唯一索引

### 4. 接口限流
**方案**：Sentinel
- 网关层全局限流
- 服务层细粒度限流
- 热点参数限流（如秒杀接口）

### 5. 缓存一致性
**方案**：
- Cache Aside Pattern（旁路缓存）
- 先更新数据库，再删除缓存
- 监听 Binlog 异步删除缓存（Canal）

---

## 六、部署架构

```
┌─────────────────────────────────────────┐
│          Kubernetes Cluster              │
│                                         │
│  ┌──────────┐  ┌──────────┐            │
│  │  Nacos   │  │ RabbitMQ │            │
│  │ Cluster  │  │ Cluster  │            │
│  └──────────┘  └──────────┘            │
│                                         │
│  ┌──────────┐  ┌──────────┐            │
│  │  Redis   │  │  MySQL   │            │
│  │ Cluster  │  │ Cluster  │            │
│  └──────────┘  └──────────┘            │
│                                         │
│  ┌──────────────────────────┐          │
│  │   Gateway (2 replicas)   │          │
│  └──────────────────────────┘          │
│                                         │
│  ┌──────┐ ┌──────┐ ┌──────┐           │
│  │User  │ │Product│ │Order │ ...       │
│  │(3rep)│ │(3rep) │ │(3rep) │           │
│  └──────┘ └──────┘ └──────┘           │
│                                         │
│  ┌──────────────────────────┐          │
│  │  SkyWalking OAP Server   │          │
│  └──────────────────────────┘          │
│                                         │
│  ┌──────────┐  ┌──────────┐            │
│  │Prometheus│  │  Grafana │            │
│  └──────────┘  └──────────┘            │
└─────────────────────────────────────────┘
```

---

## 七、项目目录结构

```
ecommerce-microservices/
├── gateway-service/              # API网关服务
├── user-service/                 # 用户服务
├── product-service/              # 商品服务
├── inventory-service/            # 库存服务
├── cart-service/                 # 购物车服务
├── order-service/                # 订单服务
├── payment-service/              # 支付服务
├── promotion-service/            # 营销服务
├── logistics-service/            # 物流服务
├── review-service/               # 评价服务
├── common/                       # 公共模块
│   ├── common-core/              # 核心工具类
│   ├── common-api/               # Feign API定义
│   └── common-starter/           # 通用Starter
├── deploy/                       # K8s部署文件
│   ├── nacos/
│   ├── rabbitmq/
│   ├── redis/
│   ├── mysql/
│   ├── gateway/
│   └── services/
├── docker-compose.yml            # 本地开发docker-compose
└── README.md
```

---

## 八、开发阶段规划

### Phase 1: 基础设施搭建（1周）
- Nacos 注册中心与配置中心
- MySQL 数据库集群
- Redis 缓存集群
- RabbitMQ 消息队列
- Gateway 网关基础框架

### Phase 2: 核心服务开发（3周）
- 用户服务（登录、注册、JWT）
- 商品服务（CRUD、分类、搜索）
- 库存服务（库存扣减、防超卖）
- 购物车服务（Redis存储）
- 订单服务（下单、状态流转）

### Phase 3: 支付与营销（2周）
- 支付服务（对接支付宝/微信沙箱）
- 营销服务（优惠券、秒杀）
- 分布式事务实现

### Phase 4: 物流与评价（1周）
- 物流服务（运单、轨迹）
- 评价服务（发布、查询）

### Phase 5: 可观测性与优化（1周）
- SkyWalking 链路追踪
- Prometheus + Grafana 监控
- Loki 日志收集
- 性能优化与压力测试

### Phase 6: K8s部署与CI/CD（1周）
- Docker 镜像构建
- K8s 部署配置文件
- CI/CD 流水线
- 自动化测试

**总计：约9-10周**
