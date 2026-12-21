# Deployment Operations and Configuration

This track explains how to configure and operate the same Java 17 banking application across local development, CI, application servers, containers, Kubernetes and cloud platforms. Lessons are learning material, not proof that the deployment target is implemented in this repository.

## Lessons

- [01 — Configuration, JNDI, LDAP and secrets](01-configuration-and-secrets.md)

## Learning sequence

1. **Java 17 fundamentals:** learn classpath resources, environment variables, system properties, TLS trust and the JNDI API before using framework abstractions.
2. **Spring Boot configuration:** learn externalized configuration, profiles, typed property binding and validation, data-source settings and config-tree secret files.
3. **Optional Java integrations:** use JNDI only when a managed application server owns the resource. Study LDAP/LDAPS after Spring Security basics; LDAP identity is not application authorization.
4. **Git and GitHub Actions:** configure Git identity and credential management, reviewed branches, the Java 17 build and short-lived deployment identity.
5. **Jenkins, when selected:** understand Jenkins agents, credentials and pipeline configuration as an alternative CI/CD provider; do not add Jenkins alongside GitHub Actions without a requirement.
6. **Choose one initial runtime:** practise either a Linux/systemd or Windows service deployment, then Docker/Compose if containers are required. Keep one immutable artifact and externalize environment configuration.
7. **Secrets and workload identity:** learn least privilege, Vault or the target platform's secret manager, rotation and outage behaviour. Integrate with the runtime chosen in the previous step.
8. **Kubernetes and cloud, when justified:** apply ConfigMaps, secret providers, workload identity, probes, rollout/rollback and then the selected AWS or Azure service.
9. **Verify each step:** test missing configuration, secret-provider outage, rotation, readiness, rollout failure and rollback with synthetic values before progressing.

Do not configure every platform in parallel. Each later step builds on the previous one, and optional technologies (JNDI, Jenkins, Kubernetes, Vault or a specific cloud) are selected only when the deployment needs them.

## Role-based use

- **Application developer:** practise configuration binding, validation, JNDI trade-offs, LDAP trust and safe secret consumption.
- **Platform/release engineer:** map identity, credentials, CI permissions, network rules, health checks and rollback to the chosen platform.
- **Lead/owner:** select one justified deployment path, assign configuration ownership and require audit, rotation and recovery evidence.

## Repository implementation status

The current application has basic Spring configuration and a GitHub Actions Java 17 build/test workflow. JNDI, LDAP authentication, Vault, Jenkins, container images, server service definitions, Kubernetes and cloud deployment are not configured. See the lesson's implementation boundary and [master technical skills matrix](../../docs/TECHNICAL_SKILLS_MATRIX.md) before treating any topic as application or operations coverage.

Exercises must use synthetic configuration and isolated test services. Never use production credentials, real customer data or live payment rails.

## Registry and traceability

See the [149-row skills-matrix crosswalk](../SKILLS_MATRIX_CROSSWALK.csv), [canonical lesson registry](../LESSON_REGISTRY.md) and [authoritative references/version baseline](../REFERENCES_AND_VERSION_BASELINE.md). This index is navigation only; consult the matrix's independent Learning, Application and Operations statuses before treating a topic as complete.
