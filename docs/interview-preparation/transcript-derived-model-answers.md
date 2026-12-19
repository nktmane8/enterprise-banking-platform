# Transcript-Derived Interview Questions — Model Answer Companion

This companion provides an answer for every numbered transcript-derived question in Sections 1 and 2 of `interview-master.md`. The original question wording and interview provenance remain in that master file. Answers here are reusable technical guidance, not claims about a candidate's personal experience. Replace examples with only verified experience.

For deeper mechanisms and follow-ups, use the linked topic-wise guide. All examples and data are synthetic.

## Section A — Background, Java and core language (Questions 1–12)

### 1. Can you introduce yourself, covering backend experience and key technologies?

**Model answer structure:** “I am a backend engineer focused on building and maintaining Java-based enterprise services. My core strengths are Java, Spring Boot, REST APIs, data persistence and distributed integration. I have worked across the software lifecycle—from design and implementation through production support, performance/security fixes and mentoring. I am now targeting roles where I can contribute hands-on to service design, reliability and technical direction.”

Keep it truthful and concise. Select one or two measurable examples that demonstrate scope, ownership and outcome. Avoid listing every technology or making unsupported claims about architecture ownership.

### 2. How would you explain a project's architecture?

Start with the business capability and users, then explain the system boundary and deployment style (monolith, modular monolith or microservices). Walk through one request/event from entry point to service, persistence and downstream integration. Identify data ownership, API/event contracts, authentication, transaction boundaries, failure handling and observability. Close with one design trade-off and one improvement you would make.

Do not draw boxes without explaining runtime flow. Distinguish what you personally implemented from what the wider team or platform provided. See [Project Discussion Preparation](../../learning-academy/interview-preparation/project-discussion-guide.md).

### 3. What is your experience with frontend technologies such as React, HTML, CSS and JavaScript?

Give an accurate level for each technology: production ownership, contribution, maintenance or conceptual familiarity. Explain a concrete task you performed, such as consuming a REST API, handling form state, validation or debugging a UI integration. If backend is your strength, say so directly rather than overstating frontend depth. For React, be prepared to explain components, props/state, hooks, controlled forms, effects and API error/loading states.

### 4. What cloud environments have you worked with: AWS, Azure or on-premises?

Separate hands-on production experience from training or lab exposure. Describe the services actually used, deployment model, identity/network controls, secrets, logging/monitoring, scaling and operational responsibility. If cloud experience is limited, say: “My strongest experience is in application/backend engineering and on-prem or managed environments; I have been building practical AWS knowledge and understand the architecture concepts, but I would not claim production ownership of services I have not operated.”

### 5. Abstract class versus interface?

An interface defines a capability contract and supports multiple inheritance of type. An abstract class can also hold instance state, constructors and shared protected implementation, but a class can extend only one class. Use interfaces for replaceable behaviours and abstract classes for shared state/invariants. Java interfaces can have default/static methods (Java 8) and private helpers (Java 9). See [Java Core](../../learning-academy/interview-preparation/topics/01-java-core-oop.md).

### 6. Can an abstract class have a constructor?

Yes. Its constructor runs as part of constructing a concrete subclass and initializes base state. Avoid calling overridable methods from constructors because dynamic dispatch can execute subclass code before subclass initialization has completed.

### 7. Why were default and static methods added to interfaces? Do they make interfaces 100% abstract?

Default methods allow interfaces to evolve while retaining compatibility with existing implementations; they are inherited instance methods and can be overridden. Static methods belong to the interface and are called through its name, not inherited as instance methods. Java interfaces are therefore not limited to abstract methods. Private interface methods can share helper logic.

### 8. Which pattern adds behaviour without modifying existing classes: Factory or Strategy?

Strategy encapsulates interchangeable algorithms behind one contract; Factory centralizes object creation/selection. They are complementary, not competing. Use a strategy per behaviour (for example, payment-channel fee calculation) and a factory/registry to select it. Prefer polymorphism over repeated conditionals when behaviours vary independently.

### 9. How do you create an immutable class with mutable fields such as Date or List?

Use private final fields, constructor validation, no setters and no unsafe subclassing. Defensively copy mutable inputs and outputs. Prefer immutable types such as Instant and immutable collection snapshots; remember List.copyOf is shallow if its elements are mutable. Records are shallowly immutable too.

