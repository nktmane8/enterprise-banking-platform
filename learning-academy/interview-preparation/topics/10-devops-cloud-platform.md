# DevOps and Cloud Platform — Interview Questions and Model Answers

Examples are platform-neutral with Kubernetes/AWS terminology where useful. Verify command flags and managed-service behaviour against the deployed versions and provider. **Repository boundary:** container, Kubernetes and AWS material here is general learning guidance. It is not evidence that the banking platform is deployed to production AWS/Kubernetes or has production disaster-recovery readiness.

## What are the stages of a CI/CD pipeline?

A robust pipeline normally performs checkout, dependency resolution, compilation, unit tests, integration/contract tests, static analysis, dependency/license/security scanning, artifact/image build, artifact publication, deployment to a controlled environment, smoke/health verification and promotion. Production promotion should use the same immutable artifact that passed validation.

Use least-privilege CI identities, short-lived credentials/OIDC federation where supported, protected branches/environments, signed/provenanced artifacts and auditable approvals. Cache dependencies safely but do not let a cache bypass integrity checks. A failed quality gate should stop promotion; rollback or roll-forward must be an explicit strategy.


**Further question: What is the difference between continuous delivery and continuous deployment?**

Continuous delivery keeps every validated change deployable but may require an explicit release decision. Continuous deployment automatically releases changes that pass the delivery gates. Both require automated tests, security checks, artifact traceability, rollback strategy and environment controls.



## What is the difference between Continuous Integration, Continuous Delivery and Continuous Deployment?

Continuous Integration means developers integrate changes frequently and automated builds/tests provide fast feedback. Continuous Delivery keeps validated changes in a deployable state, with a release decision often made by a person or policy. Continuous Deployment automatically releases changes that pass all required delivery gates.

A reliable pipeline builds immutable artifacts, runs unit/integration/contract tests, checks dependencies and security, records provenance, promotes the same artifact through environments and provides rollback/roll-forward controls. A green build is evidence for the checks that ran, not proof of production correctness or business certification.

**Further question: Why should the same artifact be promoted through environments?**

Rebuilding separately for each environment can produce different binaries and undermine the relationship between tested and deployed code. Build once, identify the artifact by digest, and inject environment-specific configuration and secrets at deployment time.

**Further question: What is the difference between rollback and roll-forward?**

Rollback redeploys a previously known version; roll-forward deploys a new version that corrects the defect. Database changes and irreversible events can make rollback unsafe, so use backward-compatible migrations and explicit recovery plans.

## How do you containerize a Spring Boot application?

Use a multi-stage build: a trusted JDK/build image compiles/packages the application, then a smaller supported runtime image executes it. Run as a non-root user, pin image digests or controlled versions, include only required files, set a read-only filesystem where possible, and avoid embedding secrets in build arguments or image layers.

```dockerfile
FROM eclipse-temurin:17-jdk AS build
WORKDIR /workspace
COPY . .
RUN ./mvnw -B -DskipTests package

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /workspace/target/app.jar app.jar
USER 10001
EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "/app/app.jar"]
```

The example is illustrative: pin a supported image digest, verify the actual artifact path, configure JVM memory based on container limits and avoid skipping tests in the real pipeline. Use a non-root UID/GID and vulnerability scanning.


**Further question: Why should the same image be promoted across environments?**

Building once and promoting the same immutable artifact reduces drift: the binary tested in CI is the one deployed later. Environment-specific configuration and secrets are injected at runtime. Verify image digest, provenance and configuration separately; rebuilding for each environment defeats artifact identity.



## What is the difference between a container image and a container?

An image is an immutable, layered package containing the filesystem and metadata needed to start a container. A container is a running or stopped instance created from an image with its own process, filesystem view, network and resource constraints. Multiple containers can be created from the same image while maintaining separate runtime state.

Keep images small, reproducible and free of secrets; pin base images by digest where supply-chain policy requires it, run as a non-root user, scan dependencies and publish provenance. Containers share the host kernel and are not equivalent to full virtual machines or an automatic security boundary.

**Further question: Does a container contain its own kernel?**

Normally no. Containers isolate processes while sharing the host operating-system kernel. Virtual machines generally include a guest OS kernel, so their isolation and resource model differ.

**Further question: Why should containers be treated as replaceable and mostly stateless?**

Orchestrators may reschedule or recreate them during scaling, upgrades or failures. Persist durable state in managed storage/services and externalize configuration; local container filesystems should not be the only copy of important data.

## How do you manage environments in Kubernetes?

Build one immutable image and promote it through environments. Inject non-secret configuration through ConfigMaps/Helm values and secrets through Kubernetes Secrets backed by an external secret manager or CSI integration. Apply RBAC, namespace/network policies, resource requests/limits, service accounts and admission controls. Keep configuration versioned and reviewable without committing secret values.

Avoid environment-specific image rebuilds; they undermine artifact promotion and provenance. Use deployment strategies such as rolling update, blue/green or canary according to state compatibility and rollback requirements.


**Further question: How should secrets be handled in Kubernetes?**

Do not commit secret values to manifests or container images. Use a managed secret store or encrypted secret workflow, restrict RBAC and namespace access, rotate credentials, and prevent values from appearing in logs or diagnostic output. Kubernetes Secret objects are not a complete secret-management strategy by themselves.


## Deployment, ReplicaSet, Pod and Service

A Deployment manages ReplicaSets, which maintain the requested number of Pods. A Pod is the smallest deployable unit and can contain one or more tightly coupled containers. A Service provides a stable virtual endpoint for a changing set of matching Pods. Readiness controls whether a Pod receives Service traffic; liveness controls whether Kubernetes restarts a container; startup probes allow slow-starting apps time to initialize.

