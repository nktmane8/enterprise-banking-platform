# Spring Framework and Spring Boot — Interview Questions and Model Answers

Examples target Spring Boot 3.x / Spring Framework 6.x concepts unless stated otherwise. Verify exact defaults against the application's pinned versions; auto-configuration and proxy behaviour are version/configuration-sensitive.

## How do you handle exceptions globally in Spring Boot?

Use `@RestControllerAdvice` with focused `@ExceptionHandler` methods to translate application/domain failures into a stable HTTP error contract. Separate validation errors, expected business rejections, authentication/authorization failures and unexpected infrastructure failures. Return a safe error code, message, correlation/trace ID and field-level validation details where appropriate.

Do not expose SQL, stack traces, internal hostnames, tokens or database identifiers. Preserve the cause in server-side diagnostics, log once at the correct boundary, and avoid duplicate logging at every layer. Use correct HTTP semantics: 400 for malformed input, 401 for unauthenticated, 403 for unauthorized, 404 for missing resource, 409 for state conflict and 5xx for unexpected server failure. A business rejection is not always a 500.


**Further question: Should every exception be converted to HTTP 500?**

No. Map expected domain and validation failures to stable 4xx responses, authentication/authorization failures to 401/403, and unexpected failures to a generic 500 response. Do not expose stack traces, SQL details or secrets to clients; log diagnostic details once with a correlation identifier.



## What is the difference between Spring Framework and Spring Boot?

Spring Framework provides core capabilities such as dependency injection, AOP, transaction management, web MVC and data-access integration. Spring Boot builds on Spring Framework with opinionated defaults, auto-configuration, starter dependencies, externalized configuration, embedded-server support and production-oriented features such as Actuator.

Spring Boot reduces setup and integration work; it does not replace Spring's programming model or remove the need to understand bean lifecycle, proxies, transactions and security. Boot applications can override defaults and use explicit configuration when requirements differ from the auto-configured path.

**Further question: Does Spring Boot eliminate configuration?**

No. It supplies conditional defaults based on the classpath, properties and existing beans. Applications still need explicit configuration for security policy, database settings, secrets, observability, resource limits and business-specific behaviour.

**Further question: Can a Spring Framework application run without Spring Boot?**

Yes. Spring Framework can be configured directly, including in traditional servlet containers or applications with explicit Java/XML configuration. Boot is an optional layer that simplifies application setup and packaging.

## What are Inversion of Control and Dependency Injection?

Inversion of Control means the framework or container manages object creation and lifecycle rather than each class constructing its dependencies directly. Dependency Injection is a common way to provide those dependencies, usually through constructors, setters or fields. In Spring, the ApplicationContext creates and configures beans, resolves their dependencies and applies lifecycle callbacks and post-processors.

Constructor injection makes required dependencies explicit, supports immutable fields and makes unit testing straightforward. Prefer it for mandatory collaborators. Avoid service-locator patterns and field injection when they hide dependencies or make object construction difficult to reason about.

**Further question: Why is constructor injection usually preferred?**

It makes required dependencies visible in the type's constructor, supports final fields and prevents a partially constructed object with missing collaborators. Tests can instantiate the class directly without reflection or a Spring context.

**Further question: Does Dependency Injection automatically make an application loosely coupled?**

No. It moves object construction and wiring to a container, but abstractions and responsibilities still determine coupling. Injecting a concrete class everywhere can preserve strong coupling; design stable interfaces around genuine variation or boundaries.

## What causes circular dependencies in Spring?

A circular dependency occurs when bean A requires B while B requires A, directly or through a chain. Constructor injection exposes the cycle early and normally fails because neither bean can be constructed first. Setter/field injection and early singleton references may allow some cycles depending on configuration, but relying on that behaviour creates fragile lifecycle coupling and may be disallowed by Boot defaults.

Prefer extracting shared logic into a third collaborator, moving orchestration into an application service, or inverting a dependency behind an interface/event. `@Lazy`, `ObjectProvider` or a provider can defer resolution, but should be a deliberate boundary—not a routine way to hide a design problem.


**Further question: Why is constructor injection useful for detecting cycles?**

Constructor injection makes required dependencies explicit and prevents a bean from being fully constructed when its dependency graph is cyclic. Rather than hiding the cycle with lazy injection, identify the shared responsibility and extract a collaborator or invert the dependency through an interface/event.


## Explain the Spring bean lifecycle and @PostConstruct

At a high level, Spring creates the bean instance, populates dependencies, invokes aware callbacks, runs BeanPostProcessor before-initialization callbacks (including common annotation processing), invokes initialization callbacks such as `@PostConstruct` and `InitializingBean`, then runs after-initialization post-processors. Auto-proxy creators can wrap the target with an AOP proxy during post-processing. Destruction callbacks run for managed singleton beans when the context closes; prototype destruction is generally the caller's responsibility.

Do not assume `@PostConstruct` runs after every proxy has been applied. Avoid calling transactional or other proxy-advised methods from initialization callbacks on the same instance. Keep initialization deterministic and fast; use lifecycle-aware runners for application startup work that must occur after context refresh.