### 10. Why use char[] rather than String for passwords?

A String cannot be explicitly overwritten; a char[] can be cleared after use, reducing the exposure window. This is not guaranteed secure erasure because copies/buffers/heap dumps may remain. Avoid converting secrets to String, logging them or retaining them; use credential APIs and secure password hashing on the server.

### 11. Explain Java 17 Records and Sealed Classes.

Records are concise data carriers with generated accessors, equals, hashCode and toString; their component references are final but referenced mutable objects can still change. Sealed classes/interfaces restrict direct subtypes using permits; each permitted subtype must be final, sealed or non-sealed. Both are final Java 17 features.

### 12. What are the rules for sealed classes and permitted subclasses?

The permitted direct subtype must be declared in the permits clause (or inferred in permitted same-file cases), satisfy the same module/package restrictions, and declare final, sealed or non-sealed. A sealed subtype continues restricting its own children; final closes the branch; non-sealed reopens it.

## Section B — Collections, concurrency and Streams (Questions 13–24)

### 13. Compare HashMap, LinkedHashMap and TreeMap, including ordering and null handling.

HashMap is hash-table based, has no order guarantee, permits one null key and expected O(1) operations. LinkedHashMap maintains insertion or access order with near O(1) operations and extra linked-list memory. TreeMap is a red-black tree with sorted keys and O(log n) operations; natural ordering does not accept null keys. A custom comparator may define a null policy. See [Collections](../../learning-academy/interview-preparation/topics/02-collections-framework.md).

### 14. What structures back TreeMap and ConcurrentHashMap?

TreeMap uses a red-black tree. Modern ConcurrentHashMap uses a bucket table, CAS for some insertions, bin-level synchronization under contention, tree bins for heavy collisions and cooperative resizing. It is not the old fixed-segment implementation. Its iterators are weakly consistent.

### 15. synchronized versus ReentrantLock?

Both provide mutual exclusion and visibility. synchronized is automatically released at block exit and supports monitor wait/notify. ReentrantLock adds timed/interruptible acquisition, optional fairness and multiple Conditions, but unlock must be in finally. Prefer synchronized unless advanced lock capabilities are required.

### 16. How can you safely increment a shared counter without synchronized?

Use AtomicInteger/AtomicLong incrementAndGet for an exact atomic increment. LongAdder can improve throughput under high contention by spreading updates across cells, but sum() is not an atomic snapshot during concurrent updates. Volatile int plus count++ is not safe because increment is a compound read-modify-write.

### 17. volatile versus AtomicInteger: visibility and atomicity?

Volatile provides visibility and ordering for reads/writes to the same variable, but not compound atomicity. AtomicInteger provides atomic operations such as compare-and-set and incrementAndGet. Use volatile for a state flag; atomics for single-variable transitions; locks/transactions for multi-field invariants.

### 18. How does ConcurrentHashMap handle concurrent reads and writes?

Reads are generally non-blocking; insertion into an empty bin can use CAS; updates to occupied bins coordinate at the bin level. Tree bins improve collision handling and resize can be cooperative. Compound operations should use compute/merge/putIfAbsent. Thread-safe map operations do not make multi-key or database invariants atomic.

### 19. How do you implement a thread-safe Singleton?

The initialization-on-demand holder idiom relies on JVM class initialization guarantees. Double-checked locking requires a volatile instance field and a second check inside synchronization. An enum singleton is robust against ordinary Java serialization creating a second instance. Singleton scope does not make mutable fields thread-safe.

### 20. What happens to a Singleton during serialization? What does transient do?

Default deserialization can create a second instance; readResolve can return the canonical instance. Enum singletons are serialization-safe by specification. transient excludes a field from default serialization; it does not encrypt or securely erase the value.

### 21. Intermediate versus terminal Stream operations; stateful versus stateless?

Intermediate operations (map/filter) are lazy and return another stream. Terminal operations (collect/count/reduce) trigger traversal; a stream is single-use. Stateless stages process each element independently; stateful stages such as sorted/distinct may buffer or require global knowledge. See [Streams](../../learning-academy/interview-preparation/topics/04-java-streams-functional.md).

### 22. Group employees by department, sort salary descending and calculate average salary.

