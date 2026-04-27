# PowerShell 部署脚本

$ErrorActionPreference = "Stop"

$NAMESPACE = "ecommerce"

Write-Host "=========================================" -ForegroundColor Cyan
Write-Host "开始部署电商微服务系统到 Kubernetes" -ForegroundColor Cyan
Write-Host "=========================================" -ForegroundColor Cyan

# 检查 kubectl 是否安装
if (-not (Get-Command kubectl -ErrorAction SilentlyContinue)) {
    Write-Host "错误: kubectl 未安装，请先安装 kubectl" -ForegroundColor Red
    exit 1
}

# 检查 Kubernetes 集群是否可用
try {
    kubectl cluster-info | Out-Null
} catch {
    Write-Host "错误: 无法连接到 Kubernetes 集群" -ForegroundColor Red
    Write-Host "请确保已启动 Minikube 或 Kind" -ForegroundColor Yellow
    exit 1
}

Write-Host ""
Write-Host "步骤 1: 创建命名空间" -ForegroundColor Green
Write-Host "-----------------------------------------" -ForegroundColor Gray
kubectl apply -f deploy/00-namespace.yaml

Write-Host ""
Write-Host "步骤 2: 部署基础设施（MySQL, Redis, RabbitMQ, Nacos）" -ForegroundColor Green
Write-Host "-----------------------------------------" -ForegroundColor Gray
kubectl apply -f deploy/infrastructure/

Write-Host ""
Write-Host "等待基础设施启动..." -ForegroundColor Yellow
kubectl wait --for=condition=ready pod -l app=mysql -n $NAMESPACE --timeout=300s
kubectl wait --for=condition=ready pod -l app=redis -n $NAMESPACE --timeout=300s
kubectl wait --for=condition=ready pod -l app=rabbitmq -n $NAMESPACE --timeout=300s
kubectl wait --for=condition=ready pod -l app=nacos -n $NAMESPACE --timeout=300s

Write-Host ""
Write-Host "步骤 3: 构建 Docker 镜像" -ForegroundColor Green
Write-Host "-----------------------------------------" -ForegroundColor Gray
Write-Host "注意: 请确保已在本地构建好所有服务的 Docker 镜像" -ForegroundColor Yellow
Write-Host "或者使用 docker-compose build 构建" -ForegroundColor Yellow

Write-Host ""
Write-Host "步骤 4: 部署微服务" -ForegroundColor Green
Write-Host "-----------------------------------------" -ForegroundColor Gray
kubectl apply -f deploy/services/

Write-Host ""
Write-Host "步骤 5: 验证部署" -ForegroundColor Green
Write-Host "-----------------------------------------" -ForegroundColor Gray
Write-Host "查看所有 Pod 状态:" -ForegroundColor Cyan
kubectl get pods -n $NAMESPACE

Write-Host ""
Write-Host "查看所有 Service:" -ForegroundColor Cyan
kubectl get svc -n $NAMESPACE

Write-Host ""
Write-Host "查看 Ingress:" -ForegroundColor Cyan
kubectl get ingress -n $NAMESPACE

Write-Host ""
Write-Host "=========================================" -ForegroundColor Cyan
Write-Host "部署完成！" -ForegroundColor Green
Write-Host "=========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "访问地址：" -ForegroundColor Yellow
Write-Host "  - Nacos: http://nacos.local (需要配置 hosts)" -ForegroundColor White
Write-Host "  - API Gateway: http://api.ecommerce.local (需要配置 hosts)" -ForegroundColor White
Write-Host "  - RabbitMQ Management: 需要端口转发" -ForegroundColor White
Write-Host ""
Write-Host "常用命令：" -ForegroundColor Yellow
Write-Host "  - 查看日志: kubectl logs -f <pod-name> -n $NAMESPACE" -ForegroundColor White
Write-Host "  - 端口转发: kubectl port-forward svc/<service-name> <local-port>:<service-port> -n $NAMESPACE" -ForegroundColor White
Write-Host "  - 删除部署: kubectl delete namespace $NAMESPACE" -ForegroundColor White
Write-Host ""
