# Kubernetes 部署指南

## 前置条件

在部署到 Kubernetes 之前，请确保：

1. **已安装以下工具**：
   - Docker
   - kubectl (Kubernetes 命令行工具)
   - Minikube 或 Kind (本地 K8s 集群)

2. **已完成以下工作**：
   - 所有服务的代码开发完成
   - 所有服务的 Docker 镜像已构建
   - MySQL 初始化脚本已准备就绪

---

## 第一步：安装 Kubernetes 环境

### 选项 1：使用 Minikube（推荐）

#### Windows 安装

```powershell
# 使用 Chocolatey 安装
choco install minikube

# 或使用 winget
winget install minikube
```

#### 启动 Minikube

```powershell
# 启动 Minikube（建议分配至少 4GB 内存和 2 个 CPU）
minikube start --memory=4096 --cpus=2 --driver=docker

# 验证安装
minikube status
kubectl cluster-info
```

### 选项 2：使用 Kind

```powershell
# 安装 Kind
choco install kind

# 创建集群
kind create cluster --name ecommerce

# 验证
kubectl cluster-info
```

---

## 第二步：构建 Docker 镜像

### 方式 1：使用 Maven 构建

```powershell
# 在项目根目录执行
mvn clean package -DskipTests

# 为每个服务构建 Docker 镜像
docker build -t ecommerce/gateway-service:latest ./gateway-service
docker build -t ecommerce/user-service:latest ./user-service
docker build -t ecommerce/product-service:latest ./product-service
# ... 其他服务
```

### 方式 2：使用 docker-compose 构建

```powershell
# 如果使用 docker-compose.yml 配置了所有服务
docker-compose build
```

### 加载镜像到 Minikube

```powershell
# Minikube 需要使用自己的 Docker daemon
eval $(minikube docker-env)

# 重新构建镜像（在 Minikube 环境中）
docker build -t ecommerce/gateway-service:latest ./gateway-service
# ... 其他服务
```

---

## 第三步：部署到 Kubernetes

### 方式 1：使用部署脚本（推荐）

#### Windows PowerShell

```powershell
.\deploy\deploy.ps1
```

#### Linux/Mac

```bash
chmod +x deploy/deploy.sh
./deploy/deploy.sh
```

### 方式 2：手动部署

```powershell
# 1. 创建命名空间
kubectl apply -f deploy/00-namespace.yaml

# 2. 部署基础设施
kubectl apply -f deploy/infrastructure/

# 3. 等待基础设施就绪
kubectl wait --for=condition=ready pod -l app=mysql -n ecommerce --timeout=300s
kubectl wait --for=condition=ready pod -l app=redis -n ecommerce --timeout=300s
kubectl wait --for=condition=ready pod -l app=rabbitmq -n ecommerce --timeout=300s
kubectl wait --for=condition=ready pod -l app=nacos -n ecommerce --timeout=300s

# 4. 部署微服务
kubectl apply -f deploy/services/
```

---

## 第四步：验证部署

### 1. 查看所有 Pod 状态

```powershell
kubectl get pods -n ecommerce
```

预期输出：
```
NAME                                READY   STATUS    RESTARTS   AGE
mysql-xxxxx                         1/1     Running   0          5m
redis-xxxxx                         1/1     Running   0          5m
rabbitmq-xxxxx                      1/1     Running   0          5m
nacos-xxxxx                         1/1     Running   0          5m
gateway-service-xxxxx               1/1     Running   0          2m
user-service-xxxxx                  1/1     Running   0          2m
...
```

### 2. 查看所有 Service

```powershell
kubectl get svc -n ecommerce
```

### 3. 查看 Ingress

```powershell
kubectl get ingress -n ecommerce
```

### 4. 检查特定服务的日志

```powershell
# 查看网关服务日志
kubectl logs -f deployment/gateway-service -n ecommerce

# 查看用户服务日志
kubectl logs -f deployment/user-service -n ecommerce
```

---

## 第五步：访问服务

### 配置本地 Hosts 文件

编辑 `C:\Windows\System32\drivers\etc\hosts` (Windows) 或 `/etc/hosts` (Linux/Mac)，添加：

```
127.0.0.1 nacos.local
127.0.0.1 api.ecommerce.local
```

### 端口转发（用于本地测试）

```powershell
# 转发 Nacos
kubectl port-forward svc/nacos 8848:8848 -n ecommerce

# 转发 Gateway
kubectl port-forward svc/gateway-service 8080:8080 -n ecommerce

# 转发 RabbitMQ Management
kubectl port-forward svc/rabbitmq 15672:15672 -n ecommerce

# 转发 MySQL（调试用）
kubectl port-forward svc/mysql 3306:3306 -n ecommerce
```

### 访问地址

- **Nacos 控制台**: http://nacos.local:8848/nacos (用户名/密码: nacos/nacos)
- **API 网关**: http://api.ecommerce.local:8080
- **RabbitMQ 管理**: http://localhost:15672 (用户名/密码: admin/admin123456)

---

## 常用运维命令

### 查看资源使用情况