**Further question: Is @PostConstruct a good place for long-running startup work?**

Usually not. It can delay application readiness and make failures difficult to manage. Keep initialization bounded; use explicit lifecycle components or application runners for controlled startup tasks, expose readiness only after required initialization, and make retries/timeouts explicit.


## How does @Transactional work internally?

Spring's declarative transaction management is typically implemented with AOP advice around a proxied bean method. The transaction interceptor resolves transaction attributes, asks the configured PlatformTransactionManager/ReactiveTransactionManager to begin, join, suspend or create a transaction, invokes the target, then commits or rolls back according to the outcome and rollback rules.

Important consequences:
- Self-invocation (this.otherTransactionalMethod()) bypasses the proxy in proxy mode.
- Calls must enter through the proxy; private/final methods and proxy type can constrain interception.
- By default, unchecked exceptions and Errors trigger rollback; checked exceptions do not unless configured with rollbackFor.
- A transaction is normally thread-bound for imperative transaction managers. Starting work on a new thread does not automatically propagate it.
- A database transaction does not include Kafka, HTTP or Redis side effects unless an explicit distributed protocol exists.

```java
@Service
class TransferService {
    private final TransferRepository repository;

    TransferService(TransferRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public void recordTransfer(Transfer transfer) {
        repository.save(transfer);
        // Do not call a remote provider while holding this DB transaction.
    }
}
```

Keep transactions short, use explicit boundaries at application-service methods, and handle external effects with an outbox/idempotent workflow rather than assuming one annotation makes a distributed workflow atomic.


**Further question: Why does self-invocation bypass @Transactional, and how would you fix it?**

Spring's default proxy mode intercepts calls entering through the proxy. A method calling another method on this from the same instance does not cross that proxy, so the inner annotation is not applied. Move the transactional operation to another bean, call through an injected proxy where appropriate, or use AspectJ weaving only when its additional complexity is justified.


## REQUIRED versus REQUIRES_NEW; explain isolation

`REQUIRED` joins an existing transaction or creates one if none exists. `REQUIRES_NEW` suspends the current transaction and starts an independent transaction; it can commit even if the outer transaction later rolls back. It may require another database connection while the outer transaction is suspended, so excessive use can exhaust the pool.

Isolation is enforced by the database and determines which concurrent changes a transaction can observe. READ COMMITTED, REPEATABLE READ and SERIALIZABLE differ by database implementation; names alone do not guarantee identical behaviour across vendors. Understand dirty reads, non-repeatable reads, phantom reads and write skew. A higher isolation level may increase locking, retries or serialization failures.

Use optimistic versioning for low-contention updates; use database constraints/conditional updates or pessimistic locks when invariants require serialization. Never assume that reading a balance and later writing a new balance is safe under concurrent requests without an atomic guard.


**Further question: How can REQUIRES_NEW cause connection-pool exhaustion?**

The outer transaction may retain its connection while the inner transaction obtains another. Under concurrency, nested work can consume more connections than the pool can supply and block threads waiting for connections. Keep independent transactions rare, bound concurrency, size pools from measured demand and consider whether an outbox or after-commit workflow is more appropriate.


## Propagation options beyond REQUIRED

- SUPPORTS: join an existing transaction or execute non-transactionally.
- MANDATORY: require an existing transaction.
- REQUIRES_NEW: suspend current and start independent transaction.
- NOT_SUPPORTED: suspend current and execute without a transaction.
- NEVER: reject if a transaction exists.
- NESTED: use a savepoint when supported by the transaction manager/resource.

Select propagation based on business atomicity, not convenience. REQUIRES_NEW is not a general fix for rollback surprises; it can persist partial state that contradicts the outer operation.


**Further question: Which anomalies can remain under READ COMMITTED?**

A transaction can see different committed values on repeated reads, and concurrent predicate-based operations can produce non-repeatable reads or phantoms depending on the database. Isolation semantics are vendor-specific; consult the database's documented implementation and test the actual invariant rather than relying only on the isolation label.


## Servlet Filter versus Spring MVC Interceptor

A Servlet Filter runs in the servlet container chain and can wrap request/response before DispatcherServlet. It is suitable for cross-cutting HTTP concerns such as security-chain processing, correlation IDs, request wrappers and coarse request logging. A HandlerInterceptor runs inside Spring MVC around handler execution and has access to handler metadata; it is useful for MVC-specific concerns.

Spring Security is implemented through a filter chain. Do not replace authentication/authorization with an MVC interceptor because filters also cover non-MVC endpoints and security ordering matters. Avoid logging request bodies or credentials indiscriminately.


**Further question: Which one can inspect requests before Spring MVC handler mapping?**

A servlet Filter runs in the servlet chain before DispatcherServlet handler mapping and can wrap request/response processing. An MVC Interceptor runs within Spring MVC around handler execution and has access to handler metadata. Choose based on the lifecycle and integration point required.


## Singleton and prototype bean scopes

Spring singleton means one instance per bean definition per ApplicationContext, not one instance across all pods. Prototype means a new instance each time the container resolves the bean; injecting a prototype directly into a singleton resolves it once during singleton construction, so the singleton retains that one instance.