Use groupingBy(Employee::department). For each group, sort with Comparator.comparing(Employee::salary).reversed(). For financial salary values, aggregate BigDecimal sum and count and divide using an explicit scale and RoundingMode; averagingDouble can introduce binary floating-point rounding. Sorting each group costs O(n log n) in the worst case.

### 23. Count frequency of each item using Streams.

Use groupingBy(Function.identity(), counting()) to produce Map<T,Long>. Expected time is O(n) with a hash-based map and additional space O(k) for k distinct values. Use a map supplier when ordering is required and define null handling explicitly.

### 24. groupingBy versus partitioningBy?

groupingBy classifies into arbitrary keys and any number of groups. partitioningBy uses a Predicate and creates true/false buckets. Both support downstream collectors such as counting, mapping and averaging.

## Section C — Spring, persistence and SQL (Questions 25–34)

### 25. Checked versus unchecked exceptions; how do you handle them globally?

Checked exceptions must be caught or declared; unchecked exceptions extend RuntimeException and do not impose compile-time handling. Choose based on whether callers can reasonably recover, not style alone. Use @RestControllerAdvice/@ExceptionHandler for stable HTTP error mapping; preserve causes in server logs and never expose SQL/stack traces to clients. See [Spring](../../learning-academy/interview-preparation/topics/05-spring-framework-boot.md).

### 26. What causes circular dependencies in Spring Boot?

Beans depend on each other directly or through a chain. Constructor injection exposes the cycle because neither object can be created first. Extract a third collaborator, move orchestration to an application service, or invert dependencies through an interface/event. @Lazy/ObjectProvider can defer resolution but should not conceal poor boundaries.

### 27. Where should @Lazy be placed to resolve a circular dependency?

It can be applied at the injection point or bean definition to defer resolution, depending on the dependency. It is a tactical workaround, not the preferred fix. Verify the resulting lifecycle and proxy behaviour; refactor the dependency graph when possible.

### 28. Explain the Spring bean lifecycle and when @PostConstruct runs.

Spring instantiates, populates dependencies, invokes aware callbacks and before-initialization post-processors, runs @PostConstruct/initialization callbacks, then after-initialization post-processors (which may wrap the bean in a proxy). Avoid assuming proxy advice is active inside the target's own @PostConstruct method.

### 29. How does @Transactional work under the hood?

In proxy mode, transaction advice intercepts calls entering the Spring proxy, obtains/joins a transaction through the transaction manager, invokes the target and commits/rolls back according to rollback rules. Self-invocation bypasses the proxy. By default, unchecked exceptions and Errors trigger rollback; checked exceptions do not unless configured. See the Spring guide.

### 30. REQUIRED versus REQUIRES_NEW and transaction isolation?

REQUIRED joins an existing transaction or creates one. REQUIRES_NEW suspends the outer transaction and starts an independent one, which can commit even if the outer rolls back and may consume another connection. Isolation controls visibility of concurrent changes; exact anomalies vary by database. Use short transactions and explicit concurrency protection for balance/inventory invariants.

### 31. Servlet Filter versus Spring MVC Interceptor?

Filter runs in the servlet container chain, including before DispatcherServlet; it is appropriate for security and request/response wrapping. HandlerInterceptor runs inside Spring MVC and has handler metadata. Spring Security uses a filter chain; do not replace authentication/authorization with an MVC interceptor.

### 32. How do you create a custom annotation and validator?

Define an annotation with @Target, @Retention(RUNTIME) and @Constraint(validatedBy=...). Implement ConstraintValidator<A,T>, apply @Valid/@Validated at the boundary and return structured validation errors. Keep validation deterministic and side-effect free; business invariants still belong in domain/application logic.

### 33. How do you map composite keys in JPA/Hibernate?

Use @EmbeddedId with @Embeddable or @IdClass. The key class must implement stable equals/hashCode using all components and meet persistence requirements. @MapsId maps relationships sharing key components. Align database constraints and indexes with the actual key.

### 34. How do you identify and optimize slow SQL?

Capture exact SQL, parameters safely, latency and row counts. Inspect the actual execution plan, estimates, scans, joins, sorts, waits and index selectivity. Check N+1, excessive columns, unbounded pagination, connection-pool waits and lock contention. Measure before/after with representative data; indexes improve some reads but increase write and storage costs. See [Persistence](../../learning-academy/interview-preparation/topics/06-jpa-hibernate-sql.md).

