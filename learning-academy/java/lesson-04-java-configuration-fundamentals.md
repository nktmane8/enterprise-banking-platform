# Java 17 Configuration Fundamentals

> **Track:** Java 17 / Application configuration
>
> **Safety:** The examples use synthetic names and illustrative values only. Never put credentials, customer PII or live endpoints in source code or lesson examples.

## 1. Learning outcomes

After this lesson, you should be able to:

- Distinguish classpath resources, environment variables and JVM system properties.
- Read each configuration source explicitly in Java 17.
- Define and enforce an application-specific precedence policy.
- Validate configuration at startup and fail safely.
- Explain JNDI as a Java naming API and LDAP as a directory protocol.
- Avoid logging or committing secrets.
- Explain why Spring Boot external configuration is a later lesson, after plain Java fundamentals.

Java itself does not provide one universal precedence rule for application configuration. A library or framework may provide a policy, but the application must document and test the policy it chooses.

## 2. Synthetic banking scenario

Consider a synthetic transfer eligibility service. It reads:

| Key | Example non-secret value | Source |
|---|---|---|
| `banking.environment` | `test` | System property or validated environment variable |
| `banking.max-transfer` | `10000` | Application configuration |
| `banking.currency.default` | `USD` | Classpath resource or environment override |
| `banking.feature.customer-notices` | `true` | Application configuration |

Do not include a database password, API key, private key or LDAP bind password in any source below. Secret material belongs in an approved secret provider and should be obtained through a runtime-specific integration.

## 3. Classpath resources

A classpath resource is a file made available to Java through the class loader. Typical location:

```text
src/main/resources/application.properties
```

Java may read it with:

```java
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class BankingResourceConfig {
    private BankingResourceConfig() {}

    public static Properties load() throws IOException {
        try (InputStream input = BankingResourceConfig.class
                .getResourceAsStream("/application.properties")) {
            if (input == null) {
                throw new IOException("Missing classpath resource /application.properties");
            }

            Properties properties = new Properties();
            properties.load(input);
            return properties;
        }
    }
}
```

Classpath resources are useful for packaged defaults and immutable fallback values. They are not a secure secret store.

Important details:

- `/application.properties` is an absolute classpath name.
- `application.properties` is resolved relative to the package of the calling class.
- A fat JAR or application server may expose resources differently.
- Values can be overridden or excluded if packaging and build filtering are incorrect.
- Maven resource filtering can accidentally expose sensitive build values. The lesson repository does not use such filtering.

### Safe packaged defaults

```properties
# src/main/resources/application.properties
banking.environment=test
banking.currency.default=USD
banking.max-transfer=10000
banking.feature.customer-notices=false
```

Keep environment-specific endpoints and secrets outside the artifact. A safe default may also be deliberately disabled:

```properties
banking.feature.customer-notices=false
```

Do not use a permissive default merely to keep startup successful. For example, a missing TLS setting should cause startup failure rather than silently disabling certificate verification.

## 4. Environment variables

An environment variable is supplied by the operating system or container runtime. Java reads it through:

```java
String value = System.getenv("BANKING_MAX_TRANSFER");
```

Reading with `System.getenv(name)` returns `null` for an unset variable. It normally does not throw for a missing variable.

Environment variables are useful for deployment-specific values and platform-injected identities. They are not automatically encrypted. Process inspection, logs and shell history can expose them, so:

- pass only the variables needed by a process;
- do not print secret values;
- prefer an approved secret provider or workload identity;
- scope deployment permissions to the service.

### Naming convention

This lesson uses an environment variable when deployment-specific state must differ:

```text
BANKING_ENVIRONMENT=test
BANKING_CURRENCY_DEFAULT=USD
BANKING_MAX_TRANSFER=10000
```

Java does not require dots or uppercase names. Select and document a mapping from application keys to environment names. Do not dynamically turn arbitrary input into environment-variable names.

## 5. JVM system properties

A JVM system property is Java runtime configuration attached to the process. It is commonly supplied with `-D`:

```shell
java -Dbanking.max-transfer=10000 -jar banking-service.jar
```

In Java:

```java
String value = System.getProperty("banking.max-transfer");
```

Key differences:

| Concern | Environment variable | JVM system property |
|---|---|---|
| Scope | Process environment | Java process/JVM properties |
| Typical use | Container or OS deployment | JVM and application override |
| Visibility | Process environment | JVM option and management interfaces, depending on access |
| Syntax | Conventionally uppercase with underscores | Conventionally dotted application keys |
| Startup | Set before process start | Often set with `-D` before process start |

