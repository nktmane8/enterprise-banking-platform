# Overpacked Curriculum Placeholder Review

**Review date:** 2026-12-21  
**Purpose:** Resolve the Academy's overpacked-placeholder acceptance criterion without silently changing stable registry IDs or pretending placeholders are authored lessons.

## Decision

The current 108 curriculum entries remain stable parent/grouping IDs. Where one placeholder combines independent concepts, this review records a proposed decomposition and its dependency order. Child IDs and files are created only when a child lesson is authored and reviewed; no placeholder is promoted to an authored lesson by this document.

The lesson author must select one bounded learning outcome per child lesson, define prerequisites, include a runnable or worked example where appropriate, and update the registry/crosswalk/indexes. Parent IDs remain as track-level groupings or explicit aliases once children exist.

## Decomposition register

| Parent ID | Current compound scope | Proposed bounded lessons / subtopics | Decision |
|---|---|---|---|
| `CURR-JAVA17-02` | Exceptions, streams, Optional, NIO, large files | Exception taxonomy/error propagation; Stream pipelines/collectors; Optional/null contracts; NIO/bounded-memory file processing | Split before authoring; exception and stream anchors already exist separately. |
| `CURR-ARCH-03` | Load balancers, gateways, DB selection, partitioning, sharding, replication | Traffic entry/routing; database selection and data ownership; partitioning/sharding; replication/failover | Keep parent as grouping; teach decisions separately. |
| `CURR-ARCH-06` | Rate limiting, admission control, multi-region, DR, RTO/RPO | Admission control/rate limiting; regional topology; backup/restore and DR objectives | Split by control-plane concern and failure domain. |
| `CURR-REDIS-01` | Redis architecture and seven data structures | Redis architecture/keyspace; strings/hashes; lists/sets/sorted sets; streams and consumer groups | Split data structures into examples driven by use case. |
| `CURR-REDIS-04` | Stampede, penetration, avalanche and hot keys | Cache stampede; cache penetration; TTL avalanche; hot-key mitigation | Four independent failure modes; keep one overview parent. |
| `CURR-MSG-06` | Outbox, inbox, CDC/Debezium, Saga, delivery semantics | Outbox/inbox; CDC/Debezium; Saga coordination; delivery guarantees and idempotency | Preserve dependency order; do not claim exactly-once network delivery. |
| `CURR-MSG-07` | Schema Registry, backpressure, retries, DLQ and replay | Schema compatibility; backpressure/retry policy; DLQ classification and operator-controlled replay | Split operationally distinct lifecycle stages. |
| `CURR-MS-06` | Database-per-service, CQRS, event sourcing, schema evolution | Data ownership; CQRS/read models; event sourcing; compatible schema evolution | Separate patterns and explicitly state when not to use them. |
| `CURR-SPRING-04` | Transactions, validation, exception handling, JDBC, Spring Data | Transaction proxy/boundary; validation/error mapping; JDBC transaction control; Spring Data comparison | Teach JDBC/ACID prerequisites before abstractions. |
| `CURR-PLATFORM-04` | ConfigMaps, Secrets, RBAC, probes, resources, HPA/PDB | Configuration/secrets; identity/RBAC; health probes; resource requests/limits; autoscaling/disruption | Split by operational control. |
| `CURR-PLATFORM-07` | Linux, shell, networking, certificates, troubleshooting | Shell/process/filesystem; TCP/DNS/routing; TLS/certificates; production troubleshooting | Split foundational OS/networking before incident labs. |
| `CURR-CLOUD-01` | Azure AKS, ACR, VNet, Entra ID, PostgreSQL, Redis, Blob | Identity/network; container/Kubernetes services; managed data services and storage | Teach service boundaries and managed-service failure modes separately. |
| `CURR-SECURITY-03` | SQL injection, XSS, CSRF, SSRF, unsafe deserialization | Injection families; browser-origin/session attacks; SSRF and deserialization | Separate trust boundaries and mitigations. |
| `CURR-TEST-08` | Concurrency, rollback, duplicate delivery, financial invariants | Concurrent state transitions; transaction rollback; redelivery/idempotency; ledger invariants | Each needs distinct deterministic assertions and failure injection. |
| `CURR-FRONTEND-10` | Banking UI across login, dashboard, accounts, transfers, history, BBPS, cards, rewards, orders | Shell/authentication; accounts/transfers; history; BBPS/cards; rewards/orders | Treat as a journey map, not one lesson or one UI implementation. |
| `CURR-BFS-01` | Accounts, deposits, lending and repayment | Account types/lifecycle; deposit products/interest; loan lifecycle/repayment | Separate products and accounting events. |
| `CURR-OBS-04` | Resilience, chaos, backup/restore and DR | Resilience patterns; controlled fault experiments; backup/restore; DR objectives and exercises | Keep a shared reliability parent; do not imply production chaos testing exists. |
| `CURR-DSA-03` | Recursion, backtracking, greedy and dynamic programming | Recursion/tree traversal; backtracking; greedy proofs; DP state/transition design | Separate proof techniques and complexity analysis. |
| `CURR-AI-06` | Prompt injection, data leakage, evaluation, governance and audit | Prompt injection; privacy/data leakage; evaluation/red-teaming; governance/audit | Keep security and evaluation as distinct outcomes. |
| `CURR-OBS-01` | Micrometer, Prometheus and Grafana metrics/dashboards | Instrumentation; metric types/cardinality; scraping/storage; dashboard and alert design | Separate instrumentation from backend and visualization. |

## Lesson numbering collision

Two banking lesson files retain legacy filenames beginning with `11-`. Stable IDs remain unchanged. The learner-facing sequence is now:
- **11A — Transactional ledger posting**: `BFS-LEDGER-TRANSACTIONAL-01`
- **11B — Webhook subscriptions and event contracts**: `BFS-WEBHOOK-CONTRACTS-01`

The banking track index and lesson headings use these display labels. No permanent ID or file path was silently renumbered.

## Acceptance boundary

This review resolves the documentation/decision requirement for overpacked placeholders. It does **not** claim the proposed child lessons have been authored, technically reviewed, tested or mastered. Those remain planned learning work and must retain separate status in the skills matrix.