To obtain a fresh prototype on demand, inject `ObjectProvider<PrototypeBean>`, `ObjectFactory` or use method injection with `@Lookup`. Prefer stateless singleton services and explicit factories for request/job-scoped mutable objects. Scope does not make a bean thread-safe.


**Further question: When would you use ObjectProvider rather than @Lazy?**

ObjectProvider makes deferred or repeated lookup explicit at the injection point and supports optional/streamed access to beans. @Lazy defers initialization or proxy resolution more broadly. Prefer constructor injection for required dependencies; use deferred lookup only to address a real lifecycle or optional-dependency need, not to hide a circular design.


## How do you create a custom validation annotation?

Define an annotation with runtime retention, appropriate targets, `@Constraint(validatedBy=...)`, and implement `ConstraintValidator<A,T>`. Apply it to request DTOs and trigger validation with `@Valid` / `@Validated`. Keep validators deterministic and side-effect-free: do not make remote calls or query a database for every field validation unless the design explicitly accepts the latency/failure coupling.

For cross-field rules, use a class-level constraint or validate the aggregate in the application/domain layer. Bean validation is input validation, not a replacement for authorization or transactional domain invariants.


**Further question: Where should cross-field validation live?**

Use a class-level constraint when multiple fields jointly define validity, and implement a ConstraintValidator that reports a property path where possible. Keep validation deterministic and side-effect-free; database-dependent business rules belong in the application/domain layer where race conditions can be handled transactionally.


## Spring Boot auto-configuration and conditional beans

Spring Boot auto-configuration contributes beans based on classpath, properties and existing bean definitions. Conditions such as missing-bean, property and class conditions allow applications to override defaults. Auto-configuration is not magic: inspect the condition evaluation report and effective bean graph when a bean is unexpectedly created or missing.

Prefer explicit properties and documented extension points over relying on undocumented internal bean names. Exclude auto-configurations only when you understand which beans and infrastructure you are replacing.


**Further question: How do you debug why an auto-configuration did not apply?**

Inspect the condition evaluation report, application logs and auto-configuration imports for the Spring Boot version in use. Check classpath conditions, property names, bean-presence conditions and ordering. Prefer explicit configuration over relying on undocumented assumptions about auto-configuration order.



## What is the difference between @Component, @Service, @Repository and @Controller?

These annotations register classes as Spring-managed components when component scanning includes their packages. @Component is the generic stereotype; @Service communicates application/service-layer intent; @Repository identifies persistence components and participates in persistence exception translation; @Controller identifies MVC controller components, while @RestController combines controller semantics with response-body handling.

The specialized stereotypes improve readability and allow framework-specific behaviour, but they do not create different bean scopes by themselves. Use constructor injection and keep controllers focused on transport concerns, services on use-case orchestration and repositories on persistence.

**Further question: What is the difference between @Bean and @Component?**

@Component is placed on a class discovered by component scanning. @Bean is placed on a method in a configuration class and explicitly registers the object returned by that method. Use @Bean for third-party classes, factory construction or configuration that cannot be annotated directly.

**Further question: Does @Repository guarantee that every database exception is translated?**

It enables Spring's persistence exception-translation infrastructure when the relevant post-processor and persistence integration are configured. Translation depends on the technology and integration path; verify the actual exception types and do not assume every low-level failure becomes the same data-access exception.

## Spring AOP proxy limitations

Spring AOP commonly uses JDK dynamic proxies for interfaces or CGLIB subclass proxies for classes, depending on configuration. Only calls intercepted through the proxy receive advice. Self-invocation bypasses proxy advice. Final classes/methods can constrain subclass proxying; private methods are not advised by ordinary proxy-based AOP.

When behaviour does not trigger, verify bean registration, proxy type, call path, method visibility, transaction manager and advisor ordering. AspectJ weaving has different capabilities but adds build/runtime complexity.


**Further question: How would you diagnose a bean that exists but is not being proxied?**

Check whether the call crosses the Spring-managed proxy, whether the bean is eligible for proxying, whether the method is interceptable for the chosen proxy strategy, and whether self-invocation or manual construction bypasses the container. Inspect the runtime bean class and enable focused AOP diagnostics rather than assuming the annotation guarantees interception.


## Production considerations

- Configure connection pools from measured concurrency and database capacity; pool size is not a throughput knob by itself.
- Set request, connection and transaction timeouts deliberately.
- Expose health/readiness separately; do not make readiness depend on every optional downstream.
- Use Actuator endpoints with authentication and network restrictions.
- Use structured logs, trace IDs and metrics for transaction duration, pool saturation, error rates and downstream latency.
- Keep secrets outside source and container images; use an external secret store or orchestrator secret integration.
- Test proxy/transaction behaviour with integration tests against the real database engine where semantics matter.


**Further question: How would you coordinate a database write with Kafka publication safely?**

Write the domain change and an outbox record in the same database transaction. A separate publisher sends the event and records delivery progress; consumers use durable idempotency because publication and consumption can be repeated. Do not assume a database transaction and Kafka send are one atomic transaction.