System properties can contain secrets, but command-line arguments may be visible to process inspection. Avoid passing passwords on the command line. A secret provider is safer.

At runtime, code may change some system properties. That means process-local mutability may surprise tests or concurrent components:

```java
System.setProperty("banking.environment", "test");
```

An application should normally treat configuration as immutable after startup. Centralize reads, copy values into typed configuration objects and reject later mutation where practical.

## 6. System properties and environment variables are not the same precedence

Java 17 does not automatically merge classpath properties, environment variables and system properties. The application must decide.

For a synthetic banking service, an explicit policy could be:

1. Start with packaged classpath defaults.
2. Override with environment variables.
3. Override with JVM system properties.
4. Validate the final typed values.

This policy should be written down because it is easy to accidentally resolve precedence differently across modules.

| `banking.max-transfer` | `BANKING_MAX_TRANSFER` | `-Dbanking.max-transfer` | Result |
|---|---|---:|---:|
| 10000 | absent | absent | 10000 |
| 10000 | 25000 | absent | 25000 |
| 10000 | 25000 | 50000 | 50000 |

Precedence is not guaranteed by Java. It is chosen by this application's loader and is testable.

## 7. Small configuration loader

The following example deliberately has no framework dependency. It combines properties and explicit typed validation.

~~~java
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class BankingConfiguration {
    private final String environment;
    private final String defaultCurrency;
    private final long maxTransferMinorUnits;
    private final boolean customerNoticesEnabled;

    private BankingConfiguration(
            String environment,
            String defaultCurrency,
            long maxTransferMinorUnits,
            boolean customerNoticesEnabled) {
        this.environment = environment;
        this.defaultCurrency = defaultCurrency;
        this.maxTransferMinorUnits = maxTransferMinorUnits;
        this.customerNoticesEnabled = customerNoticesEnabled;
    }

    public static BankingConfiguration load() {
        Properties defaults = loadDefaults();

        String environment = resolve(
                "banking.environment",
                "BANKING_ENVIRONMENT",
                defaults);
        String defaultCurrency = resolve(
                "banking.currency.default",
                "BANKING_CURRENCY_DEFAULT",
                defaults);
        long maxTransferMinorUnits = parsePositiveLong(resolve(
                "banking.max-transfer",
                "BANKING_MAX_TRANSFER",
                defaults),
                "banking.max-transfer");
        boolean customerNotices = parseBoolean(resolve(
                "banking.feature.customer-notices",
                "BANKING_FEATURE_CUSTOMER_NOTICES",
                defaults),
                "banking.feature.customer-notices");

        if (!environment.matches("local|test|staging|production")) {
            throw new IllegalStateException(
                    "Invalid banking.environment: " + environment);
        }
        if (!defaultCurrency.matches("USD|EUR|GBP")) {
            throw new IllegalStateException(
                    "Invalid banking.currency.default: " + defaultCurrency);
        }

        return new BankingConfiguration(
                environment,
                defaultCurrency,
                maxTransferMinorUnits,
                customerNotices);
    }

    private static Properties loadDefaults() {
        try (InputStream input = BankingConfiguration.class
                .getResourceAsStream("/application.properties")) {
            if (input == null) {
                throw new IllegalStateException(
                        "Missing classpath resource /application.properties");
            }
            Properties properties = new Properties();
            properties.load(input);
            return properties;
        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Could not load /application.properties", exception);
        }
    }

    private static String resolve(
            String propertyName,
            String environmentName,
            Properties defaults) {
        String systemValue = System.getProperty(propertyName);
        if (systemValue != null) {
            return systemValue.trim();
        }

        String environmentValue = System.getenv(environmentName);
        if (environmentValue != null) {
            return environmentValue.trim();
        }

        String defaultValue = defaults.getProperty(propertyName);
        if (defaultValue == null) {
            throw new IllegalStateException(
                    "Missing required configuration: " + propertyName);
        }
        return defaultValue.trim();
    }

    private static long parsePositiveLong(String value, String name) {
        try {
            long parsed = Long.parseLong(value);
            if (parsed <= 0) {
                throw new IllegalArgumentException("must be positive");
            }
            return parsed;
        } catch (RuntimeException exception) {
            throw new IllegalStateException(
                    "Invalid configuration " + name + ": " + value,
                    exception);
        }
    }

    private static boolean parseBoolean(String value, String name) {
        if ("true".equalsIgnoreCase(value) || "false".equalsIgnoreCase(value)) {
            return Boolean.parseBoolean(value);
        }
        throw new IllegalStateException(
                "Invalid configuration " + name + ": " + value);
    }
}
~~~