Do not use liveness to check every downstream dependency: a temporary DB outage can trigger restart storms. Readiness should reflect whether the instance can safely serve requests. Set termination grace period, handle SIGTERM, stop accepting new work, drain in-flight requests and close resources.


**Further question: How would you design graceful shutdown for Kafka consumers and HTTP requests?**

On termination, stop accepting new HTTP traffic, fail readiness, drain in-flight requests within a deadline, stop polling Kafka, finish or safely abandon current work, commit offsets only after durable effects, and close resources. The termination grace period and consumer rebalance behaviour must be tested under interruption.


## Requests, limits and autoscaling

Requests influence scheduling and are used by resource-based autoscaling; limits constrain resource consumption. CPU limits can cause throttling; memory-limit breaches can trigger OOMKilled. HPA scales replicas from metrics such as CPU/memory or custom metrics, but scaling requires enough cluster capacity and downstream capacity.

Do not set CPU/memory values by guesswork. Load test, inspect working set/GC/native memory, CPU throttling, queue depth and latency. Scale on a metric that represents demand and bottleneck, not just CPU. More replicas can worsen DB connection exhaustion or hot-partition contention.


**Further question: Why can raising HPA replica count make database latency worse?**

More replicas can multiply concurrent database requests and connection pools, saturating the database and increasing lock/queue waits. Scale only with downstream capacity in view; cap per-instance pools, use admission control and monitor database utilization and tail latency alongside CPU.


## Configuration and secrets

Use environment-specific external configuration with validation at startup. Keep credentials in a secret manager, rotate them and grant services only the permissions they need. Do not log configuration maps wholesale. Support secret refresh/restart behaviour explicitly; many applications only read environment variables at process startup.


**Further question: What should happen when required configuration is missing?**

Fail fast during startup with a clear, non-sensitive validation error rather than silently selecting an unsafe default. Validate types, ranges and cross-field constraints, and expose the active non-secret configuration version for diagnostics.


## Graceful shutdown and health checks

On termination, stop readiness first so new traffic is drained, stop accepting new work, allow bounded in-flight requests to finish, stop consumers/dispatchers safely, commit/acknowledge only completed work and close connection pools. Align Kubernetes termination grace period with application shutdown timeouts and load-balancer propagation.

Separate liveness (process can continue) from readiness (can serve traffic) and startup (initialization has completed). Health endpoints should not expose secrets or detailed internals publicly.


**Further question: How do readiness and liveness probes differ?**

Readiness answers whether an instance should receive new traffic; liveness answers whether the process is irrecoverably unhealthy and should be restarted. A dependency outage should not automatically fail liveness and cause restart loops. Configure startup probes for slow initialization and give shutdown enough time to drain work.


## Linux troubleshooting commands

Useful first checks include:
- `ps -ef | grep java` or `pgrep -af java`: identify process and arguments.
- `top -H -p <pid>`: inspect per-thread CPU usage.
- `jcmd <pid> Thread.print`: thread dump on supported JDKs.
- `jcmd <pid> GC.heap_info`: heap information.
- `jcmd <pid> VM.native_memory summary`: native memory tracking when enabled.
- `ss -lntp`: listening TCP sockets.
- `df -h`, `free -m`, `iostat`, `vmstat`: disk, memory and system pressure.
- `journalctl` / container logs: service logs.

Correlate command output with metrics, traces and deployment events. Do not kill a process or delete files before understanding whether it is managed by an orchestrator and whether state is durable.


**Further question: What causes OOMKilled versus Java OutOfMemoryError?**

OOMKilled is a container/runtime termination after the process exceeds its memory limit or the node invokes memory pressure handling; the JVM may not get a chance to throw an exception. Java OutOfMemoryError is raised by the JVM when a managed allocation/resource cannot be satisfied. Inspect container limits, cgroup metrics, JVM heap and native memory separately.


## AWS architecture considerations

For a containerized service, common building blocks include ECR for images, ECS or EKS for orchestration, ALB/NLB for traffic, IAM roles for workload identity, Secrets Manager/SSM Parameter Store for configuration secrets, CloudWatch for logs/metrics and RDS for managed relational databases. Choose managed services where they reduce operational burden, but understand availability zones, backups, encryption, IAM policies, network boundaries and cost.

Use IAM roles rather than long-lived access keys. Place private workloads in private subnets, expose only required ingress, use security groups as stateful network controls and encrypt data in transit/at rest. Design multi-AZ and disaster recovery based on RTO/RPO rather than assuming “cloud” means highly available.


**Further question: What is the difference between RTO and RPO, and how do they shape cloud architecture?**

RTO is the target maximum time to restore service; RPO is the target maximum data loss measured in time. Tighter targets require more frequent/continuous replication, automation, redundancy and tested recovery, which increase cost and complexity. A backup is not proof of recovery: regularly restore and measure both objectives.


## Observability in production

Use structured logs with correlation/trace IDs, metrics for rate/errors/duration/saturation, and distributed traces across service boundaries. Define SLIs/SLOs and alerts on user-visible symptoms. Monitor JVM heap/GC, thread pools, connection pools, queue depth/consumer lag, retry/DLT volume, pod restarts, throttling and downstream latency.

Logs are not a substitute for metrics; metrics identify patterns, traces explain request paths and logs provide event detail. Avoid high-cardinality metric labels and sensitive data in telemetry.


**Further question: How do logs, metrics and traces complement each other?**

Metrics reveal aggregate trends and alertable symptoms, traces show a request's path and latency across components, and structured logs provide event-level context. Correlate them with stable trace/request identifiers, redact sensitive data, and define retention and access controls.