```powershell
# 查看 Pod 资源使用
kubectl top pods -n ecommerce

# 查看节点资源使用
kubectl top nodes
```

### 扩缩容服务

```powershell
# 手动扩缩容
kubectl scale deployment user-service --replicas=3 -n ecommerce

# 查看 HPA 状态
kubectl get hpa -n ecommerce
```

### 滚动更新

```powershell
# 更新镜像版本
kubectl set image deployment/user-service user-service=ecommerce/user-service:v1.1.0 -n ecommerce

# 查看更新状态
kubectl rollout status deployment/user-service -n ecommerce

# 回滚
kubectl rollout undo deployment/user-service -n ecommerce
```

### 进入容器调试

```powershell
# 进入 Pod
kubectl exec -it <pod-name> -n ecommerce -- /bin/sh

# 例如进入 MySQL
kubectl exec -it deployment/mysql -n ecommerce -- mysql -uroot -proot123456
```

### 查看事件

```powershell
# 查看命名空间中的事件
kubectl get events -n ecommerce --sort-by='.lastTimestamp'
```

---

## 故障排查

### 1. Pod 无法启动

```powershell
# 查看 Pod 详情
kubectl describe pod <pod-name> -n ecommerce

# 查看日志
kubectl logs <pod-name> -n ecommerce
```

常见原因：
- 镜像拉取失败：检查镜像名称和 tag
- 资源不足：调整 requests/limits
- 健康检查失败：检查探针配置

### 2. 服务间通信失败

```powershell
# 检查 Service
kubectl get svc -n ecommerce

# 测试 DNS 解析
kubectl run test --rm -it --image=busybox -n ecommerce -- nslookup mysql
```

### 3. 数据库连接失败

```powershell
# 检查 MySQL 是否运行
kubectl get pods -l app=mysql -n ecommerce

# 查看 MySQL 日志
kubectl logs -l app=mysql -n ecommerce

# 测试连接
kubectl run test-mysql --rm -it --image=mysql:8.2.0 -n ecommerce -- mysql -hmysql -uroot -proot123456
```

### 4. Nacos 注册失败

```powershell
# 检查 Nacos 状态
kubectl get pods -l app=nacos -n ecommerce

# 查看 Nacos 日志
kubectl logs -l app=nacos -n ecommerce

# 访问 Nacos 控制台
kubectl port-forward svc/nacos 8848:8848 -n ecommerce
```

---

## 清理资源

### 删除整个命名空间

```powershell
kubectl delete namespace ecommerce
```

### 删除 Minikube 集群

```powershell
minikube delete
```

### 删除 Kind 集群

```powershell
kind delete cluster --name ecommerce
```

---

## 生产环境建议

### 1. 使用 Secret 管理敏感信息

```yaml
apiVersion: v1
kind: Secret
metadata:
  name: db-credentials
  namespace: ecommerce
type: Opaque
data:
  username: cm9vdA==  # base64 encoded "root"
  password: cm9vdDEyMzQ1Ng==  # base64 encoded "root123456"
```

### 2. 配置持久化存储

使用 StorageClass 和 PersistentVolume：

```yaml
apiVersion: v1
kind: PersistentVolumeClaim
metadata:
  name: mysql-pvc
  namespace: ecommerce
spec:
  storageClassName: standard
  accessModes:
    - ReadWriteOnce
  resources:
    requests:
      storage: 50Gi
```

### 3. 配置网络策略

```yaml
apiVersion: networking.k8s.io/v1
kind: NetworkPolicy
metadata:
  name: default-deny
  namespace: ecommerce
spec:
  podSelector: {}
  policyTypes:
    - Ingress
    - Egress
```

### 4. 配置资源配额

```yaml
apiVersion: v1
kind: ResourceQuota
metadata:
  name: ecommerce-quota
  namespace: ecommerce
spec:
  hard:
    requests.cpu: "8"
    requests.memory: 16Gi
    limits.cpu: "16"
    limits.memory: 32Gi
    pods: "50"
```

### 5. 使用 Helm 管理部署

创建 Helm Chart 来简化部署流程：

```bash
helm create ecommerce-chart
helm install ecommerce ./ecommerce-chart
```

---

## 监控与日志

### Prometheus + Grafana

已在基础设施中部署，访问地址：
- Prometheus: http://localhost:9090 (需要端口转发)
- Grafana: http://localhost:3000 (用户名/密码: admin/admin123456)

### SkyWalking 链路追踪

- SkyWalking UI: http://localhost:8080 (需要端口转发)

### 查看日志

```powershell
# 使用 kubectl
kubectl logs -f deployment/user-service -n ecommerce

# 使用 Loki（如果已部署）
# 通过 Grafana 查看
```

---

## 下一步

Kubernetes 环境配置完成后，您可以：

1. 开始开发各个业务服务的核心功能
2. 配置 CI/CD 流水线实现自动化部署
3. 集成监控系统完善可观测性
4. 进行压力测试和性能优化

详见 [tasks.md](../tasks.md) 中的后续任务。

---

**祝您部署顺利！** 🚀