This method deliberately:

- selects precedence once;
- trims values;
- rejects missing or invalid values;
- creates typed values;
- avoids exposing raw properties throughout the application.

It does not demonstrate a secret provider, JNDI, LDAP or Spring validation. Those integrations are separate lessons.

## 8. Safe configuration handling

### Validate early

Validate required keys and typed values during startup. Fail closed when a required setting is missing or unsafe.

Examples:

- A negative maximum transfer is invalid.
- An unknown environment name is invalid.
- An unknown currency is invalid unless the application supports it.
- A value containing whitespace should not silently become a valid lookup key.
- A production environment must not use test-only endpoints or permissive feature flags.

### Preserve type safety

Do not pass raw strings into financial calculations. Convert bounded integers, decimals and enums once. Use `BigDecimal` for decimal financial values and keep currency explicit. This configuration lesson does not implement money arithmetic; the earlier Money and Currency lesson covers that topic.

### Keep configuration immutable

Expose getters or a record to the rest of the application:

```java
public record BankingSettings(
        String environment,
        String defaultCurrency,
        long maxTransferMinorUnits,
        boolean customerNoticesEnabled) {}
```

In this example, a record prevents further configuration fields from being reassigned. It does not prevent mutable objects inside the record, so keep this configuration record primitive or otherwise immutable.

### Protect secrets

Never log `System.getenv()` or the full `Properties` object. Never add secrets to unit-test source. Use synthetic placeholders such as `example-not-a-secret` only to test malformed input.

If a secret reaches application configuration, restrict:

- who can read the deployment value;
- who can read process memory and diagnostics;
- which logs and exception messages include configuration names;
- how the secret is redacted and rotated.

An error should identify the configuration key and safe validation context, not the secret value:

```text
Invalid configuration banking.max-transfer: expected a positive integer
```

Do not output:

```text
Invalid configuration BANKING_API_KEY: abc123...
```

### Do not reload unsafely

Hot reload can create split-brain behavior: one component uses the old value and another uses the new value. If runtime reload is required, define:

- the reload trigger;
- snapshot or atomic replacement;
- validation before activation;
- audit logging;
- rollback;
- component compatibility.

For banking transfer limits, a partial update could incorrectly allow or reject transfers.

## 9. JNDI and LDAP are different

### JNDI

**JNDI** means Java Naming and Directory Interface. It is a Java API for looking up named objects, usually provided by a Java runtime or application server.

Examples of JNDI lookups include:

- JDBC connection pools;
- JMS or messaging connection factories;
- environment entries;
- server-managed resources.

JNDI is not itself LDAP, not a security framework and not a secret store. A JNDI context may be backed by LDAP, DNS or a server's local naming service.

A lookup name should be fixed and reviewed, for example:

```java
// Illustrative; no JNDI integration is configured in this repository.
Object resource = initialContext.lookup(
        "java:comp/env/jdbc/BankingDataSource");
```

Do not build lookup names from customer input or log remote JNDI URLs.

### LDAP

**LDAP** means Lightweight Directory Access Protocol. It is a protocol used to query or update a directory, often for workforce identities and group membership.

LDAP is used for directory operations. JNDI can act as a Java API for some LDAP operations, but an application can also use a dedicated LDAP client library or a framework integration.

The relationship is:

```text
Application
  -> Java JNDI API
  -> LDAP provider implementation
  -> LDAP directory protocol
  -> directory server
```

JNDI without LDAP is possible for a local application-server data source. LDAP without JNDI is also possible. These statements do not imply a dependency.

Directory configuration later might include a service endpoint and search base. Authentication credentials and bind secrets must come from an approved secret provider. LDAP over TLS and certificate hostname validation are essential. Test environment:

```text
ldaps://directory.example.invalid:636
```

The `.invalid` domain is deliberately non-routable and demonstrates that no live directory is used.

## 10. Failure considerations

| Failure | Risk | Safe response |
|---|---|---|
| Missing required property | Service starts with an invalid or unintended mode | Fail startup with a key-specific error |
| Wrong number format | Silent rounding or service-level `NumberFormatException` | Validate at the boundary and reject startup |
| Unknown environment | Test defaults reach production | Use an explicit allowlist |
| Conflicting sources | Module behavior differs | One resolver and one precedence test suite |
| Secret committed to classpath resource | Credential disclosure and repository history exposure | Remove, rotate, inspect history and use secret scanning |
| Secret passed through `-D` | Process command-line exposure | Use a workload identity or secret provider |
| Configuration reload | Partial view of settings | Atomic immutable snapshot and audit |
| LDAP outage | Workforce authentication unavailable | Fail closed or use an approved, auditable emergency procedure |
| JNDI lookup failure | Data-source or service unavailable | Fail startup/readiness or return a safe dependency error |