## Section D — Microservices and distributed systems (Questions 35–43)

### 35. REST/gRPC versus Kafka/RabbitMQ for service integration?

REST/gRPC are synchronous request/response choices when the caller needs an immediate result. Kafka is a retained partitioned log suited to replay and event streams; RabbitMQ provides broker routing and queue/work semantics. Messaging decouples timing but introduces eventual consistency, duplicate handling and operational complexity. Choose by latency, ordering, replay, routing and delivery requirements.

### 36. REST versus SOAP?

REST is an architectural style commonly using HTTP resources; SOAP is a formal XML messaging protocol with envelope/fault structure and WS-* standards. REST/JSON is common for web APIs; SOAP may suit strict legacy contracts or WS-Security interoperability.

### 37. How do you configure and use Swagger/OpenAPI?

Define the API contract with OpenAPI annotations or generated configuration; document paths, schemas, validation, security schemes and error responses. Keep the specification aligned with runtime behaviour and version it with the service. Restrict interactive Swagger UI in sensitive environments and do not expose internal endpoints or real credentials. Use contract validation in CI and generated clients only with compatibility controls.

### 38. Explain Circuit Breaker states.

Closed allows calls and records outcomes; Open rejects quickly after configured failure/slow-call thresholds; Half-Open permits limited probes to test recovery. Pair with timeouts and bulkheads. Exclude expected business rejections from failure counts and ensure fallback behaviour is semantically safe.

### 39. Saga choreography versus orchestration?

A Saga coordinates local transactions with compensating actions. Choreography has services react to events; orchestration uses a coordinator to direct steps and track workflow state. Choreography reduces central control but can be harder to trace; orchestration improves visibility but adds coordinator ownership and availability concerns.

### 40. Two-Phase Commit versus Saga?

2PC coordinates prepare/commit across transactional participants and can hold resources while waiting; it requires compatible infrastructure and is rarely a default across autonomous services. Saga uses local commits and compensations, accepting eventual consistency. Compensation is a new business action, not a rollback of history.

### 41. Optimistic versus pessimistic locking?

Optimistic locking uses a version column and detects conflicting updates at write/commit; it suits lower contention. Pessimistic locking acquires database locks earlier and can block/deadlock. Keep transactions short and handle conflicts explicitly. For critical invariants, consider atomic conditional updates and database constraints.

### 42. How do you prevent multiple instances executing the same scheduled job?

Use a database lease/lock or vetted distributed scheduler with owner, expiry, renewal and fencing token. A lease alone is insufficient because a paused worker can resume after expiry; stale writes must be rejected where possible. Make the job idempotent because duplicate execution can still occur.

### 43. How do you prevent downstream slowness from exhausting request threads?

Use strict deadlines, bounded queues/pools, concurrency limits, bulkheads, circuit breakers and load shedding. Avoid unbounded retries. Move non-interactive work to durable messaging. Monitor active threads, queue depth, pool saturation, timeout rates and downstream latency. Virtual threads reduce thread cost but do not create downstream capacity.

## Section E — Kafka, security and platform (Questions 44–59)

### 44. How do you configure Kafka producers, consumers, groups and partitions?

Choose topic partition count and a stable key based on required per-entity ordering and throughput. Configure producer acks, idempotence, retries and delivery timeout consistently with broker ISR policy. Consumers join a group, receive partition assignments, poll records and commit offsets after durable processing. Monitor lag, rebalances, under-replicated partitions and processing failures. See [Kafka](../../learning-academy/interview-preparation/topics/08-messaging-kafka.md).

### 45. How does KafkaTemplate send messages and what do serializers do?

KafkaTemplate creates a ProducerRecord with topic, key, value and headers and delegates to the producer. Serializers convert key/value objects to bytes; consumer deserializers reverse the process. Sending is asynchronous: observe the returned future/callback and handle failures. Use versioned schemas and avoid arbitrary Java object serialization for event contracts.

### 46. How do you make Kafka consumers idempotent?

