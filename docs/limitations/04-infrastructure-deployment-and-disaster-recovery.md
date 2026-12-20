# Infrastructure Deployment and Disaster-Recovery Readiness

**Status:** Proposed solution design; production deployment and disaster-recovery readiness are not established.  
**Scope:** Reproducible disposable learning environments and recovery exercises. No production deployment or real financial data.

## 1. Problem and risk analysis

A passing local build does not prove that an application can be packaged, configured, deployed, monitored, backed up, restored or recovered after infrastructure failure. Production readiness additionally depends on organizational controls, cloud governance, network/security design, service objectives and tested operational ownership.

## 2. Target environments

- **Local development:** Docker Compose or equivalent disposable dependencies; synthetic data; developer-only credentials.
- **CI integration:** ephemeral PostgreSQL and Kafka using Testcontainers or disposable service containers.
- **Learning Kubernetes:** local cluster such as kind/minikube, with non-production manifests, resource limits, probes and synthetic data.
- **Production:** explicitly out of scope. Do not create production cloud resources, credentials, domains or deployable claims under this design.

## 3. Recommended deployment architecture

### 3.1 Build artifact

- Reproducible Maven build with pinned plugin/dependency versions and supported Java runtime.
- Minimal non-root container image with maintained base image.
- Dependency and image scanning; SBOM and build provenance where supported.
- No credentials or environment-specific configuration baked into the image.
- Publish only to a learning/local registry.

### 3.2 Runtime and security

- Externalize issuer, database, Kafka and application configuration.
- Inject environment-specific secrets; keep local secrets disposable and out of version control.
- Use least-privilege database roles and Kafka ACLs.
- Define network boundaries for the local cluster.
- Set CPU/memory requests and limits, graceful shutdown and bounded connection pools.
- Give liveness and readiness probes distinct semantics; readiness must fail when an instance cannot safely serve requests.
- Do not expose actuator/admin endpoints publicly.

### 3.3 Observability

Provide structured logs, correlation IDs, metrics and traces across HTTP, database and Kafka. Observe request error/latency, JVM health, pool saturation, database health, Kafka lag, retry/DLT rate and replay activity. Redact tokens and sensitive values.

## 4. Backup and disaster-recovery design

### 4.1 Recovery objectives

Define learning-exercise RPO (maximum acceptable data loss) and RTO (maximum restore time) before testing. Do not invent production targets; choose and label educational targets for the simulated workload.

### 4.2 PostgreSQL

- Use backup methods appropriate to the PostgreSQL version (logical and/or physical base backup with WAL archiving).
- Store backups outside the database container/volume.
- Encrypt backups where supported and restrict access.
- Record timestamp, database version, migration level and checksum.
- Restore into a clean disposable environment. A successful backup command alone is not proof of recoverability.

### 4.3 Kafka

- Document topic/partition configuration, replication assumptions and retention.
- A single-node local broker can lose data with broker loss; do not label it highly available.
- For a multi-broker exercise, test broker failure/restart and replication behaviour with synthetic events.
- Define how offsets, consumer state, schema versions and DLT/replay state are restored or reconciled.
- Do not assume PostgreSQL backup and Kafka snapshots form a globally atomic cross-system snapshot.

### 4.4 Recovery sequence

1. Declare the exercise and record the simulated failure.
2. Restore PostgreSQL into an isolated environment and verify schema/migrations.
3. Restore/recreate broker topics and determine offset/event recovery strategy.
4. Start consumers in controlled mode; prevent duplicate side effects through inbox/idempotency.
5. Run reconciliation and compare ledger projections/journal invariants.
6. Re-enable traffic only after health, authorization, lag and reconciliation gates pass.
7. Record measured RPO/RTO, discrepancies, manual steps and corrective actions.

## 5. Implementation plan

1. Inventory Dockerfiles, Compose, Maven build, workflows, configuration, health endpoints and dependencies.
2. Establish repeatable local startup/shutdown using synthetic data.
3. Add container build, non-root runtime, health probes and resource limits.
4. Add CI build, image/dependency scanning, SBOM and manifest validation where available.
5. Add local Kubernetes manifests and a documented disposable deployment.
6. Add backup/restore procedure with checksums and safe destination validation.
7. Exercise database loss, broker restart, application restart, configuration error and interrupted restore.
8. Run a full restore-and-reconcile exercise and publish measured results.

## 6. Acceptance criteria

- [ ] Clean checkout can build and start the documented local environment.
- [ ] Images run non-root and contain no secrets.
- [ ] Configuration/credentials are externalized and validated at startup.
- [ ] Health/readiness probes reflect actual serving capability.
- [ ] Resource limits, graceful shutdown and connection/consumer bounds are configured.
- [ ] CI validates build, tests, container/dependency risks and manifests as applicable.
- [ ] PostgreSQL backup is checksummed and restored into a clean disposable instance.
- [ ] Kafka failure/restart and offset/replay behaviour are exercised and documented.
- [ ] Post-restore reconciliation proves invariants and identifies discrepancies.
- [ ] Learning RPO/RTO targets and measured results are recorded.
- [ ] No production deployment, production credentials or real customer data are used.

## 7. Residual risk

A local Kubernetes exercise is not production operations. Production readiness requires governed cloud infrastructure, network segmentation, managed secrets/keys, multi-zone resilience, load testing, vulnerability management, on-call ownership, incident exercises, vendor controls, cost governance and independently reviewed recovery procedures.
