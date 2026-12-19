# Interview Transcript Master — Questions and Model Answers

> Consolidated reference for interview questions shared in ChatGPT conversations. Updated 19 December 2026.  
> Audience: Senior Java Developer / Lead Engineer / Staff Engineer / Solution Architect.  
> Baseline: Java 17, Spring Boot, relational databases, messaging and cloud-native systems.

## Purpose and evidence rules

This document consolidates interview questions by interview session and provides concise, production-oriented model answers. It is not a claim that every question below was asked verbatim.

- **Transcript-backed** means the question or its intent was explicitly present in a shared transcript, code exercise or interview evaluation.
- **Normalized** means wording has been cleaned up while preserving the recorded technical intent.
- **Reconstructed** means the conversation preserved the topic/evaluation but not the exact question wording.
- **Related Academy answer** links to deeper implementation-level and technical-lead answers already maintained in the Academy.
- Do not present reconstructed questions as verbatim interviewer statements. Do not claim hands-on experience beyond the candidate's actual project contribution.
- Answers are interview-ready starting points. Personalize project examples with verified facts from the candidate's own work.

## Contents

1. [Interview-wise question bank](#part-i--interview-wise-question-bank)
2. [Technology-wise question index](#part-ii--technology-wise-question-index)
3. [Senior-level answer principles](#part-iii--senior-level-answer-principles)
4. [Transcript coverage and gaps](#part-iv--transcript-coverage-and-gaps)
5. [Related Academy material](#related-academy-material)

---

# PART I — Interview-wise question bank

## Interview A — Previous Senior Java interview set (28 October 2026; source master)

The earlier interview master records a 59-question set spanning candidate introduction, project architecture, Core Java, Java 8, collections, concurrency, Spring, JPA, microservices, Kafka, security and DevOps. The following are the consolidated question intents and model answers.

### A1. Candidate profile and project architecture

**Q1. Introduce yourself and summarize your experience as a Senior Java Developer.**  
**Answer:** I am a senior backend engineer with around 12 years of experience building enterprise applications across banking, payments, telecom and e-commerce. My core areas are Java, Spring Boot, REST APIs, microservices, relational databases, messaging, secure coding and production support. I have contributed to payment and banking platforms, including implementation, quality improvements, vulnerability remediation and mentoring. I would then connect two verified project outcomes to the role rather than reciting the entire technology list.

**Q2. Explain your current or most recent banking-platform architecture.**  
**Answer:** Explain the actual request/data flow: channel or source → API/service boundary → validation and domain rules → persistence or event publication → downstream processing → reconciliation/monitoring. Identify the services and components you personally owned. Discuss authentication, idempotency, transaction boundaries, failure handling, retries, observability and deployment. Separate implemented facts from proposed improvements; never invent an architecture component.

**Q3. Explain your contribution to a large banking or payments project.**  
**Answer:** Structure the answer around business capability, your bounded responsibility, design choices, implementation, testing, release/production support and measurable outcome. For a payment flow, explain request identity, validation, durable state transition, ledger or provider interaction, timeout/unknown outcome, reconciliation and audit. State what was owned by other teams.

**Q4. What is your experience with React, HTML, CSS, JavaScript or jQuery?**  
**Answer:** Be accurate about depth. A backend-focused engineer can explain API contracts, JSON, authentication, CORS, validation, pagination, error handling and collaboration with frontend developers. Claim production React ownership only if you have built and maintained those features.

**Q5. What cloud platforms have you used?**  
**Answer:** State the actual platform and services used, then distinguish hands-on delivery from conceptual knowledge. For AWS, discuss only services you can explain operationally—identity and access, networking, compute, storage, messaging, database and monitoring. If experience is limited, say so and explain the architecture you understand.

### A2. Core Java and OOP

**Q6. Abstract class versus interface?**  
**Answer:** An abstract class can hold instance state, constructors and protected implementation; a class can extend only one class. An interface defines a contract and supports multiple inheritance of type; Java 8 added default/static methods and Java 9 added private helper methods. Use interfaces for capabilities and replaceable contracts; use abstract classes for shared state or invariants.

**Q7. Can an abstract class have a constructor?**  
**Answer:** Yes. Its constructor participates in subclass construction and initializes base state before the subclass constructor finishes. Avoid invoking overridable methods from constructors because subclass state may not yet be initialized.

**Q8. Why do Java interfaces have default and static methods?**  
**Answer:** Default methods allow an interface to evolve without forcing every existing implementation to add a method immediately. They are inherited instance methods and can be overridden. Static methods belong to the interface and are called through its name; they are not instance methods inherited by implementors.

**Q9. Factory versus Strategy pattern?**  
**Answer:** Strategy encapsulates interchangeable behaviour behind a common contract; Factory centralizes selection/creation of an implementation. For department-specific salary calculation, Strategy models the algorithms and a factory/registry can select the correct strategy.

**Q10. How do you design an immutable class containing Date or List?**  
**Answer:** Prevent unsafe subclassing, keep fields private/final, initialize them in the constructor and expose no mutators. Defensively copy mutable inputs and outputs. Prefer immutable java.time types and List.copyOf where appropriate. Remember that records are only shallowly immutable.

**Q11. Why use char[] instead of String for passwords?**  
**Answer:** String contents cannot be explicitly overwritten, while a char[] can be cleared after use. This reduces the exposure window but is not a complete security guarantee because copies, buffers and heap dumps may still contain data. Never log credentials; use dedicated credential-handling APIs.

**Q12. Explain records and sealed classes in Java 17.**  
**Answer:** Records are concise data carriers with generated accessors, equals, hashCode and toString; component references are final but mutable components still require defensive copying. Sealed classes/interfaces restrict permitted direct subtypes. A permitted subtype must be final, sealed or non-sealed. Records suit value-like data; sealed hierarchies suit closed domain variants.

### A3. Collections and concurrency

**Q13. Compare HashMap, LinkedHashMap and TreeMap.**  
**Answer:** HashMap offers average O(1) operations without a defined iteration order and permits one null key. LinkedHashMap maintains insertion or access order with near O(1) operations, making it useful for LRU. TreeMap is a red-black tree with sorted keys and O(log n) operations. Null-key behaviour depends on comparator/natural ordering.

**Q14. What data structures do TreeMap and ConcurrentHashMap use?**  
**Answer:** TreeMap uses a red-black tree. Modern ConcurrentHashMap uses a bucket table, CAS for some insertions, bin-level synchronization under contention, tree bins for heavily collided buckets and cooperative resizing. It is not the old fixed-segment-lock implementation.

**Q15. synchronized versus ReentrantLock?**  
**Answer:** Both provide mutual exclusion and visibility. synchronized is automatically released at block exit and integrates with monitor wait/notify. ReentrantLock supports timed/interruptible acquisition, optional fairness and multiple Conditions, but unlock must be in finally. Prefer synchronized unless advanced lock features are required.

**Q16. volatile versus AtomicInteger?**  
**Answer:** volatile provides visibility and ordering for reads/writes, but count++ is still a non-atomic read-modify-write. AtomicInteger provides atomic operations such as incrementAndGet using CAS and visibility guarantees. Use volatile for independent state flags and atomic types for concurrent updates.

**Q17. How does ConcurrentHashMap support concurrent access?**  
**Answer:** Reads generally do not lock; writes use CAS for empty bins and coordinate at the affected bin under contention. Tree bins improve collision handling and resizing can be shared by threads. Iterators are weakly consistent. A multi-step business invariant still needs compute/merge or external transaction/locking.

**Q18. How do you implement a thread-safe Singleton?**  
**Answer:** The initialization-on-demand holder idiom uses JVM class initialization guarantees. Double-checked locking works only when the instance field is volatile and the second check is inside synchronization. An enum singleton handles serialization robustly in many cases.

**Q19. What happens to a Singleton during Java serialization?**  
**Answer:** Default deserialization may create another instance; readResolve can return the canonical instance. Enum singletons are serialization-safe by specification. transient excludes a field from default serialization but does not encrypt it.

### A4. Java 8 Streams

**Q20. Intermediate versus terminal stream operations?**  
**Answer:** Intermediate operations such as map/filter are lazy and return another stream. Terminal operations such as collect/count trigger traversal. A stream is single-use. Stateful operations such as sorted may buffer or require global knowledge; stateless operations process elements independently.

**Q21. Group employees by department, sort salary descending and calculate averages.**  
**Answer:** Use groupingBy(Employee::department). For a sorted result, collect each group and sort with Comparator.comparing(Employee::salary).reversed(). For averages, use averagingDouble or an explicit BigDecimal aggregation when salary precision matters. Avoid mutating shared state inside a stream.

**Q22. Count frequency of each item using Streams.**  
**Answer:** Use groupingBy(Function.identity(), counting()) to produce Map<T,Long>. Complexity is O(n) expected time and O(k) additional space for k distinct values. Choose a map supplier if ordering is required.

**Q23. groupingBy versus partitioningBy?**  
**Answer:** groupingBy supports arbitrary keys and any number of groups. partitioningBy uses a Predicate and produces two Boolean buckets. Both support downstream collectors such as counting, mapping and averaging.

### A5. Spring, JPA and SQL

**Q24. How do you handle exceptions globally in Spring Boot?**  
**Answer:** Use @RestControllerAdvice and focused @ExceptionHandler methods. Return a stable error contract with safe code, message, correlation ID and validation details. Map client errors to 4xx and unexpected failures to 5xx; do not expose SQL, stack traces or internal identifiers.

**Q25. What causes circular dependencies in Spring?**  
**Answer:** Two or more beans require each other, often because responsibilities are coupled. Prefer extracting a collaborator or moving orchestration to a third component. @Lazy/ObjectProvider can defer resolution but should not hide a design problem.

**Q26. Explain the Spring bean lifecycle and @PostConstruct.**  
**Answer:** Spring instantiates the bean, injects dependencies, runs aware callbacks and before-initialization post-processors, invokes @PostConstruct and other initialization callbacks, then after-initialization post-processors (which may create proxies). Destruction callbacks run when the context closes for managed singleton beans.

**Q27. How does @Transactional work internally?**  
**Answer:** Spring usually applies transaction advice through an AOP proxy. Calls entering the proxy start or join a transaction, invoke the target and commit/rollback according to rollback rules. Self-invocation bypasses the proxy; method visibility/finality and proxy type can also affect interception.

**Q28. REQUIRED versus REQUIRES_NEW? Explain isolation.**  
**Answer:** REQUIRED joins an existing transaction or creates one. REQUIRES_NEW suspends the current transaction and starts an independent one, often requiring another connection. Isolation controls visibility of concurrent changes and varies by database. Use REQUIRES_NEW carefully because it can commit even if the outer transaction rolls back.

**Q29. Servlet Filter versus Spring MVC Interceptor?**  
**Answer:** A Filter runs in the Servlet container chain, including before DispatcherServlet; it is suitable for security and request/response wrapping. A HandlerInterceptor runs inside Spring MVC around handler execution and has handler metadata. Authentication/authorization belongs in the security filter chain.

**Q30. How do you create a custom validation annotation?**  
**Answer:** Define an annotation with runtime retention, target and @Constraint(validatedBy=...). Implement ConstraintValidator and apply it with @Valid. Keep validation deterministic and side-effect free; return structured errors through ControllerAdvice.

**Q31. How do you map composite primary keys in JPA?**  
**Answer:** Use @EmbeddedId with @Embeddable or @IdClass. The key class must implement equals/hashCode consistently and be serializable. @MapsId can map relationships sharing key components. Align database uniqueness and index design with the composite key.

**Q32. How do you optimize a slow SQL query?**  
**Answer:** Inspect actual execution plans, row estimates, scans, joins, sorts, waits and index selectivity. Avoid SELECT *, N+1 queries and unbounded result sets. Check connection-pool saturation and lock contention. Measure with representative data before/after; indexes improve reads but add write and storage costs.

### A6. Microservices, messaging and security

**Q33. REST/gRPC versus Kafka/RabbitMQ?**  
**Answer:** REST is broadly interoperable request/response; gRPC provides typed contracts and efficient HTTP/2 transport. Kafka is a durable partitioned event log suited to replay and high-throughput streams. RabbitMQ provides flexible broker routing and queue semantics. Choose based on latency, ordering, replay, coupling and operational needs.

**Q34. REST versus SOAP?**  
**Answer:** REST is an architectural style commonly using HTTP resources; it is not a wire protocol. SOAP is a formal XML messaging protocol with envelopes and fault structure plus WS-* standards. REST often suits web APIs; SOAP can fit strict legacy enterprise contracts and WS-Security requirements.

**Q35. Explain Circuit Breaker states.**  
**Answer:** Closed permits calls and records outcomes. Open rejects calls quickly after thresholds are crossed. Half-Open allows a limited number of probes to test recovery. Configure failure/slow-call windows and wait duration based on workload; pair with timeouts and bulkheads.

**Q36. Saga choreography versus orchestration?**  
**Answer:** A Saga coordinates local transactions and compensating actions. Choreography has services react to events; orchestration uses a coordinator to direct steps. Choreography reduces central control but can be harder to trace; orchestration improves visibility but adds coordinator ownership and availability concerns.

**Q37. Two-Phase Commit versus Saga?**  
**Answer:** 2PC coordinates prepare/commit and can hold resources while waiting, making it difficult across independently operated services. Saga uses local commits and compensations, accepting eventual consistency. Choose based on infrastructure support, workflow duration and business semantics.

**Q38. Optimistic versus pessimistic locking?**  
**Answer:** Optimistic locking uses a version column and detects conflicting writes at update/commit; it suits low-conflict workloads. Pessimistic locking acquires database locks earlier and can block other transactions. Keep transactions short and handle conflicts/deadlocks explicitly.

**Q39. How do you stop multiple instances running the same scheduled job?**  
**Answer:** Use a database lease/lock or a vetted distributed scheduler mechanism. Define owner, lease expiry, fencing token and crash recovery. Make the job idempotent because duplicate execution can still occur around lease expiry or partitions.

**Q40. How do you prevent thread exhaustion when a downstream service slows down?**  
**Answer:** Set strict connect/read/request deadlines, bounded pools and queues, concurrency limits, bulkheads and circuit breakers. Avoid unbounded retries. Move non-interactive work to durable messaging. Monitor active threads, queue depth, pool saturation, timeouts and downstream latency.

**Q41. How do you make Kafka consumers idempotent?**  
**Answer:** Use a stable event ID and persist it under a unique constraint in the same database transaction as the business effect. If the ID already exists, skip the duplicate safely. Commit offsets only after durable processing. Design for a crash after database commit but before offset commit.

**Q42. At-least-once versus exactly-once delivery?**  
**Answer:** At-least-once permits redelivery, so consumers must be idempotent. Kafka transactions can provide exactly-once semantics within Kafka read-process-write workflows, but do not make arbitrary database or external payment side effects exactly once. Use outbox/inbox, idempotency keys and durable state transitions for end-to-end business correctness.

**Q43. Explain JWT structure and validation.**  
**Answer:** A signed JWT commonly contains Base64URL-encoded header, payload and signature. The payload is encoded, not encrypted. Validate signature, allowed algorithm, issuer, audience, expiry and required claims. Use TLS, short access-token lifetimes, key rotation and secure refresh-token handling.

**Q44. What is the difference between rate limiting and throttling?**  
**Answer:** Rate limiting defines an allowed request quota over a window. Throttling slows, delays or rejects traffic when a policy or capacity threshold is reached. Return HTTP 429 for exceeded client quotas and include Retry-After when meaningful.

**Q45. What are the stages of a CI/CD pipeline?**  
**Answer:** Checkout, dependency resolution, compilation, unit/integration tests, static analysis, dependency/security scans, immutable artifact build, publication, deployment, smoke/health checks and promotion/rollback. Protect secrets and record artifact provenance.

**Q46. How do you containerize Spring Boot?**  
**Answer:** Use a multi-stage build, compile with a JDK image and run the packaged JAR in a smaller trusted runtime image. Run as non-root, pin base images, define container-aware JVM sizing and health checks, and never bake secrets into image layers.

**Q47. How do you configure different Kubernetes environments?**  
**Answer:** Promote the same immutable image and inject environment configuration through ConfigMaps, Secrets or an external secret manager. Use RBAC, resource requests/limits, probes and controlled Helm/overlay values. Never commit plaintext secrets.

---

## Interview B — Senior Java/backend interview (4 December 2026)

> Status: reconstructed from the shared interview evaluation and topic discussion; not every original interviewer sentence was retained.

**Q1. How does LinkedHashSet preserve uniqueness and insertion order?**  
**Answer:** It combines hash-based membership with a linked list that maintains encounter order. Uniqueness depends on equals/hashCode consistency. Average add/contains/remove are O(1), and iteration follows insertion order.

**Q2. How do Java 8 default methods differ from static interface methods?**  
**Answer:** A default method is inherited by implementors and can be overridden. A static interface method is invoked through the interface name and is not an instance method inherited by implementors.

**Q3. Use Streams to increase product prices by 10% for rating >= 4.**  
**Answer:** Filter on rating, then map to a new product value with price × 1.10. For monetary values use BigDecimal and an explicit rounding policy. Prefer immutable copies over mutating shared entities in a stream.

**Q4. Explain Hibernate inheritance strategies.**  
**Answer:** SINGLE_TABLE uses one table and discriminator (fewer joins, more nullable columns); JOINED normalizes base/subtype tables but needs joins; TABLE_PER_CLASS duplicates inherited columns and can make polymorphic queries expensive. Choose based on query patterns and schema constraints.

**Q5. How does Spring Data JPA derive queries from method names?**  
**Answer:** Spring parses method names such as findByStatusAndCreatedAtAfter into predicates. This is concise for simple queries; use @Query or Specifications for complex joins/dynamic filters. Inspect generated SQL and query plans.

**Q6. Why is mutable user-specific state dangerous in a singleton Spring bean?**  
**Answer:** Singleton beans are shared across concurrent requests. Mutable request state can leak across users and cause races. Keep services stateless and use method-local state or an appropriate scoped/persistent store.

**Q7. How would you handle an order/payment success when notification delivery fails?**  
**Answer:** Do not undo a completed payment merely because notification failed. Commit the business state and outbox event atomically, then deliver asynchronously with bounded retries and a DLQ. Track notification status separately and make delivery idempotent.

**Q8. How do you isolate a failing dependency in a large microservice estate?**  
**Answer:** Apply deadlines, circuit breakers, bulkheads, bounded queues and retry budgets at service boundaries. Propagate correlation/trace context and alert on user-impacting SLOs. Do not amplify a dependency outage with unlimited retries.

---

## Interview C — SAS L1 technical interview (11 December 2026)

> Interviewer names captured in the shared notes: Shubham Jain and Ashish. This session focused on Java, Spring MVC/REST, Spring Data, Streams, HTTP clients and Spring Security. Wording below is normalized from the transcript summary.

### C1. Spring MVC and REST

**Q1. Implement an EmployeeService that returns all employees using EmployeeRepository.**  
**Answer:** Inject the repository through the constructor and delegate to findAll(). For a production API, return DTOs and use pagination/filtering so a large table is not loaded into memory.

**Q2. Why prefer constructor injection over field injection?**  
**Answer:** Constructor injection exposes required dependencies, supports final fields and makes unit testing straightforward. Field injection hides dependencies and requires container/reflection support. Prefer one constructor for required collaborators.

**Q3. Should getAllEmployees accept input?**  
**Answer:** A simple example can have no arguments. A production endpoint should accept Pageable and optional filters with a maximum page size and stable sort order.

**Q4. What does @RestController do?**  
**Answer:** It combines @Controller and @ResponseBody. Return values are serialized through HttpMessageConverters rather than treated as view names. @Controller is appropriate for MVC views; @ResponseBody can be applied to individual methods.

**Q5. How do you return status, headers and JSON/XML using ResponseEntity?**  
**Answer:** Return ResponseEntity<T> with status, headers and body. Set Content-Type to the appropriate MediaType. XML requires a configured compatible message converter; use status codes that reflect the resource operation.

**Q6. What is @PathVariable?**  
**Answer:** It binds a URI-template segment such as /employees/{id} to a controller parameter. It usually identifies the resource.

**Q7. What is @RequestParam and how does it differ from @PathVariable?**  
**Answer:** @RequestParam binds query-string values such as /employees?name=Sam. @PathVariable binds a path segment such as /employees/42. Query parameters are useful for filtering, pagination and optional modifiers.

### C2. Spring Data and Streams

**Q8. Find an employee by exact name using Spring Data JPA.**  
**Answer:** Declare Optional<Employee> findByName(String name) when name is expected to be unique; otherwise return a collection. Do not assume personal names are unique in a real domain.

**Q9. Search by partial name.**  
**Answer:** Use findByNameContainingIgnoreCase or a parameterized @Query. Escape wildcard characters if input should be literal. Leading-wildcard searches may not use a standard B-tree index efficiently.

**Q10. Write a custom LIKE query using @Query and @Param.**  
**Answer:** Use a bound parameter, e.g. select e from Employee e where lower(e.name) like lower(concat('%', :name, '%')). Never concatenate user input into JPQL/SQL.

**Q11. Filter names beginning with 'a' using Streams without a repository.**  
**Answer:** employees.stream().filter(e -> e.getName() != null && e.getName().toLowerCase(Locale.ROOT).startsWith("a")).toList(). The null check and Locale.ROOT avoid common edge cases.

**Q12. What does Stream.filter accept?**  
**Answer:** Predicate<T>, whose test method returns boolean for each element.

**Q13. What does Stream.map do?**  
**Answer:** map transforms each input element into an output element. Prefer mapping to a new DTO/value rather than mutating original entities.

### C3. Patterns and service-to-service clients

**Q14. HR and IT use different salary calculations. Which design pattern fits?**  
**Answer:** Strategy encapsulates the salary algorithms. A factory or injected registry can choose the appropriate strategy using department or policy metadata.

**Q15. What is the Factory pattern?**  
**Answer:** Factory centralizes object creation/selection and hides concrete implementation choice from callers. Avoid an ever-growing conditional factory when a registry or dependency-injected map is clearer.

**Q16. How do you call an internal or external service that returns IDs?**  
**Answer:** Define a typed client contract and isolate transport details. Configure authentication, TLS, timeouts, connection pooling, error mapping, tracing and retry policy. External calls also need explicit trust and rate-limit controls.

**Q17. Why use Feign?**  
**Answer:** Feign provides declarative HTTP clients using annotated interfaces and integrates with Spring Cloud. It reduces boilerplate but still requires timeout, pool, error decoder, observability and resilience configuration.

**Q18. RestTemplate versus WebClient versus Feign?**  
**Answer:** RestTemplate is synchronous and in maintenance mode for new Spring development. WebClient supports non-blocking reactive calls and can also be used synchronously. Feign is declarative. Choose based on execution model and ecosystem rather than claiming one is universally faster.

**Q19. What does RestTemplate.getForObject do?**  
**Answer:** It sends a GET and converts the response body to the requested type. Use getForEntity or exchange when status and headers are needed.

**Q20. What other RestTemplate methods are available?**  
**Answer:** getForEntity, postForEntity, put, delete, exchange and execute. exchange provides method/header/entity control; execute offers lower-level callbacks.

**Q21. Why are execute and postForObject both available?**  
**Answer:** postForObject is a convenience API for a common POST operation; execute offers custom request and response callbacks for specialized handling.

**Q22. How do you declare a Feign client?**  
**Answer:** Annotate an interface with @FeignClient and methods with mappings such as @GetMapping. Enable scanning and configure base URL/service discovery, authentication, timeouts, error decoding and resilience.

### C4. Coding and security

**Q23. Reverse a string while keeping spaces at their original positions.**  
**Answer:** Convert to char[]. Use two pointers. Advance the left pointer over spaces and decrement the right pointer over spaces; swap only non-space characters. Complexity O(n) time and O(n) for the character array. Test leading/trailing/consecutive spaces and all-space strings.

**Q24. How does Spring Security process an HTTP request?**  
**Answer:** Servlet security filters run before the controller. An authentication filter extracts credentials and establishes Authentication in SecurityContext; authorization then evaluates roles/authorities. CSRF protects cookie-authenticated browser flows; disabling it for stateless bearer-token APIs is safe only when the authentication model justifies it.

**Q25. How do you configure JWT expiry?**  
**Answer:** Set the exp claim at token issuance using a centrally configured short access-token lifetime. The resource server validates expiry along with signature, issuer and audience. Allow only a small documented clock skew.

**Q26. What happens when a refresh token expires?**  
**Answer:** It can no longer be exchanged for an access token; the user must authenticate again. Use secure storage, rotation, revocation and reuse detection. There is no universal refresh-token lifetime.

**Q27. Restrict an API to administrators.**  
**Answer:** Configure request authorization in SecurityFilterChain and/or method security with @PreAuthorize. Understand ROLE_ prefix semantics for hasRole and use authorities for granular permissions. Authorization must be enforced server-side.

**Q28. How do you write a custom Java annotation?**  
**Answer:** Declare @interface with @Target, @Retention and optional members. For Bean Validation, use @Constraint and implement ConstraintValidator. Framework behaviour requires an integration point; an annotation alone does not execute logic.

**Q29. What happens when a singleton bean injects a prototype bean?**  
**Answer:** The prototype is usually resolved once during singleton creation, so that one instance remains injected. Use ObjectProvider, ObjectFactory or @Lookup to obtain a new prototype on each required lookup.

**Q30. What happens when a prototype injects a singleton?**  
**Answer:** Every prototype receives the same singleton dependency instance. Prototype scope applies to the requesting bean, not to its singleton collaborator.

**Q31. What is method lookup / @Lookup?**  
**Answer:** Spring overrides a lookup method to resolve a bean from the container at invocation time, often to obtain a prototype from a singleton. ObjectProvider is often more explicit and easier to unit test.

**Q32. What if a class overrides hashCode but not equals?**  
**Answer:** The equals/hashCode contract is broken when logical equality is intended. Hash collections use hashCode to find a bucket and equals to compare keys. Implement both consistently and test symmetry, transitivity and consistency.

**Q33. Thread.start() versus calling run() directly?**  
**Answer:** start() asks the JVM to schedule a new thread and invokes run() on that thread. Calling run() directly is a normal method call on the current thread and creates no concurrency.

---

## Interview D — Senior Java/backend interview (18 December 2026)

> Status: reconstructed from the shared transcript summary and coding discussion.

**Q1. Find the largest prime factor of a number.**  
**Answer:** Remove all factors of 2. Then test odd divisors d while d <= n/d, dividing each factor out completely. If n > 1 at the end, it is the largest prime factor. Complexity O(√n) time and O(1) extra space. Use long and avoid d*d overflow.

**Q2. What should the largest-prime-factor implementation return for 35, 13, 39 and 203?**  
**Answer:** 35 → 7; 13 → 13; 39 → 13; 203 → 29. Also define behaviour for n < 2, negative input and numeric boundaries.

**Q3. How do you design an LRU cache?**  
**Answer:** Combine a HashMap for O(1) lookup with a doubly linked list for O(1) recency updates and eviction. LinkedHashMap with accessOrder=true is a concise Java implementation. Synchronize compound operations or use a vetted cache library for concurrency.

**Q4. Redis cache versus in-process cache?**  
**Answer:** In-process cache is very low latency but local to one JVM and can diverge across replicas. Redis is shared and supports TTL/atomic operations but adds network and operational dependencies. Define invalidation, consistency, stampede protection and outage fallback.

**Q5. How do you design reliable Kafka processing?**  
**Answer:** Choose a stable partition key, producer idempotence and appropriate acknowledgements. Commit consumer offsets only after durable processing; make the consumer idempotent. Use outbox/inbox for database boundaries, bounded retries and DLQ for poison events, and monitor lag/rebalances.

**Q6. Explain React integration from a backend engineer's perspective.**  
**Answer:** Cover API contracts, JSON, auth token handling, CORS, pagination, error mapping and compatibility. Keep business rules in backend services and align frontend state/UX expectations with documented APIs.

**Q7. Redux versus React Context?**  
**Answer:** Redux offers centralized state, reducers, actions, middleware and debugging tools for complex shared state. Context propagates values through a component tree but broad/frequent updates can cause rerenders. Select based on state complexity and update patterns.

---

## Interview E — HSBC Java Developer / senior backend round (19 December 2026)

> Status: normalized from the shared interview evaluation. Topics recorded: Java 17, Spring Boot/Security, microservices, Kafka, SQL, HTTP, asynchronous processing, monitoring, vulnerabilities and coding.

**Q1. Which Java 17 features have you used?**  
**Answer:** Discuss records, sealed classes, pattern matching for instanceof, switch expressions, text blocks and helpful NullPointerExceptions. Connect each feature to a real use case and distinguish language changes from JVM/runtime changes.

**Q2. What does Metaspace store?**  
**Answer:** Metaspace stores class metadata in native memory. Heap stores Java objects; thread stacks store frames/local variables; code cache stores JIT-compiled code. Classloader leaks can prevent metadata reclamation and cause Metaspace growth.

**Q3. How does Spring Boot auto-configuration work?**  
**Answer:** Conditional auto-configuration is activated based on classpath, properties and existing beans. User beans can trigger back-off through conditions such as @ConditionalOnMissingBean. Use the condition evaluation report and context inspection to diagnose missing beans.

**Q4. How does Spring Security authenticate a JWT request?**  
**Answer:** The resource-server filter extracts the bearer token, validates signature and claims, converts it to Authentication and stores it in SecurityContext for the request. Authorization checks roles/authorities. Validate issuer, audience, expiry and allowed algorithms.

**Q5. What is SecurityContextHolder?**  
**Answer:** It provides access to the current Authentication, traditionally via ThreadLocal for servlet request processing. Async tasks need deliberate context propagation; never allow one user's context to leak into another task.

**Q6. How does asynchronous processing work in Spring?**  
**Answer:** @Async uses a configured TaskExecutor and proxy interception; self-invocation can bypass it. Use bounded pools and define exception handling. For business-critical durable work, persist intent through an outbox or broker rather than relying only on in-memory tasks.

**Q7. How do you maintain consistency across microservices?**  
**Answer:** Use a Saga with local transactions and compensating actions, or outbox-driven orchestration/choreography. Persist workflow state, use idempotency keys and bounded retries. Kafka transactions alone do not make a database-plus-external-provider workflow exactly once.

**Q8. Which HTTP status codes should a REST API use?**  
**Answer:** 200 for successful response with representation; 201 for created resource; 202 for accepted asynchronous work; 204 for success without body; 400 for malformed input; 401 unauthenticated; 403 forbidden; 404 missing resource; 409 state conflict; 422 for semantic validation where adopted; 429 rate limit; 5xx server failure.

**Q9. How do you monitor a microservice?**  
**Answer:** Use structured logs with correlation IDs, RED metrics (rate/errors/duration), saturation metrics, distributed traces, health/readiness checks and business metrics. Alert on SLO impact and error-budget burn. Redact PII and secrets from telemetry.

**Q10. How do you remediate vulnerabilities?**  
**Answer:** Triage by exploitability, severity, exposure and business impact. Identify root cause, patch vulnerable code/dependencies, add regression tests, run SAST/DAST/dependency scans and verify the deployed artifact. Record evidence and document risk acceptance for any justified exception.

**Q11. Use Stream.map() to return employee full names.**  
**Answer:** employees.stream().map(e -> e.getFirstName() + " " + e.getLastName()).toList(). This produces a List<String> without mutating Employee objects. Define null/blank-name behaviour and use a DTO or formatter if naming rules are more complex.

---

## Interview F — Coforge Technical Lead Java L2 / final-round preparation (19 December 2026)

> Status: the shared discussion records that the preceding round was cleared and asks for L2/final-round preparation. The prompts below are **role-aligned preparation questions**, not asserted verbatim transcript questions.

**Q1. How would you lead the design of a high-volume payment microservice?**  
**Answer:** Start with business invariants and NFRs, define APIs and idempotency, model state transitions, use a durable ledger/outbox boundary, partition asynchronous work by business key, and design timeout/unknown outcome and reconciliation. Add security, SLOs, capacity assumptions and operational ownership.

**Q2. A payment API times out after the provider may have processed the request. What do you do?**  
**Answer:** Represent the outcome as unknown/pending rather than failed. Retry/query using the same idempotency key, persist provider references and reconcile. Never create a second debit with a new key simply because the response timed out.

**Q3. How do you handle a production incident as the technical lead?**  
**Answer:** Establish impact and incident roles, stabilize first, communicate facts and next update time, use traces/metrics/logs to isolate the fault, choose reversible mitigations, and preserve evidence. After recovery, complete root-cause analysis and track preventive actions without blame.

**Q4. How do you resolve disagreement over an architecture decision?**  
**Answer:** Make constraints and assumptions explicit, compare options against measurable quality attributes, identify reversible versus irreversible decisions, run a small experiment if evidence is missing, record the decision and revisit trigger, then align the team.

**Q5. How do you review a design proposed by a senior engineer?**  
**Answer:** Review requirements, invariants, trust boundaries, data ownership, failure modes, concurrency, operability, migration/rollback and test strategy. Ask evidence-seeking questions and distinguish blocking risks from preferences.

**Q6. How do you mentor engineers while maintaining delivery?**  
**Answer:** Delegate bounded ownership, set explicit acceptance criteria, use design/code reviews as coaching, pair on unfamiliar risk areas and create feedback loops. Measure outcomes through independent delivery and quality, not meeting count.

---

## Interview G — Additional shared coding exercises and evaluation follow-ups

**Q1. Reverse a string without moving spaces.**  
**Answer:** Two-pointer swap of non-space characters only. O(n) time, O(n) char-array space.

**Q2. Largest prime factor.**  
**Answer:** Strip factor 2, test odd divisors through sqrt(n), divide repeatedly, and return residual n if greater than 1. O(√n).

**Q3. Map Employee objects to fullName strings.**  
**Answer:** map each Employee to a formatted first/last name and collect to an immutable list. Define null and whitespace rules.

**Q4. How do you evaluate a solution when sample outputs match?**  
**Answer:** Validate invariants, edge cases, overflow, termination, complexity and adversarial inputs. Add tests that distinguish the algorithm from plausible incorrect alternatives; for small input domains, compare against a brute-force oracle or property-based tests.

---

# PART II — Technology-wise question index

This index deduplicates concepts across interviews. Use the interview sections above for the answer; use the linked Academy lessons for deeper internals and implementation evidence.

## 1. Core Java, OOP and Java 17

- Abstract class versus interface; constructors in abstract classes.
- Default/static/private interface methods.
- Factory and Strategy patterns.
- Immutable classes with mutable members; defensive copying.
- String immutability and password handling with char[].
- Records, sealed classes and permitted subclasses.
- equals/hashCode contract; hash-based collection behaviour.
- Serialization, readResolve and transient.
- JVM memory areas and Metaspace.
- Java 17 language features and runtime distinctions.

## 2. Collections Framework

- HashMap internals, collision handling and tree bins.
- LinkedHashMap insertion/access order and LRU.
- TreeMap red-black tree and comparator behaviour.
- LinkedHashSet uniqueness and insertion order.
- ConcurrentHashMap CAS, bin synchronization, tree bins and weakly consistent iterators.
- ArrayList versus LinkedList; HashSet versus TreeSet.
- Concurrent collections and compound-operation atomicity.

## 3. Java 8, Streams and Functional Programming

- Intermediate versus terminal operations; lazy evaluation.
- map, flatMap, filter, reduce and collect.
- Predicate, Function, Consumer and Supplier.
- groupingBy versus partitioningBy.
- Sorting grouped data, frequency counting and averages.
- Stream side effects, stateful operations and parallelism.
- Optional and null-safe transformations.
- Date/Time API.

## 4. Multithreading and Concurrency

- Thread.start() versus run(); Runnable versus Callable.
- synchronized versus ReentrantLock.
- volatile versus atomic variables.
- ConcurrentHashMap and thread safety.
- Thread-safe Singleton.
- Thread pools, bounded queues and thread exhaustion.
- CompletableFuture and asynchronous execution.
- ThreadLocal and SecurityContext propagation.
- Deadlock, race conditions and memory visibility.
- Scheduled-job coordination across instances.

## 5. Spring Framework and Spring Boot

- Dependency injection and constructor versus field injection.
- Bean lifecycle, @PostConstruct and bean scopes.
- Singleton/prototype injection behaviour; @Lookup/ObjectProvider.
- Circular dependencies and design remediation.
- @RestController versus @Controller.
- ResponseEntity, PathVariable and RequestParam.
- @Transactional proxy, self-invocation, propagation and isolation.
- @RestControllerAdvice and custom validators.
- Spring Boot auto-configuration and conditional beans.
- @Async and bounded TaskExecutor.

## 6. Spring Security and API Security

- Servlet filter chain and Filter versus Interceptor.
- SecurityContextHolder and async context propagation.
- JWT structure, signature, issuer, audience and expiry.
- Access tokens versus refresh tokens; rotation and revocation.
- CSRF and CORS.
- Roles, authorities and method security.
- API rate limiting, throttling and HTTP 429.
- Vulnerability triage and remediation.

## 7. JPA, Hibernate and SQL

- Derived repository queries and @Query/@Param.
- LIKE search, wildcard behaviour and indexing.
- Composite primary keys: @EmbeddedId and @IdClass.
- Hibernate inheritance: SINGLE_TABLE, JOINED, TABLE_PER_CLASS.
- Query plans, indexes, joins, N+1 and pagination.
- Optimistic versus pessimistic locking.
- Transaction isolation, deadlocks and connection-pool saturation.
- BigDecimal and monetary precision.

## 8. REST, SOAP and service clients

- REST versus SOAP; REST versus gRPC.
- RestTemplate getForObject/getForEntity/exchange/execute.
- WebClient versus Feign versus RestTemplate.
- OpenAPI/Swagger and contract documentation.
- HTTP status codes, headers and media types.
- Client timeouts, pooling, authentication and error decoding.

## 9. Microservices and distributed systems

- Circuit breaker, bulkhead, timeout and retry budget.
- Saga choreography versus orchestration.
- Two-Phase Commit versus Saga.
- Idempotency, outbox and inbox.
- Eventual consistency and reconciliation.
- Distributed locks, leases and fencing tokens.
- Scheduled-job coordination.
- Unknown payment outcomes and compensating actions.
- Service dependency isolation and graceful degradation.

## 10. Kafka and messaging

- Producer/consumer configuration and serializers.
- Topics, partitions, keys, ordering and consumer groups.
- Producer idempotence and acknowledgements.
- Consumer offsets, manual commit and rebalancing.
- At-least-once versus exactly-once.
- Idempotent consumers and durable deduplication.
- Retry topics, DLQ and controlled replay.
- Outbox/inbox integration and consumer lag.

## 11. Docker, Kubernetes, CI/CD and AWS

- Multi-stage Docker builds and non-root runtime.
- Kubernetes ConfigMap/Secret, probes, requests/limits and HPA.
- CI/CD build, test, scan, artifact and deployment stages.
- AWS Lambda invocation/concurrency and event source mappings.
- API Gateway, SQS, SNS, EventBridge and Step Functions.
- IAM least privilege, VPC networking and CloudWatch.
- Container-aware JVM sizing and operational monitoring.

## 12. System design, production engineering and leadership

- High-volume payment processing and ledger correctness.
- Database bottlenecks, connection pools and scaling limits.
- Observability: logs, metrics, traces, SLI/SLO and error budgets.
- Incident leadership, stakeholder updates and post-incident learning.
- Architecture trade-offs, decision records and reversibility.
- Mentoring, code review, delegation and influencing without authority.

## 13. Coding and DSA

- Reverse string while preserving spaces.
- Largest prime factor.
- Employee fullName using Stream.map.
- Grouping/sorting/averaging employee data.
- Frequency map using groupingBy/counting.
- LRU cache using HashMap + doubly linked list.
- BFS/DFS and graph traversal.
- Complexity analysis, edge cases and overflow.

---

# PART III — Senior-level answer principles

Use this structure for technical and architecture answers:

1. **Context and requirement:** clarify the business problem, scale and constraints.
2. **Mechanism:** explain how the Java/framework/database/broker actually works.
3. **Correctness:** cover transaction boundaries, consistency, concurrency and idempotency.
4. **Failure behaviour:** timeouts, retries, duplicate requests, partial failure and recovery.
5. **Trade-offs:** explain why this approach fits and when another approach would be better.
6. **Operations:** monitoring, alerting, rollout, rollback and support ownership.
7. **Evidence:** connect the answer to a real project contribution or clearly label it as a design proposal.

### Common interview traps

- Kafka exactly-once does not automatically include an external database or payment provider.
- A timeout does not prove a payment failed.
- @Transactional self-invocation may bypass the proxy.
- volatile does not make increment operations atomic.
- JWT payloads are not encrypted by Base64URL encoding.
- A singleton Spring bean must not hold mutable request-specific state.
- Adding application replicas can overload a database if concurrency and pool limits are ignored.
- A DLQ is not a recovery strategy until ownership, alerting, correction and controlled replay exist.
- Stream pipelines should not mutate shared state.
- A successful sample output does not prove algorithm correctness.

---

# PART IV — Transcript coverage and gaps

| Interview/session | Date | Coverage | Evidence |
|---|---|---|---|
| Previous Senior Java interview master | 28 Oct 2026 | 59-question source set across Java/backend technologies | Existing interview master summary; consolidated here |
| Senior Java/backend | 4 Dec 2026 | Java 8, collections, Streams, Hibernate, Spring, Saga, resilience | Reconstructed from shared evaluation |
| SAS L1 technical | 11 Dec 2026 | 42-question source set; REST, Spring MVC, JPA, Streams, Feign/RestTemplate, Security, coding | Shared transcript summary |
| Senior Java/backend | 18 Dec 2026 | Java 8/17, Spring, microservices, Kafka, Redis, React and coding | Reconstructed from transcript summary |
| HSBC Java Developer | 19 Dec 2026 | Java 17, Spring Boot/Security, Kafka, SQL, HTTP, async, monitoring and coding | Reconstructed from shared evaluation |
| Coforge Java Technical Lead L2 | 19 Dec 2026 | Final-round preparation after prior-round clearance | Preparation prompts; not represented as verbatim transcript |

### Known limitations

- The exact verbatim transcript text for some sessions is not available in the consolidated source material. Those entries are explicitly marked reconstructed or normalized.
- A prior interview master identified seven interviews between 26 November and 9 December that were not represented in its transcript file. Their exact questions must be added only when the original transcripts are available.
- Company-specific preparation (for example Globant, Synechron or other processes) must remain separate from actual interviewer questions unless a transcript was shared.
- This document is the central interview index, not a replacement for detailed technical lessons. Deep model answers already embedded in Academy lessons should be linked and maintained there.
- Do not infer an interview outcome from the presence of a question list. Record outcomes only when explicitly shared.

## How to append a new interview

For each new session, add:
- Company and role, date and round.
- Interviewer name only if provided.
- Exact question text where available.
- Candidate's answer or code, if shared.
- Interviewer follow-up and evaluation.
- Model answer with internals, trade-offs, failure cases and tests.
- Tags for every technology represented in Part II.
- Evidence label: transcript-backed, normalized or reconstructed.

## Related Academy material

- [Academy home](../README.md)
- [Study workflow and Developer/Lead answer standard](../STUDY_WORKFLOW.md)
- [Java 17 track](../java/README.md)
- [Banking and Financial Services](../banking-financial-services/README.md)
- [DSA track](../dsa/README.md)
- [AWS Lambda lesson and suggested answers](../aws/lesson-01-lambda-serverless.md)
- [Spring Webhooks lesson and suggested answers](../spring/lesson-01-webhooks.md)
- [Production engineering scenarios](../production-engineering/README.md)
- [Observability and SLOs](../production-engineering/lesson-observability-slos.md)
- [Engineering leadership and communication](../engineering-leadership/README.md)
