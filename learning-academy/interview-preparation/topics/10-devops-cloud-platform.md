# DevOps, Containers and Cloud — Interview Questions and Model Answers

This is a general-purpose technical interview reference. Questions are technology-focused; answers explain mechanisms, design choices, edge cases and operational implications. Examples use neutral domain terminology and synthetic data.

## Answer quality

Substantial answers should naturally explain the concept, internal mechanism, practical implementation, correctness/performance and edge cases, alternatives, and relevant production operations. Tailor depth to the topic and include useful Senior/Staff/Architect-level follow-up questions. Do not expose this editorial guidance as a formula in the answer itself.

Do not claim a tool, framework feature or production experience unless you can explain and substantiate it.
---

## What are the stages of a CI/CD pipeline?

**Model answer**

Checkout, dependency resolution, compilation, unit/integration tests, static analysis, dependency/security scans, immutable artifact build, publication, deployment, smoke/health checks and promotion/rollback. Protect secrets and record artifact provenance.

---

## How do you containerize Spring Boot?

**Model answer**

Use a multi-stage build, compile with a JDK image and run the packaged JAR in a smaller trusted runtime image. Run as non-root, pin base images, define container-aware JVM sizing and health checks, and never bake secrets into image layers.

---

## How do you configure different Kubernetes environments?

**Model answer**

Promote the same immutable image and inject environment configuration through ConfigMaps, Secrets or an external secret manager. Use RBAC, resource requests/limits, probes and controlled Helm/overlay values. Never commit plaintext secrets.
