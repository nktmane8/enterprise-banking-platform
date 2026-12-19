# Deployment Configuration, JNDI and Secrets

> **Track:** [Deployment Operations and Configuration](README.md), Java/Spring, CI/CD and security
> **Status:** learning guidance; the examples below are not deployed configuration
> **Safety:** use synthetic values only. Never commit credentials, tokens, private keys or real customer data.

## 1. What this lesson teaches

Configuration is the set of values and resources that let the same application run safely in local development, CI, a container, a Java application server, Kubernetes or a cloud service. Separate:

- **Application artifact:** the same versioned JAR or image promoted between environments.
- **Non-secret configuration:** profile, port, feature settings and service endpoints.
- **Secrets:** database passwords, signing keys and Vault/cloud credentials.
- **Workload identity:** the machine, pod or job identity used to obtain permissions or secrets.
- **Platform configuration:** network access, service accounts, roles, resource limits, health checks and rollout policy.

Do not bake environment-specific values into the JAR or container image. Configuration should be explicit, validated at startup and changed through reviewed deployment configuration. Missing required configuration must fail closed; never fall back to a sample password or permissive security setting.

### Choose a learning path

- **Application developer:** learn Java 17 configuration basics, then Spring Boot configuration and validation; add JNDI, LDAP or secret-provider integration only when the chosen runtime requires it.
- **Platform/release engineer:** follow the Java/Spring build first, then Git/GitHub Actions, Jenkins if selected, one server/container target, and finally Kubernetes or cloud deployment.
- **Lead/owner:** review the sequential roadmap, target comparison, failure handling, trade-offs and access ownership before approving a deployment design.

