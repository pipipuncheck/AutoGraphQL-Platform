#!/bin/bash

NAMESPACE="autographs"

echo "Запуск minikube"
minikube start --vm-driver=docker

kubectl apply -f k8s/namespace.yaml

kubectl apply -f k8s/config/common-config.yaml
kubectl apply -f k8s/config/db-secrets.yaml

kubectl apply -f k8s/infra/kafka/zookeeper-deployment.yaml
kubectl apply -f k8s/infra/kafka/zookeeper-service.yaml
kubectl apply -f k8s/infra/kafka/kafka-deployment.yaml
kubectl apply -f k8s/infra/kafka/kafka-service.yaml

kubectl apply -f k8s/infra/kafdrop/deployment.yaml
kubectl apply -f k8s/infra/kafdrop/service.yaml

kubectl apply -f k8s/infra/mongo/pvc.yaml
kubectl apply -f k8s/infra/mongo/deployment.yaml
kubectl apply -f k8s/infra/mongo/service.yaml

kubectl apply -f k8s/infra/postgres/pvc.yaml
kubectl apply -f k8s/infra/postgres/deployment.yaml
kubectl apply -f k8s/infra/postgres/service.yaml

kubectl apply -f k8s/infra/keycloak/deployment.yaml
kubectl apply -f k8s/infra/keycloak/service.yaml

kubectl apply -f k8s/platform/discover/deployment.yaml
kubectl apply -f k8s/platform/discover/service.yaml

kubectl apply -f k8s/platform/gateway/deployment.yaml
kubectl apply -f k8s/platform/gateway/service.yaml

kubectl apply -f k8s/services/auth/deployment.yaml
kubectl apply -f k8s/services/auth/service.yaml

kubectl apply -f k8s/services/logging/deployment.yaml
kubectl apply -f k8s/services/logging/service.yaml

kubectl apply -f k8s/services/metadata/deployment.yaml
kubectl apply -f k8s/services/metadata/service.yaml

kubectl apply -f k8s/services/schema/deployment.yaml
kubectl apply -f k8s/services/schema/service.yaml

echo "Ресурсы применены."
