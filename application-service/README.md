# ProfileLab Application Service on AWS

## Project Summary
ProfileLab is a Spring Boot application that powers profile/resume data for MSIT-3470. The frontend is served from Netlify and proxies traffic to an AWS Application Load Balancer, which forwards to an ECS Fargate service running the application container. Stateful data is persisted in a private RDS PostgreSQL instance; logs stream to CloudWatch.

## User Flow (Write + Read)
- Write: User submits profile/resume data from localhost → gatewat → ALB → ECS task (`application-service` on port 8081) which validates and writes to RDS (`profilelab` DB) via JPA repositories. Typical create/update endpoint persists the profile rows and related embeddables.
- Read: User (or internal admin) requests profile data → ALB → ECS → service reads from RDS and returns a structured profile or list view. Public read endpoints are cached at the application layer and respect access control; data remains consistent because RDS is the single source of truth.

## Architecture
Region: `us-east-1` • Cluster: `profilelab-cluster` • Service: `application-service` • Health check: `/actuator/health`

```mermaid
flowchart LR
  user[User Browser] --> Localhost
  localhost --> Gateway --> alb[ALB (HTTP :80)\nprofilelab-alb-1305193772.us-east-1.elb.amazonaws.com]
  alb --> ecs[ECS Fargate Service\napplication-service :8081]
  ecs --> rds[RDS PostgreSQL\nprofilelab-postgres.c4xmgs28o4eh.us-east-1.rds.amazonaws.com:5432/profilelab]
  ecr[ECR Image\n480664947885.dkr.ecr.us-east-1.amazonaws.com/application-service:latest] -. pull .-> ecs
  cw[CloudWatch Logs] -. logs .- ecs
```

## Deployed AWS Services (why)
- ALB: Public entry on HTTP 80; handles health checks (`/actuator/health`) and balances traffic to ECS targets.
- ECS Fargate: Runs the stateless Spring Boot task on port 8081; simplifies compute with managed scaling and task IAM roles.
- ECR: Hosts the container image (`:latest`) for immutable deployments to ECS.
- RDS PostgreSQL (private): Durable relational store for profile data; not publicly reachable.
- CloudWatch Logs: Centralized application logs and metrics for health/alarm evaluation.

## How to Access / Demo
- ALB DNS: `http://profilelab-alb-1305193772.us-east-1.elb.amazonaws.com`
- Localhost URL: `http://localhost:3000`
- Write endpoint: `http://profilelab-alb-1305193772.us-east-1.elb.amazonaws.com/application/me`
- Read endpoint: `http://profilelab-alb-1305193772.us-east-1.elb.amazonaws.com/application/me`

Sample calls (replace placeholders):
```sh
# Write (POST)
curl -X POST "http://profilelab-alb-1305193772.us-east-1.elb.amazonaws.com/application/me" \
  -H "Content-Type: application/json" \
  -H Authentication : Bearer <token>
  -d '{"key":"value"}'

# Read (GET)
curl "http://profilelab-alb-1305193772.us-east-1.elb.amazonaws.com/application/me"
```

## Networking, IAM, Secrets (Best Practices)
- Security groups: ALB allows inbound 80 from `0.0.0.0/0`; ECS tasks allow inbound 8081 only from the ALB SG; RDS allows inbound 5432 only from the ECS task SG; RDS not public.
- IAM: Use task execution role for ECR pulls/CloudWatch logs and a scoped task role for app-to-RDS access (no admin policies).
- Secrets: Never committed. Configure DB creds/jwt keys via ECS task env vars or AWS Secrets Manager + task IAM access; avoid plaintext in images or git.

## Monitoring & SLO Plan
- SLOs: 99.5% monthly availability; ALB/ECS p95 latency < 500 ms; 5xx error rate < 1% of requests.
- Alert on: ALB target-unhealthy count > 0 sustained; ECS task restarts/spikes; 5xx surge or error-rate breach; RDS CPU > 70% or connection exhaustion; missing CloudWatch log delivery.

## Repo Structure
- `/application-service` – application source (Java Spring Boot)
- `/network_architecture.png` – architecture diagram
- `/screenshots` – UI/backend evidence
- `/ppt` – slide deck

## AI Usage Disclosure
- Tools: Comet Browser + ChatGPT used to scaffold AWS setup steps and documentation language.
- Example prompt: “Generate an AWS ALB + ECS Fargate deployment plan for a Spring Boot service with RDS and CloudWatch logging in us-east-1.”
- Human review: Verified resource names/ports/health checks; replaced placeholders with actual ARNs/hosts where available; confirmed no secrets committed.



