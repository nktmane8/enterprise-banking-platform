# Academy References and Version Baseline

**Reviewed:** 2026-12-21  
**Repository baseline:** Java 17, Maven, Spring Boot 3.5.9, one Spring Boot modular-monolith application. Java 21 is a CI compatibility build, not the language baseline.

## Verified repository versions

| Component | Verified repository evidence | Version boundary / interpretation |
|---|---|---|
| Java | `banking-platform/pom.xml` sets `java.version=17`; CI matrix builds 17 and 21 | Java 17 is the baseline. Java 21-only APIs/features must be labelled comparison material and separately verified. |
| Spring Boot | `banking-platform/pom.xml` parent is `3.5.9` | Spring Framework, Spring Security, Jackson, Liquibase, Kafka client and Testcontainers versions are dependency-management/BOM controlled unless explicitly overridden. Do not infer their exact resolved versions from the parent version alone. |
| PostgreSQL | PostgreSQL Testcontainers use `postgres:16-alpine` in the transfer, outbox, ledger and reconciliation integration suites | PostgreSQL 16 is the tested database image for these integration tests. No production database is configured. |
| Kafka broker | Kafka integration tests use `apache/kafka-native:3.8.0` | Broker image is pinned to 3.8.0 in the inspected tests. Spring Kafka/client dependency version remains BOM-managed; verify with Maven dependency tree before version-sensitive claims. |
| Maven | CI runs Maven commands directly; no Maven Wrapper version was verified in this audit | Maven runtime version is not repository-pinned. Record `mvn -version` in future reproducibility work. |
| Liquibase | `liquibase-core` is declared without an explicit version in `banking-platform/pom.xml` | Version is managed by the Spring Boot 3.5.9 dependency BOM; do not state a resolved version without `mvn dependency:tree`. |
| Testcontainers | JUnit Jupiter, PostgreSQL and Kafka modules are declared without explicit versions | Versions are BOM-managed; the container image tags above are explicit. |
| Redis, AWS SDK, Azure SDK, React | No corresponding runtime integration was verified in the application module | Curriculum/source links are learning references only. Do not represent these technologies as implemented or operationally validated. |

## Primary technical references