Use a stable event ID and persist a deduplication/inbox record under a unique constraint in the same DB transaction as the business effect. Commit offsets after that transaction commits. A crash after DB commit but before offset commit causes redelivery, which the inbox record safely detects.

### 47. At-least-once versus exactly-once delivery?

At-least-once permits redelivery and requires idempotent consumers. Kafka transactions can atomically combine consumed offsets and produced Kafka records for Kafka-to-Kafka processing. They do not include arbitrary database or external payment side effects. Use inbox/outbox and idempotency keys for end-to-end business effects.

### 48. How do consumers catch up after downstream recovery?

Measure lag growth and oldest event age, then restore downstream capacity and scale consumers only up to available partitions and database/provider capacity. Use bounded concurrency and backpressure. More consumers can worsen a saturated database. Reprocess safely with idempotency and preserve per-key ordering where required.

### 49. Rate limiting versus throttling?

Rate limiting defines a quota/budget over time; throttling delays, slows or rejects traffic under policy/capacity pressure. Return HTTP 429 for exceeded client quota and Retry-After when meaningful. Use a distributed atomic limiter for multi-instance enforcement and define fail-open/closed behaviour if the limiter store fails. See [Security](../../learning-academy/interview-preparation/topics/09-application-security.md).

### 50. Which HTTP status code indicates a rate limit exceeded?

429 Too Many Requests. Include Retry-After when the client can reasonably retry later; distinguish quota rejection from general service overload (which may use 503 depending on semantics).

### 51. What is the structure of a JWT?

A compact signed JWT commonly has Base64URL-encoded header, payload and signature. The payload is encoded, not encrypted. It may contain issuer, subject, audience, expiry and scopes. Never put secrets in a signed-but-unencrypted token.

### 52. How do you verify JWT signatures and manage access/refresh tokens?

Use a trusted JwtDecoder/resource-server implementation and validate an allow-listed algorithm, signature, issuer, audience, expiry/not-before and required claims. Rotate keys and use short-lived scoped access tokens. Protect refresh tokens, rotate/revoke them and detect reuse. Do not confuse OIDC ID tokens with API access tokens.

### 53. How do you prevent JWT tampering?

A valid cryptographic signature prevents undetected modification when verified against trusted keys and allowed algorithms. Use TLS to protect transport, reject algorithm/key confusion, validate issuer/audience/time claims and rotate keys. A signature does not encrypt claims or prove resource-level authorization.

### 54. What are the typical CI/CD pipeline stages?

Checkout, dependency resolution, compile, unit/integration/contract tests, static analysis, security/license scans, immutable artifact build, publication, controlled deployment, smoke/health verification and promotion/rollback. Protect credentials, preserve artifact provenance and promote the same tested artifact. See [DevOps and Cloud](../../learning-academy/interview-preparation/topics/10-devops-cloud-platform.md).

### 55. How do you write a Dockerfile for Spring Boot?

Use a multi-stage build with a JDK builder and smaller supported runtime image. Copy the packaged JAR, run as non-root, pin trusted base images, configure container-aware JVM memory and health/shutdown behaviour, and never bake secrets into layers. Scan and sign images as required by the delivery pipeline.

### 56. How do you manage dev/stage/prod configuration in Kubernetes?

Promote one immutable image and inject environment-specific configuration through ConfigMaps and Secrets/external secret managers. Apply RBAC, resource requests/limits, probes, network policies and reviewed Helm/overlay values. Never commit plaintext secrets. Keep secret rotation and application reload/restart behaviour explicit.

### 57. How do you unit-test exception paths with JUnit and Mockito?

Arrange the dependency to throw the expected exception, invoke the service, assert the exception type/message or error code with assertThrows, and verify required interactions. Also test that forbidden side effects did not occur. Prefer focused unit tests for branching logic and integration tests for Spring exception mapping/transaction behaviour.

### 58. How do you use AI coding tools responsibly?

Use AI to accelerate exploration, boilerplate, test ideas and documentation, but treat output as untrusted. Provide bounded context and constraints; never paste secrets, customer PII or confidential code into an unapproved tool. Review correctness, security, licensing and performance; run tests/static analysis and understand every accepted change. The engineer remains accountable for the result.

### 59. What is your code-review, refactoring and merge-conflict strategy?

