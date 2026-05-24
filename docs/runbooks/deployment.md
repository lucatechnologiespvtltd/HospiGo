# Deployment Runbook

## Local

1. Start dependencies:

```powershell
docker compose -f infra/docker/docker-compose.yml up -d postgres redis kafka zipkin prometheus grafana
```

2. Run migrations and tests:

```powershell
cd backend
mvn clean verify
```

3. Start platform services:

```powershell
mvn -pl platform/discovery-server spring-boot:run
mvn -pl platform/config-server spring-boot:run
mvn -pl platform/api-gateway spring-boot:run
```

4. Start domain services as needed:

```powershell
mvn -pl services/appointment-service spring-boot:run
```

## Kubernetes

```powershell
kubectl create namespace hospigo
kubectl apply -n hospigo -f infra/kubernetes/base/
kubectl apply -n hospigo -f infra/kubernetes/observability/
kubectl apply -n hospigo -f infra/kubernetes/services/
```

## Production Checklist

- Managed PostgreSQL with PITR backups enabled.
- Redis cluster with persistence and eviction policy.
- Kafka with replication, retention, retry topics, and DLQs.
- External secrets configured.
- TLS certificate and ingress configured.
- Container image scanning enabled.
- Database migrations executed as release jobs.
- Prometheus alerts for p95 latency, error rate, Kafka lag, Redis lock failures, payment webhook failures, and booking conflicts.
