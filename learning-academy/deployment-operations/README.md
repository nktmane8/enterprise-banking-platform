# Deployment Operations and Configuration

This track explains how to configure and operate the same Java 17 banking application across local development, CI, application servers, containers, Kubernetes and cloud platforms. Lessons are learning material, not proof that the deployment target is implemented in this repository.

## Lessons

- [01 — Configuration, JNDI, LDAP and secrets](01-configuration-and-secrets.md)

## Learning sequence

1. Separate artifacts, non-secret configuration, secret values, workload identity and platform configuration.
2. Learn Spring Boot external configuration and how JNDI-managed data sources differ from application-owned configuration.
3. Distinguish LDAP directory authentication from JNDI resource lookup and secret storage; practise TLS, least privilege and role mapping.
4. Trace secret access and rotation through Vault or a cloud provider using workload identity.
5. Configure source-control authentication and a least-privilege GitHub Actions or Jenkins pipeline.
6. Compare immutable-image deployment to Docker/Compose, Linux/Windows services, Kubernetes, AWS and Azure.
7. Test missing configuration, secret-provider outage, rotation, readiness, rollout failure and rollback with synthetic values.

## Role-based use

- **Application developer:** practise configuration binding, validation, JNDI trade-offs, LDAP trust and safe secret consumption.
- **Platform/release engineer:** map identity, credentials, CI permissions, network rules, health checks and rollback to the chosen platform.
- **Lead/owner:** select one justified deployment path, assign configuration ownership and require audit, rotation and recovery evidence.

## Repository implementation status

The current application has basic Spring configuration and a GitHub Actions Java 17 build/test workflow. JNDI, LDAP authentication, Vault, Jenkins, container images, server service definitions, Kubernetes and cloud deployment are not configured. See the lesson's implementation boundary and [master technical skills matrix](../../docs/TECHNICAL_SKILLS_MATRIX.md) before treating any topic as application or operations coverage.

Exercises must use synthetic configuration and isolated test services. Never use production credentials, real customer data or live payment rails.