| Family | Primary source | Applicable scope / notes |
|---|---|---|
| Java language and JVM | [Java Language Specification, Java SE 17](https://docs.oracle.com/javase/specs/jls/se17/html/index.html); [Java SE 17 API](https://docs.oracle.com/en/java/javase/17/docs/api/) | Language/API baseline; use versioned Java 17 documentation. |
| JVM tools | [JDK 17 tools](https://docs.oracle.com/en/java/javase/17/docs/specs/man/index.html) | JFR, jcmd, jstack, jmap and JVM diagnostics; verify command availability in the chosen JDK distribution. |
| Spring Boot | [Spring Boot 3.5 Reference](https://docs.spring.io/spring-boot/3.5/reference/index.html) | Use 3.5 documentation for the repository's declared parent version. |
| Spring Framework | [Spring Framework Reference](https://docs.spring.io/spring-framework/reference/) | Proxy, IoC, MVC, JDBC and transaction concepts; confirm exact transitive framework version from Maven before relying on patch-level behaviour. |
| Spring Security | [Spring Security Reference](https://docs.spring.io/spring-security/reference/) | OAuth2 resource server, JWT validation and authorization; distinguish local issuer tests from a trusted external identity provider. |
| PostgreSQL | [PostgreSQL 16 Documentation](https://www.postgresql.org/docs/16/index.html) | ACID, MVCC, WAL, locking, indexes, constraints, isolation and query plans; tests use PostgreSQL 16 container image. |
| Liquibase | [Liquibase Documentation](https://docs.liquibase.com/) | Changelog authoring and migration strategy; exact library version is BOM-managed. |
| Apache Kafka | [Apache Kafka 3.8 Documentation](https://kafka.apache.org/38/documentation/) | Broker semantics; test broker image is 3.8.0. Verify client compatibility through resolved Maven dependencies. |
| Spring for Apache Kafka | [Spring Kafka Reference](https://docs.spring.io/spring-kafka/reference/) | Listener containers, error handlers, DLT publishing and transactions; use the version aligned with the resolved Spring Boot BOM. |
| Testcontainers | [Testcontainers Java Documentation](https://java.testcontainers.org/) | Disposable PostgreSQL/Kafka integration environments; versions are BOM-managed. |
| JUnit 5 | [JUnit 5 User Guide](https://junit.org/junit5/docs/current/user-guide/) | Unit and integration test authoring; resolved version is BOM-managed. |
| Mockito | [Mockito Documentation](https://javadoc.io/doc/org.mockito/mockito-core/latest/org/mockito/Mockito.html) | Test doubles and interaction verification; resolved version is BOM-managed. |
| Redis | [Redis Documentation](https://redis.io/docs/latest/) | Learning scope only; no Redis application integration is verified. Pin the Redis server/client version when a lab is introduced. |
| AWS | [AWS Documentation](https://docs.aws.amazon.com/) | Service-specific references for EC2, ECS/EKS, VPC, IAM, S3, RDS, DynamoDB, SQS/SNS, EventBridge, KMS and observability. No AWS account or SDK integration is implied. |
| Azure | [Microsoft Azure Documentation](https://learn.microsoft.com/azure/) | AKS, ACR, VNet, Entra ID, PostgreSQL, Redis, Blob, Service Bus and Event Hubs learning scope. |
| Docker | [Docker Engine Documentation](https://docs.docker.com/engine/) | Images, containers, networks, volumes and Compose; pin CLI/Engine versions in executable labs. |
| Kubernetes | [Kubernetes Documentation](https://kubernetes.io/docs/home/) | API and workload concepts; state the tested cluster version for any future lab. |
| Helm | [Helm Documentation](https://helm.sh/docs/) | Chart packaging, release, rollback and templating; pin CLI/chart API versions in labs. |
| Terraform | [Terraform Documentation](https://developer.hashicorp.com/terraform/docs) | Infrastructure-as-code concepts; pin Terraform/provider versions in labs. |
| React and TypeScript | [React Documentation](https://react.dev/learn); [TypeScript Handbook](https://www.typescriptlang.org/docs/handbook/intro.html) | Learning scope only; no React frontend package was verified. Pin package versions before adding a frontend. |
| Messaging alternatives | [RabbitMQ Documentation](https://www.rabbitmq.com/docs); [Jakarta Messaging](https://jakarta.ee/specifications/messaging/); [gRPC Documentation](https://grpc.io/docs/); [OASIS WS-Security](https://www.oasis-open.org/standard/ws-security/) | Standards and product references; these brokers/protocols are not implemented merely because they appear in the matrix. |
| Security | [OWASP Top 10](https://owasp.org/www-project-top-ten/); [OWASP API Security Top 10](https://owasp.org/www-project-api-security/); [NIST CSF](https://www.nist.gov/cyberframework) | Record the edition/revision used by each lesson; do not label the learning repo compliant or certified. |
| Observability | [Micrometer](https://docs.micrometer.io/); [OpenTelemetry](https://opentelemetry.io/docs/); [Prometheus](https://prometheus.io/docs/) | Concept references; dependency declarations/health endpoints do not prove metrics, tracing or alerting are operationally configured. |
| Indian banking and payments | [RBI](https://www.rbi.org.in/); [NPCI](https://www.npci.org.in/); [SEBI](https://www.sebi.gov.in/); [IRDAI](https://irdai.gov.in/); [PFRDA](https://www.pfrda.org.in/) | Use current regulator/network circulars and product rules. Record publication/effective date in each domain lesson; do not rely on undated summaries. |
| International financial standards | [BIS Basel Committee](https://www.bis.org/bcbs/); [FATF Recommendations](https://www.fatf-gafi.org/en/topics/fatf-recommendations.html); [PCI SSC](https://www.pcisecuritystandards.org/); [ISO 20022](https://www.iso20022.org/) | Standards and control frameworks; cite the specific edition and distinguish educational coverage from certification. |

## Version governance rules

1. Pin versions in Maven/npm/container/Helm/Terraform manifests before claiming a reproducible lab.
2. For BOM-managed Java dependencies, record the output of `mvn -f banking-platform/pom.xml dependency:tree` (or targeted `-Dincludes`) when exact versions matter.
3. Use versioned official docs for Java 17, Spring Boot 3.5 and PostgreSQL 16. For products without a repository-pinned version, label the source as general/current documentation and record the lab version when selected.
4. Regulatory/payment rules must include source, publication/effective date and jurisdiction.
5. Never infer implementation, deployment or operational validation from a curriculum link or dependency declaration.