Review correctness, API compatibility, security, data integrity, concurrency, observability, test coverage and operational impact—not just formatting. Refactor in small behaviour-preserving steps with tests. For conflicts, understand both sides' intent, resolve at semantic level, inspect the final diff, run targeted and full CI, and communicate any behaviour change. Never accept a conflict resolution solely because the file compiles.

## Section F — Live coding and Spring integration (Questions 60–76)

### 60. Write an EmployeeService that returns all employees.

Inject the repository through the constructor and return a domain list or, preferably at an API boundary, map entities to DTOs. Keep persistence concerns out of the controller. Add pagination for potentially large tables rather than loading all rows without a bound.

```java
@Service
class EmployeeService {
    private final EmployeeRepository repository;
    EmployeeService(EmployeeRepository repository) {
        this.repository = repository;
    }
    List<EmployeeDto> findAll() {
        return repository.findAll().stream()
            .map(e -> new EmployeeDto(e.getId(), e.getName()))
            .toList();
    }
}
record EmployeeDto(Long id, String name) {}
```

### 61. Why use a parameterized constructor? What if it is omitted? Can field @Autowired be used?

A constructor makes required dependencies explicit, supports final fields and enables plain unit testing. With one constructor, Spring injects it without requiring @Autowired. If no constructor is declared, Java supplies a no-argument constructor only when no other constructor exists; required final dependencies cannot be initialized properly without one. Field injection works but hides dependencies and complicates tests, so prefer constructor injection.

### 62. Should getAllEmployees accept inputs?

A simple unfiltered method may accept none, but production list endpoints usually support pagination, sorting and approved filters. Define a bounded page size and stable sort order; do not expose arbitrary entity property names or permit unbounded reads.

### 63. How do you implement the controller?

Use @RestController and a mapped GET endpoint that delegates to the service and returns DTOs. For a collection, consider Page<EmployeeDto> or a response envelope with pagination metadata. Keep business logic out of the controller.

### 64. Why @RestController versus @Controller?

@RestController combines @Controller and @ResponseBody, so return values are written through HTTP message converters (usually JSON). @Controller is commonly used for MVC views; adding @ResponseBody to a method makes it return a response body. Choose based on API versus server-rendered view responsibility.

### 65. How do you return status, headers and JSON/XML content type?

Use ResponseEntity<T> to control status and headers. Content negotiation can select JSON/XML based on Accept and configured message converters; use produces/consumes mappings when the endpoint contract is explicit. Do not set a content type that does not match the serialized body.

### 66. How do you retrieve an employee by ID?

Map a path such as GET /employees/{id}, bind with @PathVariable, call the service and return 404 when absent. Do not return null with HTTP 200. Enforce authorization for the requested employee/resource.

### 67. What is @PathVariable?

It binds a URI template segment such as {id} to a method parameter. It is part of resource identity/path and is normally required. Use type conversion/validation and return a clear 400 for invalid identifiers.

### 68. What is @RequestParam and how does it differ?

@RequestParam binds query/form parameters such as ?name=Aniket&department=HR. It can be optional, have a default value and support repeated/multiple values. Use path variables for resource identity and query parameters for filtering, pagination and options.

### 69. How do you find an employee by name with Spring Data JPA?

Define a derived query such as findByName(String name) in a JpaRepository interface. Add a unique constraint only if names are truly unique in the domain. Use pagination for multiple matches and define case/collation semantics.

### 70. How do you perform partial name matching?

Use a derived method such as findByNameContainingIgnoreCase or an explicit @Query with a parameterized LIKE expression. Escape wildcard characters if user input should be literal. Consider collation/index support and avoid concatenating raw user input into SQL.

### 71. How do you write a custom repository query?

Use @Query with JPQL entity/property names or native SQL when database-specific features are needed. Bind values with named parameters. Define countQuery for complex pageable native queries, validate query plans and avoid SELECT *.

### 72. Filter a list by names starting with 'a' using Streams.

`employees.stream().filter(e -> e.name() != null && e.name().toLowerCase(Locale.ROOT).startsWith("a")).toList()`. Define null and locale policy. The operation is O(n) time and creates an output list O(m) space.

### 73. What input does filter take? Which functional interface?

Stream.filter takes a Predicate<T>, a functional interface whose test(T) method returns boolean. A lambda such as e -> e.active() implements the predicate.