Security and availability decisions must not be hidden in a generic catch block. Configuration failures should be observable and actionable.

## 11. Exercises

### Exercise 1: Resource and precedence

Create a synthetic `application.properties` containing:

```properties
banking.environment=test
banking.currency.default=USD
banking.max-transfer=10000
```

Add unit tests that prove:

- missing environment variable and property use the classpath value;
- environment variable overrides classpath;
- JVM system property overrides environment variable;
- no source returns a value that bypasses validation.

Do not use a real currency service or customer data.

### Exercise 2: Typed validation

Reject:

- a negative transfer limit;
- zero;
- non-integer text;
- whitespace-only values;
- unsupported environment names;
- unsupported currencies.

Use an exact expected `IllegalStateException` or application-specific startup exception. Tests should not compare secret values.

### Exercise 3: Configuration snapshot

Create an immutable configuration object and confirm that:

- all resolved values are read once at startup;
- changing `System.getenv()` is not possible from Java;
- changing a system property after load does not change the snapshot;
- multiple application components receive the same snapshot.

### Exercise 4: Secret-handling review

Review a sample configuration diff and identify any:

- passwords;
- API keys;
- private key material;
- credential-bearing URLs;
- customer PII;
- verbose log statements.

Correct the example by removing the secret or replacing it with an identity/secret-provider description.

### Exercise 5: JNDI versus LDAP

For each statement, mark JNDI, LDAP, both or neither:

1. Java lookup API used to retrieve a named server resource.
2. Directory protocol using distinguished names and directory operations.
3. A JDBC connection pool configured by an application server.
4. A directory used for workforce group membership.
5. A secret manager.

### Exercise 6: Failure design

Write a table for a missing maximum-transfer setting and a malformed environment setting. Include startup behaviour, log fields, readiness result and rollback.

## 12. Developer model answers

### Exercise 1

The Developer should implement one resolver in the application, not depend on implicit library precedence. A JUnit test can set or clear the system property and uses environment variables that cannot be created inside a normal Java test. Therefore, isolate environment-variable resolution behind a small interface or inject an environment provider; test that provider separately.

For testability:

```java
@FunctionalInterface
interface EnvironmentLookup {
    String get(String name);
}
```

Resolve:

```java
String systemValue = System.getProperty(propertyName);
String environmentValue = environmentLookup.get(environmentName);
String packagedValue = packagedProperties.getProperty(propertyName);
```

The test proves the same precedence in a controlled way. It should not mutate `System.getenv()`, which Java does not support through the public API.

### Exercise 2

The Developer validates raw values once and converts them to domain types:

- use a positive `long` for minor units;
- reject a value that `Long.parseLong` cannot represent;
- normalize only a controlled allowlist;
- reject unknown values instead of defaulting to USD or production behavior.

The configuration key may appear in the exception, but never the raw secret value or entire properties object.

### Exercise 3

The Developer creates configuration once during startup, validates it and passes one immutable snapshot to components. Later system-property changes do not affect it. Components must not call `System.getProperty` independently, because that recreates precedence and can make runtime behavior inconsistent.

### Exercise 4

The Developer:

- removes the secret from source and build files;
- identifies and rotates exposed credentials;
- replaces it with an environment name or workload-identity reference;
- uses secret scanning and a log review;
- does not claim that deleting a committed file removes it from Git history.

### Exercise 5

1. JNDI
2. LDAP
3. JNDI
4. LDAP
5. Neither

The examples are intentionally distinct. JNDI may access a directory implementation, but JNDI itself is not an LDAP directory.

### Exercise 6

For a missing maximum-transfer setting:

- startup: fail;
- log: key name, environment name, component and remediation category;
- readiness: unhealthy/unstarted;
- rollback: restore the known-good configuration through release tooling.

For a malformed environment setting:

- startup: fail;
- log: allowed values or validation rule, not secret data;
- readiness: unhealthy/unstarted;
- rollback: correct the environment override or redeploy the reviewed artifact.

## 13. Lead model answers

### Architecture decision

A Lead should require a documented application configuration contract. It should identify:

- authoritative sources;
- exact precedence;
- required keys;
- allowed values;
- secret ownership;
- startup failure behavior;
- reload behavior;
- audit and diagnostics;
- environment promotion policy.

For example:

```text
Classpath packaged defaults
  -> process environment
  -> JVM system properties
  -> typed startup validation
  -> immutable application snapshot
```

The Lead should reject claims that `application.properties`, environment variables and system properties have built-in universal precedence. Libraries can define convenience behavior, but the system contract must be explicit.

### Security decision

Classpath resources are appropriate for non-secret defaults. Environment variables are appropriate for deployment configuration, but secrets require an approved secret provider or workload identity. The Lead should require:

- least-privilege access;
- no secrets in source or build artifacts;
- redacted logs;
- rotation and revocation procedures;
- startup failure for missing production secrets;
- evidence of accidental-secret response.

### JNDI decision

A Lead should approve JNDI only for a real managed-server requirement or existing application-server resource model. The application should use a fixed, reviewed resource name and avoid remote lookup. If the platform can provide configuration and a data-source pool directly, JNDI may be unnecessary.

### LDAP decision

LDAP belongs to an identity integration design, not the Java configuration fundamentals lesson. Before using it, define:

- the identity owner;
- LDAPS and certificate trust;
- bind identity and secret lifecycle;
- read-only directory permissions;
- search scopes;
- user/filter escaping;
- group-to-role mapping;
- authorization review;
- outage and revocation behavior.

LDAP directory membership alone does not define bank authorization.

### Microservices boundary

Do not split the modular monolith merely because configuration has more sources or because JNDI/LDAP is discussed. First understand the current module boundaries and bounded contexts. A future service split requires measurable scaling, ownership or isolation needs and an ADR that records service boundaries, API/event contracts, data ownership, distributed transactions, resilience and operations.

## 14. Sequencing: what comes next

This is the Java 17 configuration fundamentals lesson. It is intentionally framework-free.

The next lesson is **Spring Boot external configuration, profiles and validation**. It should cover:

- Spring's external configuration sources;
- property binding;
- profiles;
- `@ConfigurationProperties`;
- Bean Validation;
- startup validation;
- testing configuration behavior.

Spring Boot is not configured or implemented by this Java-only lesson.

Microservices architecture follows only after the relevant Spring and domain foundations. It will begin with the current modular monolith, then examine bounded contexts and service boundaries. It will not split services unless measurable needs justify it and an ADR records the decision.

## 15. Senior interview follow-ups

1. How can the application prove its configuration precedence?
2. Why is `System.getProperty` not a complete configuration model?
3. What should be done when required configuration is missing?
4. Why can an environment variable be a security exposure?
5. How should a configuration snapshot be made immutable?
6. What is the difference between JNDI and LDAP?
7. Why might JNDI be unnecessary in a container deployment?
8. Why does LDAP group membership require application authorization validation?
9. How can configuration reload create inconsistent banking behavior?
10. Why must configuration validation not reveal secret values?

**Lesson outcome:** explain Java 17 classpath, environment and system-property configuration, define and test precedence, handle failures safely, keep secrets out of source and distinguish JNDI naming from the LDAP protocol.

### Suggested answers

1. Define precedence in application code and test conflicting values from every supported source. Java provides APIs for sources such as resources, environment and system properties, but no universal merge order.
2. A system property is only one process-level source; it does not load classpath resources, environment variables, secrets or validate application-specific requirements.
3. Fail startup before serving requests with the missing key and expected format, but never include the secret value. For optional settings, apply a documented and safe default.
4. Environment values may be exposed through process inspection, diagnostics, crash reports or inherited child processes. Restrict access, avoid dumping the environment and use an approved secret-delivery mechanism.
5. Parse and validate sources once into an immutable typed snapshot (for example a record and defensive copies). If reload is required, publish a complete validated snapshot atomically rather than mutating shared fields individually.
6. JNDI is a Java naming and directory lookup API; LDAP is a directory access protocol. A JNDI provider may use LDAP, but neither term means the other.
7. A container can use explicit external configuration and workload-provided bindings without a naming service. Keep JNDI only when an actual runtime resource or integration requires it.
8. Directory membership is identity/group data, not automatic application entitlement. Map trusted groups to narrowly scoped roles and enforce authorization for each operation and tenant context.
9. A partial reload can let concurrent requests use mixed policy values. Validate a complete versioned snapshot, switch it atomically, and define whether business operations pin a configuration version or require a controlled restart.
10. Error messages, stack traces and startup logs can be widely retained. Report the key and validation category, redact values, and prevent exception messages from echoing secrets.

**Lesson outcome:** explain Java 17 classpath, environment and system-property configuration, define and test precedence, handle failures safely, keep secrets out of source and distinguish JNDI naming from the LDAP protocol.
