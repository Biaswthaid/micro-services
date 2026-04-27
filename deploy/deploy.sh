#!/bin/bash

# Kubernetes 部署脚本

set -e

NAMESPACE="ecommerce"

echo "========================================="
echo "开始部署电商微服务系统到 Kubernetes"
echo "========================================="

# 检查 kubectl 是否安装
if ! command -v kubectl &> /dev/null; then
    echo "错误: kubectl 未安装，请先安装 kubectl"
    exit 1
fi

# 检查 Kubernetes 集群是否可用
if ! kubectl cluster-info &> /dev/null; then
    echo "错误: 无法连接到 Kubernetes 集群"
    echo "请确保已启动 Minikube 或 Kind"
    exit 1
fi

echo ""
echo "步骤 1: 创建命名空间"
echo "-----------------------------------------"
kubectl apply -f deploy/00-namespace.yaml

echo ""
echo "步骤 2: 部署基础设施（MySQL, Redis, RabbitMQ, Nacos）"
echo "-----------------------------------------"
kubectl apply -f deploy/infrastructure/

echo ""
echo "等待基础设施启动..."
kubectl wait --for=condition=ready pod -l app=mysql -n $NAMESPACE --timeout=300s
kubectl wait --for=condition=ready pod -l app=redis -n $NAMESPACE --timeout=300s
kubectl wait --for=condition=ready pod -l app=rabbitmq -n $NAMESPACE --timeout=300s
kubectl wait --for=condition=ready pod -l app=nacos -n $NAMESPACE --timeout=300s

echo ""
echo "步骤 3: 构建 Docker 镜像"
echo "-----------------------------------------"
echo "注意: 请确保已在本地构建好所有服务的 Docker 镜像"
echo "或者使用 docker-compose build 构建"

echo ""
echo "步骤 4: 部署微服务"
echo "-----------------------------------------"
kubectl apply -f deploy/services/

echo ""
echo "步骤 5: 验证部署"
echo "-----------------------------------------"
echo "查看所有 Pod 状态:"
kubectl get pods -n $NAMESPACE

echo ""
echo "查看所有 Service:"
kubectl get svc -n $NAMESPACE

echo ""
echo "查看 Ingress:"
kubectl get ingress -n $NAMESPACE

echo ""
echo "========================================="
echo "部署完成！"
echo "========================================="
echo ""
echo "访问地址："
echo "  - Nacos: http://nacos.local (需要配置 hosts)"
echo "  - API Gateway: http://api.ecommerce.local (需要配置 hosts)"
echo "  - RabbitMQ Management: 需要端口转发"
echo ""
echo "常用命令："
echo "  - 查看日志: kubectl logs -f <pod-name> -n $NAMESPACE"
echo "  - 端口转发: kubectl port-forward svc/<service-name> <local-port>:<service-port> -n $NAMESPACE"
echo "  - 删除部署: kubectl delete namespace $NAMESPACE"
echo ""