For the recommended Java-first progression and prerequisites, follow the [track learning sequence](README.md#learning-sequence). In particular, learn Java configuration before Spring Boot binding, learn LDAP only after Spring Security basics, and treat JNDI as an optional managed-server integration rather than a required step.

### Why a bank needs it and who uses it

The same synthetic transfer service should be promoted from test to production without rebuilding different code or copying credentials between environments. Correct configuration limits which database, broker and simulated/approved provider the service can reach, supports controlled secret rotation, and makes a rollback reproducible.

- **Application developers** define required property names, validate startup and test missing or invalid values.
- **Platform and release engineers** provision runtime identity, networking, deployment values, rollout and rollback.
- **Security and operations teams** approve access policies, monitor secret access and respond to rotation or outage incidents.
- **Database and messaging owners** provision endpoints, certificates, connection limits and service permissions.

### Synthetic banking configuration example

For a future transfer service, database and broker addresses are non-secret configuration; a database password, broker credential or signing key is secret material. The shape could be:

```yaml
spring:
  datasource:
    url: ${BANKING_DB_URL}
    username: ${BANKING_DB_USERNAME}
  kafka:
    bootstrap-servers: ${BANKING_KAFKA_BOOTSTRAP_SERVERS}
```

The password would come from the selected secret provider, not this file. A payment API endpoint should be a reviewed environment-specific URL pointing to a simulator in development and to an approved endpoint in a real deployment; never place a credential in the URL. This repository does not yet configure a database connection, Kafka client or payment API, so these property names are illustrative. Configuration must not replace transfer idempotency, authorization, ledger invariants or reconciliation.

## 2. Current repository boundary

The current application configuration is [`banking-platform/src/main/resources/application.yml`](../../banking-platform/src/main/resources/application.yml). It sets the application name, graceful shutdown and Actuator endpoint exposure. The existing [GitHub Actions workflow](../../.github/workflows/ci.yml) runs Java 17 Maven verification for pull requests and pushes to `main`.

The current backend is a modular monolith, as described in [ADR-0005](../../docs/architecture/adr/ADR-0005-modular-monolith-to-microservices.md). The current `main` branch does **not** contain a configured JNDI data source, Vault integration, LDAP/Spring Security authentication, Jenkins pipeline, Docker image/Compose deployment, Kubernetes manifests, Linux service unit or cloud deployment. The examples below explain options and safe configuration patterns; they are not claims of working deployment support.

## 3. JNDI for managed Java application servers

**JNDI** (Java Naming and Directory Interface) lets an application look up a resource by a name supplied by its runtime environment. A Java application server can create a JDBC connection pool and bind it under a name such as `java:comp/env/jdbc/BankingDataSource`. The application looks up that resource instead of creating the pool itself.

For Spring Boot, a managed-server profile can refer to a configured data source:

```yaml
spring:
  datasource:
    jndi-name: java:comp/env/jdbc/BankingDataSource
```

The server administrator configures the actual JDBC driver, pool limits, TLS, database endpoint and secret source. Keep credentials out of the application archive and server XML committed to Git. Use a server-supported secret store or Vault integration, restrict who can inspect the resource, and bind only local, approved names. Never derive a JNDI lookup name from untrusted request data or enable remote naming lookups for application-controlled values.

JNDI is **not** a secret manager, deployment technology or banking-system boundary. It is most useful when an organization already manages shared resources in a Java/Jakarta EE application server or servlet container. For the current Spring Boot application and container/cloud deployments, externalized Spring configuration and workload identity are generally simpler. Select JNDI only for a real managed-server requirement and document the choice in an ADR.

### LDAP directories and application identity

**LDAP** (Lightweight Directory Access Protocol) is a protocol for querying and updating directory records, commonly used with enterprise directories such as Microsoft Active Directory. It can provide workforce authentication and group membership; it is not the bank's customer/account database, a secrets manager or an authorization policy by itself.

JNDI and LDAP are related but different: JNDI is a Java naming/lookup API that can access an LDAP directory, while LDAP is the directory protocol. A JNDI JDBC data-source lookup does not imply LDAP authentication.

If a future workforce-facing application integrates with a directory, keep the endpoint and search base as non-secret configuration and the service bind credential in Vault or the platform secret manager:

```yaml
spring:
  ldap:
    urls: ldaps://directory.example.invalid:636
    base: dc=example,dc=invalid
    username: ${LDAP_BIND_DN}
```

This is illustrative only; Spring LDAP/Security dependencies and authentication flows are not configured in this repository. Do not put `spring.ldap.password` in Git. Require TLS certificate and hostname validation, use a read-only identity restricted to the required base DN, escape user-controlled filter values, set connection/read timeouts, and map approved directory groups to application authorities explicitly. Directory group membership is an input to authorization, not a replacement for application authorization checks or audit.

For authentication, a directory outage must fail closed; an emergency access path, if required, must be separately approved, time-limited and audited. Any group cache needs a defined TTL and revocation delay. Never log passwords, bind responses, full directory records or unnecessary personal data. Test TLS trust, bind failures, group-to-role mapping, disabled users and outage behaviour with synthetic directory entries or controlled test doubles.

## 4. Vault and secret lifecycle

HashiCorp Vault can store static secrets, issue dynamic credentials, authenticate workloads and record audited access. A safe adoption needs more than adding a URL to application configuration:

1. Choose a secrets engine and policy. Grant the application access only to the paths and operations it needs.
2. Authenticate the workload using a platform identity (for example Kubernetes auth, a cloud workload identity or a tightly managed machine identity). Avoid long-lived Vault tokens in source control or reusable pipeline variables.
3. Prefer short-lived dynamic database credentials where the database and application lifecycle support them. Otherwise, define ownership, rotation, revocation and emergency replacement for static credentials.
4. Configure TLS verification, Vault availability, token renewal, secret lease handling and audit delivery.
5. Decide how the application receives rotation. A process that reads a secret once at startup may need a controlled restart or a refresh mechanism; changing a secret in Vault does not automatically update an existing connection pool.
6. Fail startup or mark readiness false when a required secret cannot be obtained. Do not log secret values or continue with a default.

Spring Cloud Vault can integrate Vault values into Spring's external configuration, but this repository has not added that dependency. Before adding it, verify compatibility with the chosen Spring Boot release, compare alternatives such as the platform's native secret manager, and record the selection in an ADR. The conceptual shape may look like:

```yaml
spring:
  config:
    import: vault://
```

That snippet alone is not a complete or deployable Vault setup. It requires a compatible integration, trusted Vault endpoint, workload authentication, policy, TLS and an operational rotation plan.

## 5. Configuration by delivery stage and deployment target

| Target | Non-secret configuration | Secret source and identity | Key operational controls |
|---|---|---|---|
| Local development | Local Spring profile and synthetic endpoints | Developer secret store or ignored local file containing disposable values | Never copy production credentials; keep local config out of Git |
| Git/GitHub | Source, reviewed pipeline and deployment definitions | GitHub OIDC to cloud identity for supported deploys; repository/environment secrets only when federation is unavailable | Protected branches/environments, least-privilege workflow permissions, secret scanning and reviewed changes |
| Jenkins | Versioned `Jenkinsfile`, JDK 17 tool, Maven command and artifact settings | Jenkins credential IDs or Vault/workload federation; inject only for the required stage | Hardened controller, isolated ephemeral agents, RBAC, TLS, plugin control, audit and no secrets in console output |
| Docker/Compose | Image tag, port and non-secret settings | Local-only ignored file for disposable development; production platform secret provider | Immutable image, non-root user, no secrets in Dockerfile/build args/layers, health checks and resource limits |
| Linux server/systemd | Service unit, profile, port and filesystem paths | Vault Agent or systemd credentials on supported versions, readable only by the service | Dedicated OS user, restricted filesystem, TLS, firewall, restart policy, logs, backups and rollback |
| Windows Server | Service wrapper, Java 17 path, ports and filesystem paths | Approved machine/service identity and protected file/credential store; no credentials in service arguments | Restricted service account, NTFS ACLs, certificate store, event logs, firewall and tested service rollback |
| Kubernetes | ConfigMap, Deployment, Service, probes, resource requests/limits | Vault CSI/agent, External Secrets integration or a cloud workload identity; Kubernetes Secret only with strict controls | RBAC, namespace isolation, encrypted etcd, network policy, Pod security, rollout/rollback and secret rotation |
| AWS ECS/EKS/Lambda | Task, pod or function configuration and resource limits | Task/execution role, EKS workload identity or Lambda execution role accessing Secrets Manager/Parameter Store | IAM least privilege, no static access keys, VPC rules, logs/metrics, controlled concurrency and deployment rollback |
| Azure App Service/AKS | App settings, deployment slots, pod configuration and health probes | Managed identity and Key Vault references/provider | Least-privilege identity, private networking where required, audit, rotation and slot/rollout rollback |

This table is a decision aid. Choose one supported path for an actual deployment rather than configuring every platform at once.

## 6. Git and CI configuration

Git stores source and reviewed configuration, not runtime secrets. In local development, use a credential manager for Git authentication; do not put access tokens in remote URLs, shell history, `.gitconfig`, Maven settings committed to the repository or a checked-in `.env` file.

Set a local commit identity with your own verified details; this is author metadata, not authentication:

```shell
git config --global user.name "Your Name"
git config --global user.email "verified-address@example.invalid"
```

Use the organization's approved Git Credential Manager or SSO flow for authentication. Never use a personal access token as the Git author name or embed it in the remote URL.

For repository and CI configuration:

- Protect `main`; require reviewed pull requests and the Java 17 verification workflow.
- Keep workflow permissions minimal. A build job should not receive deployment permissions.
- Promote the same immutable artifact between environments; do not rebuild different code for production.
- Use GitHub Actions OIDC to obtain short-lived cloud credentials when supported. Scope the trust policy to the repository, branch or protected environment.
- Store unavoidable CI credentials in the platform's secret store and scope them to a protected environment and deployment stage.
- Masking is not a guarantee: do not print credentials, enable shell tracing around secret use or pass secrets as command-line arguments.
- Add secret scanning and revoke/rotate any credential that is accidentally committed. Deleting a Git file does not remove its value from history.

The checked-in workflow currently runs tests only. A deployment stage, environment approval and cloud identity have not been implemented.

## 7. Jenkins configuration

Keep the pipeline definition in a reviewed `Jenkinsfile`. A minimal build stage for this repository could be:

```groovy
pipeline {
    agent { label 'jdk17-maven' }
    stages {
        stage('Verify') {
            steps {
                checkout scm
                sh 'mvn --batch-mode --no-transfer-progress -f banking-platform/pom.xml clean verify'
            }
        }
    }
}
```

This is an illustrative build pipeline, not a checked-in Jenkins deployment pipeline. For a real Jenkins installation:

- Run builds on isolated agents rather than the controller. Prefer ephemeral agents and do not let untrusted pull-request code access deployment credentials.
- Pin and review plugins; manage controller configuration, backups, TLS, authentication and authorization.
- Use credential IDs in pipeline code, not secret values. Fetch a secret only in the stage that needs it and keep the output redacted.
- Separate build, security checks, artifact publication, approval and deployment stages. Require an authorized environment approval before production.
- Prefer short-lived identity federation or Vault integration over static cloud keys.
- Record build provenance and deploy the exact artifact digest that passed verification.

## 8. Docker and Docker Compose configuration

Build one immutable image containing the application and its runtime, not environment credentials. Pass non-secret settings through the platform. For local Compose, a developer may use an ignored file of synthetic values; ensure it is not included in the build context or committed.

Do not place secrets in `Dockerfile` `ARG`/`ENV`, image labels, build logs or image layers. Compose secrets are mounted files, not a secret-management service; protect and provision their source through an approved host or secret provider. Do not treat a plain environment file as a production vault. Run as a non-root user, expose only required ports and configure health checks and resource limits.

## 9. Kubernetes configuration

Use a ConfigMap for non-secret configuration and a Secret provider for credentials. A Kubernetes Secret is base64-encoded data, not automatically encrypted at rest. Configure encryption for etcd, strict RBAC and audit; do not commit plaintext Secret manifests.

For production, prefer Vault CSI/agent or a supported external-secrets integration with Kubernetes/cloud workload identity. A mounted secret file can be consumed with Spring Boot's config-tree support, for example:

```yaml
spring:
  config:
    import: configtree:/run/banking-secrets/
```

The mounted directory must contain only the required secret keys, be read-only to the application, and use restrictive file permissions. The CSI driver/provider, service account identity, Vault/Key Vault policy and rotation behaviour must all be configured separately. Do not assume a mounted value refreshes an existing database pool; test refresh or perform a controlled rollout.

For example, the mounted file holding the database password would be named `spring.datasource.password` inside the config-tree directory. Never commit that file or a Secret manifest containing its value.

Also configure readiness and liveness probes for their distinct purposes, CPU/memory requests and limits, graceful shutdown, replica strategy, disruption budget, network policy and a rollback path. Do not put secret values in Helm `values.yaml`; use references to the external provider.

## 10. Linux server and Java application-server configuration

For a standalone Spring Boot JAR on Linux:

- Install a supported Java 17 runtime and run the service as a dedicated unprivileged user.
- Keep the JAR in a versioned release directory and switch a controlled `current` symlink during deployment.
- Put non-secret settings in reviewed server configuration. Deliver secrets from Vault Agent or systemd credentials, with restrictive ownership and permissions.
- Configure systemd restart behaviour, graceful stop, filesystem protections, resource limits, log collection, TLS termination and firewall rules.
- Use readiness checks before switching traffic. Keep the prior artifact available for rollback.

On systemd versions with credential support, `LoadCredential=` can provide a secret file to the service without storing the secret in the unit. A service can use Spring Boot config-tree import for a directory of credential files, but validate the chosen systemd version, path expansion, file permissions and Spring configuration binding before deployment. An `EnvironmentFile` should contain only non-secret settings unless the organization's secret-handling policy explicitly approves otherwise.

For a managed Java application server, configure the JNDI data source, connection pool and security identity in the server's protected administration layer. Use a server-specific runbook because resource syntax and secret integration differ across Tomcat, WildFly/JBoss, WebLogic and other servers. Do not copy one vendor's XML into another server.

For Windows Server, run the JAR as a dedicated service identity through the organization's approved Windows service manager. Restrict NTFS access to configuration and secret files, use the machine certificate store for TLS where appropriate, and send service logs to the managed event/logging platform. The service wrapper, credential source and upgrade/rollback procedure are organization-specific; they are not configured in this repository.

## 11. Cloud-specific configuration notes

### AWS

- **ECS:** use task execution roles for image/log operations and a task role for application access. Reference Secrets Manager or Parameter Store values; define whether secrets are injected at startup or fetched and cached by the application, then test rotation.
- **EKS:** use EKS Pod Identity or IRSA rather than static AWS keys. Restrict the role to required secret paths and resources; integrate the chosen CSI/external-secrets provider.
- **Lambda:** keep non-secret settings in function configuration, use an execution role for secret retrieval, and cache secrets only with a documented rotation interval. Set reserved concurrency with database capacity in mind. A timeout after a database commit is still an unknown outcome and must use durable idempotency/reconciliation.
- Separate deployment role from runtime role. CI should assume a short-lived deploy role; the running workload should receive only its own runtime permissions.

### Azure

- Use managed identity/workload identity to access Key Vault. For App Service, use approved app settings or Key Vault references; for AKS, use workload identity and the Key Vault CSI/provider integration.
- Keep secret values out of pipeline YAML and committed manifests. Restrict identity to specific vault objects and use deployment slots or controlled rollouts for rollback.
- Record certificate, private endpoint, network and rotation requirements for the actual Azure service selected.

Neither cloud configuration is implemented in this repository. Do not create real cloud resources or use production accounts for the exercises.

## 12. Failure handling and verification

| Failure | Safe response |
|---|---|
| Required secret or configuration is missing | Fail startup or remain unready; do not use a default credential |
| Vault or cloud secret service is unavailable | Apply a bounded retry during startup, then fail visibly; do not log secret data or silently downgrade |
| Secret rotates while the process is running | Follow the documented lease/refresh/restart policy; verify connection-pool behaviour |
| A deployment has the wrong profile or endpoint | Validate configuration schema and environment identity before accepting traffic |
| A new image fails readiness | Stop rollout, retain the previous artifact and execute the tested rollback procedure |
| A credential reaches Git or a build log | Revoke/rotate it immediately, assess access, preserve incident evidence and clean history where required |

Tests for a future implementation should cover valid configuration binding, missing required values, invalid URLs, profile selection, secret-file permission/absence, LDAP TLS trust and group mapping, readiness during dependency failure and graceful shutdown. CI tests must use synthetic credentials and mocks/local services; production or live cloud credentials must never be required.

## 13. Trade-offs and selection guidance

- **JNDI:** useful when a managed Java server owns data-source pooling; adds server coupling and environment-specific administration.
- **Vault:** central policy, audit and dynamic secrets; adds a critical runtime dependency and requires HA, auth, renewal and recovery ownership.
- **Platform secret managers:** often integrate naturally with workload identity and cloud IAM; increase platform coupling and still need rotation and outage design.
- **Environment variables:** portable for non-secret settings; secret values can leak through process inspection, diagnostics or crash dumps, so prefer a file/provider mechanism for high-value credentials.
- **Kubernetes Secret:** simple API and broad ecosystem support; base64 is not encryption, and RBAC/etcd controls remain essential.

Choose the fewest configuration mechanisms that satisfy the deployment and security requirements. Keep current behaviour, proposed configuration and validated deployment evidence clearly separate.

## 14. Interview questions with model answers

### Question 1: When would you use JNDI instead of Spring datasource properties?

**Developer answer:** I would use JNDI when the target Java application server owns the JDBC pool and exposes a managed resource. The Spring application would look up the configured local name; the server would own the driver, pool and credential source. For this repository's current Spring Boot deployment model, direct externalized datasource configuration is simpler, and JNDI is not configured.

**Lead answer:** I would choose JNDI only when operational ownership or a managed-server standard justifies the coupling. I would document the target server/version, naming contract, pool ownership, secret integration and migration path, then test the exact deployment runtime. I would not introduce JNDI into containers merely as an abstraction.

### Question 2: How should a banking service obtain and rotate a database password?

**Developer answer:** The process should obtain the credential from Vault or the platform's secret manager using its workload identity, not from Git or a baked image. I would define whether credentials arrive as a mounted file or are fetched by a supported client, configure restrictive access, and verify how the JDBC pool refreshes connections after rotation.

**Lead answer:** I would define least-privilege secret policy, short-lived or dynamic credentials where feasible, audit ownership, rotation/rollback procedures and behaviour when the secret service is unavailable. The release plan must include proof that rotation works without an unsafe fallback and that expired credentials do not cause blind financial retries.

### Question 3: How would you secure a Jenkins-to-Kubernetes deployment?

**Developer answer:** The pipeline should build and test with Java 17, publish an immutable artifact, and deploy that exact digest. Jenkins should use a scoped short-lived identity or credential reference, not a kubeconfig or token committed to Git. The Kubernetes service account should have only the permissions needed for the deployment, and pull-request builds must not access production credentials.

**Lead answer:** I would separate controller, ephemeral build agents and deployment identity; enforce protected branches/environments and human approval; and scope credentials to a namespace and deployment action. I would also define artifact provenance, audit, policy checks, rollback ownership and the incident process for credential exposure.

### Question 4: What belongs in a ConfigMap, a Kubernetes Secret or Vault?

**Developer answer:** A ConfigMap holds non-secret runtime settings. A Kubernetes Secret is a Kubernetes API object for sensitive values, but its base64 encoding alone is not encryption. Vault is a separate secret-management service that can enforce policy, audit access and issue dynamic credentials. I would use a provider integration or mounted secret file according to the platform design and never commit secret values.

**Lead answer:** I would select based on threat model, operational ownership, rotation needs and workload identity. Even with Vault, the cluster still needs least-privilege RBAC, network protections and audit; with Kubernetes Secrets, I would require etcd encryption, restricted access and a rotation plan. The decision and limitations belong in an ADR.

### Question 5: How are LDAP, JNDI and Vault different, and how would you use them safely?

**Developer answer:** LDAP is a protocol and directory service for identity records and groups. JNDI is a Java lookup API that can access resources such as an application-server data source or an LDAP directory. Vault stores and issues secrets. For an LDAP connection I would use LDAPS with certificate validation, a restricted bind identity and escaped search filters; I would obtain its credential from a secret provider and map approved groups to application roles explicitly.

**Lead answer:** I would first decide whether the directory is an appropriate identity source for the specific workforce or customer flow, then define authentication, authorization, deprovisioning, availability and audit boundaries. The design must fail closed during directory outages, constrain group-to-role mappings, protect bind credentials and define cache/revocation behaviour. JNDI and Vault solve different problems and should be introduced only where the selected runtime needs them.

## 15. Official references

- [Spring Boot 3.5 externalized configuration](https://docs.spring.io/spring-boot/3.5/reference/features/external-config.html)
- [Spring Boot 3.5 SQL data sources](https://docs.spring.io/spring-boot/3.5/reference/data/sql.html)
- [Spring Security 6.5 LDAP authentication](https://docs.spring.io/spring-security/reference/6.5/servlet/authentication/passwords/ldap.html)
- [IETF LDAP protocol specification (RFC 4511)](https://datatracker.ietf.org/doc/html/rfc4511)
- [HashiCorp Vault concepts](https://developer.hashicorp.com/vault/docs/concepts)
- [Jenkins Pipeline](https://www.jenkins.io/doc/book/pipeline/)
- [Jenkins credential handling](https://www.jenkins.io/doc/book/using/using-credentials/)
- [GitHub Actions OIDC](https://docs.github.com/actions/deployment/security-hardening-your-deployments/about-security-hardening-with-openid-connect)
- [Docker Compose secrets](https://docs.docker.com/compose/how-tos/use-secrets/)
- [Kubernetes ConfigMaps](https://kubernetes.io/docs/concepts/configuration/configmap/)
- [Kubernetes Secrets](https://kubernetes.io/docs/concepts/configuration/secret/)
- [systemd credentials](https://systemd.io/CREDENTIALS/)
- [AWS Secrets Manager](https://docs.aws.amazon.com/secretsmanager/latest/userguide/intro.html)
- [Azure Key Vault](https://learn.microsoft.com/azure/key-vault/general/overview)

## Completion checklist

- [ ] Explain which settings are public configuration, secrets and workload identity.
- [ ] Compare JNDI-managed resources with Spring Boot external configuration.
- [ ] Trace a secret from an authorized workload identity to the application and through rotation.
- [ ] Describe configuration, access control, readiness and rollback for Git/CI, a Linux server, containers, Kubernetes and a selected cloud target.
- [ ] Verify that no sample or test uses real credentials or customer data.
