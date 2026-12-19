# DevOps, Containers and Cloud — Interview Questions and Model Answers

This is a general-purpose technical interview reference. Questions are technology-focused; answers explain mechanisms, design choices, edge cases and operational implications. Examples use neutral domain terminology and synthetic data.

## How to answer technical questions

1. State the core concept precisely.
2. Explain the internal mechanism, not just the definition.
3. Give a small implementation or production example.
4. Cover complexity, correctness and important edge cases.
5. Explain trade-offs and when another approach is preferable.
6. Close with operational considerations where relevant.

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