### 74. How do you replace employee names using map?

map transforms each input into an output. Prefer creating a new DTO/value rather than mutating the source entity in a stream: `map(e -> new EmployeeDto(e.id(), "Aniket"))`. Mutation inside a pipeline can leak side effects and make parallel execution unsafe.

### 75. Two departments need different salary calculations. Which pattern?

Use Strategy for each calculation and a registry/factory to select by department. Validate strategy registration and unsupported departments; do not place mutable request-specific state in singleton strategy beans.

### 76. What is Factory Pattern?

A Factory encapsulates object creation/selection so callers depend on an abstraction rather than concrete constructors. It is useful when construction depends on configuration, input type or runtime environment. It should not become a giant conditional that owns business algorithms; those belong in strategies/services.

## Section G — Service integration, coding and security (Questions 77–97)

### 77. How do you call an external service that returns IDs?

Define a typed client contract, explicit connect/read/overall timeouts, authentication, error mapping and bounded retry policy. Validate the returned IDs and handle partial/empty/error outcomes. For non-interactive or high-volume workflows, consider asynchronous messaging. Never assume a timeout means the remote command did not execute.

### 78. Which client would you use: Feign?

Spring Cloud OpenFeign provides a declarative interface-based HTTP client and can integrate with load balancing, interceptors and configured encoders/decoders. It improves readability for stable service contracts. It is not automatically faster or more resilient; configure timeouts, error decoding, metrics, auth propagation and retry semantics explicitly.

### 79. Why not RestTemplate or WebClient?

RestTemplate is a synchronous blocking client and is in maintenance mode in modern Spring; it remains in existing applications. WebClient is reactive/non-blocking and suits streaming or high-concurrency I/O when the rest of the stack can remain reactive. Feign is declarative and typically blocking. Choose based on execution model, ecosystem, streaming needs and team capability.

### 80. Show RestTemplate syntax.

Use getForObject for a simple GET and exchange for control over method, headers, request entity and response type. Configure a managed RestTemplate bean with connection pooling/timeouts rather than constructing one per request.

### 81. What does getForObject do?

It performs a GET and converts the response body to the requested Java type through message converters. It does not expose the full ResponseEntity metadata; use getForEntity/exchange when headers and status metadata are needed.

### 82. What other RestTemplate methods exist?

exchange supports HTTP method, headers, entity and response type; execute provides lower-level callback control; getForEntity/postForEntity expose ResponseEntity; delete performs DELETE. Select the least complex method that exposes the needed metadata/control.

### 83. Why both execute and postForObject?

postForObject is a convenience method for POST and body conversion. execute exposes lower-level request/response callbacks and is useful for custom streaming or specialised handling. Prefer convenience methods unless the lower-level control is needed.

### 84. How do you define a Feign client?

Declare an interface annotated with @FeignClient(name="identity-service") and mapping annotations such as @GetMapping("/ids"). Enable client scanning with @EnableFeignClients where required by the application configuration. Use service discovery/load balancing or a configured URL, and add explicit timeout, authentication and error-decoder configuration.

### 85–86. Reverse a string while preserving spaces at their original positions.

Convert to a char array, use left/right pointers, skip whitespace at either pointer and swap only non-whitespace characters. Use continue rather than break when skipping. Complexity O(n) time and O(n) space for the array. Clarify whether “space” means literal U+0020 or all Unicode whitespace; char-based reversal does not preserve grapheme clusters.

### 87. How does Spring Security process a request? What about CSRF?

Spring Security's FilterChainProxy selects a SecurityFilterChain. Authentication filters establish a principal/SecurityContext; authorization filters enforce access. CSRF protects browser flows where credentials are automatically attached (often cookies). A stateless bearer-token API may disable CSRF only when the threat model confirms credentials are not ambient browser credentials. See [Security](../../learning-academy/interview-preparation/topics/09-application-security.md).

### 88. How do you configure JWT expiry?

Set exp when issuing the token using a short, policy-driven lifetime. Resource servers validate expiry and clock skew. Prefer framework-supported token issuance/validation and secure key management over custom cryptographic code. Expiry is not revocation; define session/key rotation and compromise response.

### 89. What happens when a refresh token expires?

The client can no longer use it to obtain new access tokens and must re-authenticate. Use refresh-token rotation, revocation and reuse detection where supported. Do not silently extend an expired refresh token without a new authentication/authorization decision.

### 90. How do you restrict a particular user or role from an API?

Use request-level authorization rules and method-level checks such as @PreAuthorize, but also enforce resource ownership/tenant boundaries in the service/domain layer. A role check alone does not prove access to a specific account or record. Use least privilege and test both allowed and denied cases.

### 91. How do you write a custom annotation?

Use @interface with appropriate @Target and @Retention. For validation, combine @Constraint and ConstraintValidator. For cross-cutting behaviour, an annotation alone does nothing; register an interceptor/aspect or framework integration that interprets it. Avoid using custom annotations as a hidden substitute for explicit business logic.

### 92. Singleton Employee bean with prototype Address: what happens?

If a prototype bean is injected directly into a singleton, Spring resolves it when constructing the singleton; that same Address instance remains referenced for the singleton's lifetime. Use ObjectProvider<Address>, ObjectFactory or @Lookup when a fresh prototype is needed on each request.

### 93. Prototype Employee with singleton Address: what happens?

Each lookup creates a new Employee instance, but the injected singleton Address is shared. If Address is mutable, changes can be observed across Employee instances and concurrent requests. Prefer immutable/stateless singleton dependencies.

### 94. What is method lookup/method injection?

Spring's @Lookup can override a method through a runtime subclass proxy to resolve a fresh bean from the container on each invocation. ObjectProvider/ObjectFactory is often more explicit and testable. Lookup method injection has proxy/final-class constraints; verify the bean type and configuration.

### 95. How do you make a class immutable with mutable Date?

Copy Date in the constructor and return a new Date from the getter; keep fields private/final and expose no mutators. Prefer Instant for new APIs. Ensure nested mutable fields are also copied or replaced by immutable types.

### 96. What if hashCode is overridden but equals is not?

The equals/hashCode contract may be violated. Equal logical values may not be found in hash collections if hash codes differ; if hash codes match but equals remains identity-based, logically equal objects can coexist as separate keys. Implement both consistently based on stable fields, or use a record/value type.

### 97. Thread.start() versus run()?

start() starts a new thread of execution and the JVM invokes run() on that thread. Calling run() directly is a normal method call on the current thread. A Thread instance can be started once only. Prefer ExecutorService/structured task management over creating raw threads for application work.

## Section H — Role and infrastructure discussion (Questions 98–101)

### 98. Describe day-to-day activities.

Answer with the actual work mix: design/implementation, code review, testing, deployment coordination, production support, security remediation, mentoring and stakeholder communication. Give one example with your personal contribution and measurable outcome. Do not claim ownership of activities you only observed.

### 99. Are you comfortable maintaining legacy systems? Would you migrate them to microservices?

A strong answer balances pragmatism and engineering direction: maintain service reliability first, understand domain boundaries and risks, then modernize incrementally where business value justifies it. Consider modularization, automated tests, observability and strangler-style extraction. Do not recommend microservices without a clear deployment/scaling/team-boundary reason.

### 100. Modular monolith or MVC architecture?

MVC is a presentation/application organization pattern; modular monolith is a deployment and module-boundary architecture. They are not mutually exclusive: a modular monolith can use MVC controllers. Explain module ownership, dependency rules, data boundaries and deployment trade-offs rather than treating the terms as alternatives at the same level.

### 101. Which UNIX commands and deployment practices are useful?

Use process inspection (ps/pgrep), CPU/thread inspection (top -H), socket inspection (ss), disk/memory checks (df/free), logs (journalctl/tail) and JVM diagnostics (jcmd Thread.print, GC information). Follow least-privilege access, immutable artifacts, controlled deployment, health checks and rollback. Correlate command output with metrics/traces; do not kill processes or delete files before understanding service ownership and state durability.

## Maintenance and accuracy notes

- The original source lists seven interviews from 26 November to 9 December 2026 whose transcripts were not available. This companion does not invent questions from those missing sessions.
- Answers are general model answers. Candidate-specific project details, personal claims, metrics and technology experience must be supplied and verified separately.
- Framework, JDK, database and broker behaviour can change by version. Check the exact runtime and dependency versions before presenting implementation details as guarantees.
