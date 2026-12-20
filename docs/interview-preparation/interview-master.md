# Interview Master - All Questions - Single File
**Aniket Mane | 12 Years | Wipro | Java 8/17/21, Spring Boot, Microservices, Kafka**
**Date: Dec 11, 2026 | Total: 101 Questions (59 Prev + 42 Today SAS L1)**

> Model answers for transcript-derived Questions 1–101 are maintained in [Transcript-Derived Model Answers](transcript-derived-model-answers.md). The expanded topic-wise technical guides are indexed in the [Academy Interview Preparation](../../learning-academy/interview-preparation/README.md).
>
> For coding-task pattern recognition, formulas, task-to-DSA mapping and expected coding model answers, see the [DSA Coding Patterns and Formula Reference](../../learning-academy/dsa/coding-patterns-and-formula-reference.md).

---

## SECTION 1: PREVIOUS 59 QUESTIONS (Oct 28 Memorized)

### Background, Career & Architecture (1-4)
1. Can you introduce yourself, covering 11-12 years backend, Wipro, Visa, BNY Mellon?
2. Key details of current project's architecture (BNY Mellon AI, ELISA, Oracle/Snowflake pipelines)?
3. Hands-on with frontend ReactJS, HTML, CSS, jQuery, JavaScript?
4. Cloud environments AWS, Azure, on-prem?

### Java Core, OOP & Java 17 (5-12)
5. Difference abstract class vs interface?
6. Can abstract class have constructors? How behave?
7. Java 8 default and static methods inside interfaces change 100% abstraction?
8. Design pattern adds new behavior without modifying classes (Factory vs Strategy)? **[REPEATED TODAY]**
9. Custom immutable class with mutable fields like Date or List? **[REPEATED TODAY]**
10. Why sensitive data like passwords in char[] rather than String?
11. Sealed Classes (sealed, permits) and Records Java 17?
12. Rules for sealed classes and permitted subclasses?

### Java Collections & Concurrency (13-20)
13. Differences HashMap, LinkedHashMap, TreeMap ordering, internal structure, null handling?
14. Internal data structure backs TreeMap and ConcurrentHashMap?
15. Difference synchronized keyword and ReentrantLock?
16. Safely increment shared counter across threads without synchronized?
17. Difference volatile vs AtomicInteger visibility vs atomicity?
18. ConcurrentHashMap handles concurrent read/write internally (CAS, segment/bucket locking)?
19. Singleton pattern, thread safety double-checked locking or holder?
20. Serialization affects singletons, role of transient?

### Java 8 Streams & Coding (21-24)
21. Difference intermediate vs terminal operations Streams? Stateful vs stateless?
22. Coding Task: Group employees by dept, sort by salary desc, avg salary per dept
23. Coding Task: Frequency of each item using Streams groupingBy
24. Difference groupingBy vs partitioningBy?

### Spring Boot Core & Data (25-34)
25. Checked vs unchecked exceptions, handle globally with ControllerAdvice?
26. Circular dependency in Spring Boot, causes, resolve with Lazy?
27. Where place Lazy annotation to resolve circular?
28. Key stages Spring Bean lifecycle, when PostConstruct executes relative to DI?
29. How Transactional works under hood using Spring AOP proxies?
30. Difference transaction propagation REQUIRED, REQUIRES_NEW and isolation levels?
31. Structural difference Servlet Filter vs Spring MVC Interceptor?
32. Create custom annotation and custom validator in Spring Boot? **[REPEATED TODAY]**
33. Handle composite keys in JPA/Hibernate?
34. Identify and optimize slow SQL queries using execution plans, indexes, logging?

### Microservices & Distributed (35-43)
35. Difference synchronous REST, gRPC vs async Kafka, RabbitMQ inter-service? **[REPEATED TODAY]**
36. Core differences REST vs SOAP?
37. How Swagger/OpenAPI configured, secured, used for testing in Spring Boot?
38. Circuit Breaker pattern, three states Closed, Open, Half-Open?
39. Saga pattern, choreography vs orchestration?
40. Two-Phase Commit 2PC vs Saga?
41. Optimistic locking Version vs Pessimistic locking concurrent updates?
42. Prevent multiple instances executing same scheduled job (distributed locking)?
43. Handle downstream thread exhaustion when external microservice slow?

### Apache Kafka & Messaging (44-48)
44. Configure Kafka producer, consumer groups, topics, partitions in Java?
45. How KafkaTemplate sends messages, serializers/deserializers role?
46. Achieve idempotent processing in Kafka consumers duplicate messages?
47. Difference At-least-once vs Exactly-once delivery semantics?
48. How consumers maintain offsets and catch up when downstream down and back online?

### Web Security & API (49-53)
49. Difference API rate limiting vs throttling?
50. HTTP status code when exceeds rate limit (429)?
51. Internal structure JWT (Header, Payload, Signature)? **[REPEATED TODAY]**
52. How JWT signature verified using key stores/certs, access vs refresh tokens? **[REPEATED TODAY]**
53. Ensure JWT not modified or tampered in transit?

### DevOps, Containerization & Testing (54-59)
54. Typical stages standard CI/CD pipeline? **[REPEATED TODAY]**
55. Write Dockerfile to containerize Spring Boot app?
56. Manage multi-env configs dev/staging/prod on Kubernetes?
57. Write unit tests for exception paths using JUnit and Mockito?
58. Utilize AI coding tools GitHub Copilot for productivity, test gen, prompt writing?
59. Strategy for code review, refactoring, resolving Git merge conflicts?

---

## SECTION 2: TODAY SAS L1 - DEC 11, 2026 - 42 QUESTIONS (New Transcript with Shubham Jain + Ashish)

### Live Coding - Service / Repository / Controller (60-77)
60. Can you write an Employee Service which returns all the employees? Assume Employee Repository exists
61. Why defining parameterized constructor? What if we didn't have it? Can we use @Autowired field injection?
62. Will getAllEmployees have inputs or simply return all employees?
63. How to implement in Controller? What return? Write controller with @RestController, @GetMapping
64. Why @RestController? Can't achieve with @Controller? Difference @Controller + @ResponseBody
65. How to return header status (ResponseEntity) and content type (JSON/XML)?
66. Service to give employee by ID - @GetMapping with @PathVariable ID?
67. What is @PathVariable? Captured with {id} in URL, compulsory
68. What is @RequestParam? Difference vs PathVariable? Not compulsory, defaultValue, &name=Aniket, multi params with &
69. How to get single employee from DB based on name? findByName in JPA Repository
70. What if don't want exact matching? LIKE %:name%? Custom query needed
71. Can you write custom query in Repository? @Query("SELECT e FROM Employee e WHERE LOWER(e.name) LIKE %:name%") + @Param
72. WITHOUT repository, filter employees name starts with 'a' using Streams? employees.stream().filter(e->e.getName().startsWith("a"))
73. Filter takes what input? Which functional interface? Predicate<Employee> -> boolean test()
74. Replace names with your name using map? .map(e->{e.setName("Aniket"); return e;})
75. 2 sets HR and IT with different salary calculation - how handle with Design Pattern? Factory Pattern
76. What is Factory Design Pattern? Create object according to implementation - HRCalculator vs ITCalculator

### Microservices Integration (78-85)
77. Call external service giving IDs - how integrate? Internal vs External service?
78. Which client will you use? Feign Client? Why Feign? Declarative, loadbalanced, faster
79. Why not RestTemplate or WebClient?
80. Can you write syntax for RestTemplate? getForObject, postForObject
81. What does getForObject do? Method to call GET with object return
82. Other methods for GET/POST except getForObject/postForObject? exchange(), execute(), delete()
83. Why 2 methods for same purpose (execute vs postForObject)? execute low-level custom method, headers, request entity control
84. Feign Client implementation difference? @FeignClient(name="id-service") + @GetMapping

### Logical Coding (86-87)
85. Reverse string keeping spaces position fixed - two-pointer left/right with space skip - Asked today, you used break incorrectly, should be continue
86. How maintaining position of spaces? l++ if space, r-- if space, then swap arr[l], arr[r]

### Spring Security / JWT (88-92)
87. Aware of Spring Security? How handles request? CSRF token config? antMatchers, CSRF, JWT filter
88. Aware of JWT token? Expiry handling? Where config token expiry? While generating token: setExpiration(new Date(System.currentTimeMillis()+15*60*1000))
89. Expiration of refresh tokens? What happens when refresh expires? 401 Unauthorized -> re-authenticate, refresh token 7-15 days, track user session
90. Restrict access of particular user for API - where config? @PreAuthorize("hasRole('ADMIN')"), hasAuthority, in SecurityConfig or Controller level
91. How to write own custom annotations? @interface with @Target, @Retention, attributes

### Spring Core - Scopes (92-95)
92. Singleton Employee with prototype Address - how prototype behaves? Prototype becomes singleton because parent singleton created once
93. Vice versa prototype Employee singleton Address? New Employee each time, but Address same singleton values same
94. Heard of Method Lookup / Method Injection? @Lookup abstract method to get new prototype instance each time in singleton, or ObjectFactory<Address>
95. Immutable class with mutable Date field - defensive copy: constructor new Date(date.getTime()), getter return new Date(this.date.getTime()), no setters, final class
96. Custom object hashCode only, forget equals - what happens? Breaks HashMap, will store duplicate keys in same bucket linked list, equals not checked
97. Thread.start() vs Thread.run() directly? start() creates new OS thread, new call stack, run() is normal method call in same thread, no concurrency

### Role & Infra (98-101)
98. What is day-to-day activity? Senior maintenance legacy MVC monolith, mentoring juniors, security patches
99. Okay with maintenance? Plan to move legacy to microservices? No plan as of now, maintenance only
100. Modular monolith or MVC? Typical MVC based architecture
101. Comfortable with UNIX commands? Where deploy? Jenkins triggering build, deployed to server, check logs via Putty/Plug, earlier UNIX deployment

---

## SECTION 3: FUTURE INTERVIEWS - JD BASED EXPECTED QUESTIONS

### Synechron L1 - Dec 12, 4:15 PM IST - Pune
**JD:** 7+ yrs Java, Core Java strong, Functional programming, Scala (willingness), Microservices, Distributed caching, DB Sybase/Oracle/MSSQL, Middleware MQ/Kafka, Linux

**15 Expected Questions:**
1. Functional programming in Java - Lambda, Streams, Optional vs Scala? Higher-order functions
2. Scala basics - Case class, Immutability by default, pattern matching vs Java?
3. Why String immutable? char[] for password?
4. Custom immutable with Date/List - defensive copy - REVISED TODAY
5. HashMap vs ConcurrentHashMap internal - bucket, treeify at 8, CAS, synchronized bucket
6. Distributed caching - Redis vs EhCache - @Cacheable, TTL, eviction, stampede prevention with lock
7. REST vs MQ/Kafka - sync vs async when to use?
8. MQ (IBM MQ/RabbitMQ) vs Kafka - queue push vs log pull, replay, ordering per partition
9. Exactly-once in Kafka - enable.idempotence=true + transactional.id + idempotencyKey UNIQUE
10. Linux - ps -ef | grep java, top -H -p PID, tail -f app.log, netstat -tulpn | grep 8080
11. Slow SQL - EXPLAIN, index on WHERE, N+1 -> JOIN FETCH
12. EmployeeService with @Cacheable + parameterized constructor injection - LIVE CODING
13. Singleton + prototype issue - ObjectFactory<Address> or @Lookup to get new prototype
14. Thread.start() vs run() - REVISED TODAY
15. RestTemplate getForObject vs exchange vs execute vs delete + Feign @FeignClient syntax - REVISED TODAY

### Globant L1 - Dec 14, 12:00 PM IST - Google Meet rvp-tjsy-baa
**JD:** Primary Java 8/17/21, Spring Boot, Microservices, REST, DB design/SQL, Kafka. Secondary Angular, DevOps GitLab, Istio/service mesh, K8s, Helm, GenAI, AWS. SOLID, Circuit Breaker, Saga, API Gateway, OAuth2/JWT, OpenAPI, Testing, Performance

**15 Expected Questions:**
1. Java 17: Records, Sealed classes, Pattern matching instanceof, Switch expression ->
2. Java 21: Virtual Threads vs Platform Threads (1M lightweight vs 1k heavy), Pinning issue synchronized -> use ReentrantLock, Sequenced Collections
3. SOLID OCP example Card, UPI payment without modifying checkout
4. Scalable backend 5 steps: Req -> Entities -> API design -> DB design -> Non-functional (Redis, rate limiting, Kafka, observability)
5. @Transactional REQUIRED vs REQUIRES_NEW - double spend race
6. Circuit Breaker 3 states Closed/Open/Half-Open + Bulkhead for thread exhaustion - Resilience4j
7. Saga choreography vs orchestration - order->payment->inventory
8. N+1 problem 11 queries vs 1 JOIN FETCH - show-sql, statistics
9. Kafka config - producer acks=all, retries, enable.idempotence, consumer group.id, manual ack
10. Rate Limiter Token bucket Redis INCR returning 429 - Lua atomic
11. Idempotent API IdempotencyKey UNIQUE - UUID header, table UNIQUE key, return saved response
12. K8s Deployment -> ReplicaSet -> 3 Pods, Service ClusterIP, livenessProbe restart, readinessProbe remove, HPA CPU 70% 3->10, ConfigMap vs Secret
13. Unit test exception path JUnit5 + Mockito - when().thenThrow(), assertThrows, verify times(1)
14. Angular optional - Component selector template, Service @Injectable HttpClient, RxJS Observable
15. Hot account 50k alerts/min fan-out push vs pull - push thundering herd, solution pull model for hot

---

## SECTION 4: COMMON CODING TASKS WITH SOLUTIONS

### Task 1: Employee Service with builder
```java
@Service
public class EmployeeService {
    private final EmployeeRepository repository;

    public EmployeeService(EmployeeRepository repository) {
        this.repository = repository;
    }

    public Page<EmployeeDto> findAll(Pageable pageable) {
        return repository.findAll(pageable)
                .map(employee -> EmployeeDto.builder()
                        .id(employee.getId())
                        .name(employee.getName())
                        .build());
    }
}
```

**Production note:** Prefer pagination over unbounded `findAll()` for an endpoint that may grow. The example assumes Spring Data's `JpaRepository`, an `EmployeeDto` builder and a validated non-null `Pageable`.

### Task 2: PathVariable vs RequestParam
```java
@RestController
@RequestMapping("/employees")
class EmployeeController {
    private final EmployeeService service;

    EmployeeController(EmployeeService service) {
        this.service = service;
    }

    @GetMapping("/{id}")
    EmployeeDto getById(@PathVariable Long id) {
        return service.getById(id); // resource identity belongs in the path
    }

    @GetMapping
    List<EmployeeDto> search(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String department) {
        return service.search(name, department); // filters belong in query parameters
    }
}
```

Example: `GET /employees/42` identifies one resource; `GET /employees?name=Aniket&department=HR` filters a collection. Service methods are assumed to be implemented and validate inputs.

### Task 3: Custom Query LIKE
```java
@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    @Query("""
           SELECT e FROM Employee e
           WHERE LOWER(e.name) LIKE LOWER(CONCAT('%', :name, '%'))
           """)
    List<Employee> searchByName(@Param("name") String name, Pageable pageable);
}
```

**Production note:** Bind parameters prevent SQL injection; they do not make `%` and `_` literal. Escape those characters if the API promises literal substring matching. A leading wildcard usually prevents a normal B-tree index from helping; evaluate full-text/trigram indexes for large datasets. Reject or define behavior for null/blank input.

### Task 4: Stream filter Predicate + map
```java
List<EmployeeDto> result = employees.stream()
        .filter(employee -> employee.getName() != null
                && employee.getName().toLowerCase(Locale.ROOT).startsWith("a"))
        .map(employee -> new EmployeeDto(employee.getId(), employee.getName()))
        .toList();
```

**Why this is safer:** `filter` uses a Predicate; `map` transforms each accepted employee to a DTO. Do not mutate a managed JPA entity inside a stream merely to demonstrate mapping. This assumes a matching DTO constructor.

### Task 5: Factory HR vs IT salary
```java
interface SalaryCalculator {
    BigDecimal calculate(Employee employee);
}

@Component
class SalaryCalculatorFactory {
    private final Map<String, SalaryCalculator> calculators;

    SalaryCalculatorFactory(HrSalaryCalculator hr, ItSalaryCalculator it) {
        this.calculators = Map.of("hr", hr, "it", it);
    }

    SalaryCalculator get(String department) {
        if (department == null) throw new IllegalArgumentException("department is required");
        SalaryCalculator calculator = calculators.get(department.toLowerCase(Locale.ROOT));
        if (calculator == null) throw new IllegalArgumentException("Unsupported department");
        return calculator;
    }
}
```

Each calculator is a Spring bean implementing the interface. Use `BigDecimal` for monetary values; define scale and rounding in the business rule.

### Task 6: RestTemplate
```java
String url = "http://id-service/ids";
HttpHeaders headers = new HttpHeaders();
headers.setBearerAuth(token);
HttpEntity<Void> request = new HttpEntity<>(headers);

ResponseEntity<List<String>> response = restTemplate.exchange(
        url,
        HttpMethod.GET,
        request,
        new ParameterizedTypeReference<List<String>>() {}
);
List<String> ids = response.getBody();
```

Inject a centrally configured `RestTemplate` rather than constructing one per call. Configure connect/read timeouts, TLS, connection pooling, error handling and observability. `ParameterizedTypeReference` preserves the generic response type; raw `List.class` loses that type information. For new Spring applications, evaluate `RestClient` or `WebClient` according to the required execution model.

### Task 7: Feign Client
```java
@FeignClient(name = "id-service", url = "${id.service.url}")
interface IdServiceClient {
    @GetMapping("/ids")
    List<String> getIds();
}
```

Enable scanning with `@EnableFeignClients`. Configure connection/read timeouts, authentication, error decoding, bounded retries only for safe operations, circuit breaking and metrics. Keep the client interface as a transport contract; do not put business logic in it.

### Task 8: Reverse String Keeping Spaces - TODAY Q
```java
static String reverseKeepSpaces(String input) {
    Objects.requireNonNull(input, "input");
    int[] codePoints = input.codePoints().toArray();
    int left = 0, right = codePoints.length - 1;
    while (left < right) {
        if (codePoints[left] == ' ') { left++; continue; }
        if (codePoints[right] == ' ') { right--; continue; }
        int temp = codePoints[left];
        codePoints[left] = codePoints[right];
        codePoints[right] = temp;
        left++;
        right--;
    }
    return new String(codePoints, 0, codePoints.length);
}
// Input "I Am Aniket": preserve ASCII spaces at zero-based indexes 1 and 4
```

---

**END OF DOCUMENT - Total 101 + 30 Future = 131 Questions in Single File**
**Missing: 7 interviews from Nov 26-Dec 9 - transcripts not found - upload to make it 100% complete**


---

# SECTION 5: SENIOR / LEAD / ARCHITECT INTERVIEW GAP ANALYSIS

**Purpose:** Add commonly tested topics that are absent or only lightly covered in the existing interview notes. These are additional preparation questions, not claims that every interviewer will ask every question.

## Gap analysis

| Area | Existing coverage | Additional coverage added |
|---|---|---|
| API Gateway | API security and rate limiting | Gateway responsibilities, routing, filters, auth, aggregation, gateway vs load balancer |
| Load balancing | Feign/load-balanced client mentioned | L4/L7, algorithms, health checks, sticky sessions, failover |
| Traffic protection | Rate limiting/throttling mentioned | Token bucket, leaky bucket, concurrency limits, backpressure, quotas |
| Caching | Redis appears in expected topics | Cache-aside, write-through, invalidation, stampede, hot keys, consistency |
| JVM and memory | No dedicated coverage | Runtime areas, heap, stacks, metaspace, direct memory, OOM types |
| Garbage collection | No dedicated coverage | Generational GC, G1, ZGC, pause goals, diagnostics |
| Java concurrency model | volatile/atomics/locks covered | JMM, happens-before, safe publication, false sharing, deadlock |
| Production operations | Basic logs and UNIX commands | Structured logging, tracing, metrics, correlation IDs, incident diagnosis |
| Microservice architecture | Saga, circuit breaker and Kafka covered | Discovery, config, retries, bulkheads, outbox, CQRS, consistency |
| Database and performance | SQL tuning and locking covered | Connection pools, isolation anomalies, indexes, pagination, N+1 |
| API and security | JWT and OpenAPI covered | OAuth2/OIDC, CORS, CSRF, mTLS, secrets, API versioning |
| Design and architecture | Factory, Saga, modular monolith mentioned | SOLID, DDD, hexagonal architecture, CAP, SLOs, capacity planning |

**Numbering note:** Original questions remain 1–101. The 30 JD-based expected questions remain separately numbered inside their respective interview sections. New master questions below continue at 102.

**Question-level frequency note:** The labels below are qualitative preparation priorities based on common Senior Java/Lead/Architect interview patterns and the topics represented in the available interview material. Questions 102–151 are the additional senior-level gap-analysis bank, not verbatim transcript questions. These labels are not measured probabilities; see the [frequency and scenario guide](interview-frequency-and-scenarios.md) for topic-level priorities and scenario practice.

---

## 5.1 API Gateway, Load Balancing and Traffic Management

### 102. What is an API Gateway, and why is it used in a microservices architecture?

**Preparation priority:** Very frequently asked.

🎯 **Answer**

An API Gateway is the single managed entry point for client-to-service traffic. It routes requests to backend services and can provide cross-cutting capabilities such as authentication, authorization, TLS termination, rate limiting, request/response transformation, API version routing and observability.

It reduces client coupling to internal service topology. It is not a replacement for service-level authorization, validation or resilience.

🔍 **Depth**

- Routing: `/orders/**` to Order Service and `/payments/**` to Payment Service.
- Security: validate access tokens, enforce coarse-grained policies and propagate identity safely.
- Traffic controls: quotas, throttling, allow/deny lists and request-size limits.
- Resilience: timeouts, bounded retries where safe, circuit breaking and load shedding.
- Composition: aggregate multiple downstream responses when it genuinely simplifies client interaction.
- Observability: propagate trace context and attach gateway/request identifiers.
- Deployment: run multiple gateway instances behind an external load balancer; avoid a single gateway instance becoming a single point of failure.

A gateway should not become a place for business workflows, domain rules or long-running orchestration. Those belong in application services or dedicated workflow components.

💻 **Code**

Illustrative Spring Cloud Gateway route configuration:

```yaml
spring:
  cloud:
    gateway:
      routes:
        - id: order-service
          uri: http://order-service:8080
          predicates:
            - Path=/api/orders/**
          filters:
            - StripPrefix=1
        - id: payment-service
          uri: http://payment-service:8080
          predicates:
            - Path=/api/payments/**
          filters:
            - StripPrefix=1
```

Production configuration must also define authentication, timeouts, safe retry rules, request-size limits, metrics and health checks. Exact property names can vary by Spring Cloud release train.

⚠️ **Trap**

- Gateway authentication does not mean every backend endpoint can trust arbitrary forwarded headers.
- Do not blindly retry non-idempotent POST requests.
- Gateway aggregation can increase latency and couple otherwise independent services.
- A gateway is not the same thing as a load balancer.

📖 **Remember:** Gateway = policy and API entry point; load balancer = distribute traffic across healthy instances.

▶ **Follow-up:** How would you deploy a highly available gateway and prevent it from becoming a bottleneck?

### 103. API Gateway vs Load Balancer: what is the difference?

**Preparation priority:** Very frequently asked.

🎯 **Answer**

A load balancer distributes traffic across multiple targets. An API Gateway understands API-level concerns such as routes, authentication, quotas, transformations and policies. They can be deployed together.

🔍 **Depth**

| Dimension | Load balancer | API Gateway |
|---|---|---|
| Primary purpose | Traffic distribution | API access and policy management |
| Typical routing | IP, port, host, path, target health | API route, method, path, headers, version |
| Security | TLS termination, network controls | Token validation, API authorization policies |
| Traffic control | Connection/request distribution | Per-client quotas and API throttling |
| Transformation | Usually limited | Header/path/body transformation may be supported |
| Backend awareness | Target groups/instances | Service routes and API contracts |

L4 load balancing works at transport level (TCP/UDP); L7 load balancing understands application protocols such as HTTP and can route using host/path/header information.

💻 **Code**

Typical request path:

```text
Client
  -> DNS
  -> External L7 Load Balancer
  -> API Gateway instances
  -> Internal service discovery/load balancing
  -> Service instances
```

⚠️ **Trap**

Do not assume every cloud load balancer is L4. Many providers offer both L4 and L7 products. State the layer and routing behavior rather than relying on product names.

📖 **Remember:** A load balancer answers “which healthy instance?”; a gateway also answers “which API policy and backend route?”

▶ **Follow-up:** Where should TLS terminate, and when would end-to-end TLS be required?

### 104. Explain load-balancing algorithms and how you would select one.

**Preparation priority:** Frequently asked.

🎯 **Answer**

Common algorithms include round robin, weighted round robin, least connections, weighted least connections, random, IP hash and consistent hashing. Selection depends on request cost, connection duration, session requirements and target capacity.

🔍 **Depth**

- Round robin: simple distribution; assumes targets are broadly similar.
- Weighted round robin: allocate more traffic to higher-capacity instances.
- Least connections: useful when request/connection durations vary.
- Least response time: considers observed latency, but requires careful measurement and can oscillate.
- IP hash/sticky sessions: can preserve affinity but reduce even distribution and complicate failover.
- Consistent hashing: useful for partition/key affinity and minimizing remapping when nodes change.

Health checks must remove unhealthy targets. Readiness should indicate whether an instance can serve traffic; liveness should indicate whether it needs restart. A process being alive does not prove it is ready.

💻 **Code**

A simplified weighted selection illustration:

```java
record Target(String name, int weight) {
    Target {
        Objects.requireNonNull(name, "name");
        if (weight <= 0) throw new IllegalArgumentException("weight must be positive");
    }
}

static Target select(List<Target> targets, long ticket) {
    if (targets == null || targets.isEmpty()) {
        throw new IllegalArgumentException("targets must not be empty");
    }
    long total = 0;
    for (Target target : targets) {
        Objects.requireNonNull(target, "target");
        total = Math.addExact(total, target.weight());
    }
    long slot = Math.floorMod(ticket, total);
    for (Target target : targets) {
        slot -= target.weight();
        if (slot < 0) return target;
    }
    throw new IllegalStateException("Unreachable");
}
```

This demonstrates weighted selection only. It validates positive weights and uses long arithmetic to avoid int overflow. A production balancer also needs health state, concurrency safety, dynamic membership, unbiased/randomized ticket generation and metrics.

⚠️ **Trap**

Sticky sessions can hide poor stateless design and make scaling/failover harder. Prefer stateless services with shared durable state unless affinity is justified.

📖 **Remember:** Algorithm choice follows workload characteristics, not fashion.

▶ **Follow-up:** How do you prevent a newly recovered instance from receiving a sudden traffic spike?

### 105. Explain rate limiting, throttling, quotas and concurrency limiting.

**Preparation priority:** Very frequently asked.

🎯 **Answer**

Rate limiting controls how many requests a client can make in a time window. Throttling slows or rejects excess traffic. A quota limits consumption over a longer period, while concurrency limiting caps simultaneous in-flight work.

🔍 **Depth**

- Rate limit: 100 requests/minute per API key.
- Quota: 1 million calls/month per tenant.
- Concurrency limit: at most 30 concurrent expensive report requests.
- Backpressure: signal producers to slow down when consumers cannot keep up.
- Load shedding: reject low-priority work before the system becomes unstable.

Common algorithms:

1. Fixed window: cheap, but boundary bursts can nearly double the effective rate.
2. Sliding log: accurate, but storage-heavy.
3. Sliding-window counter: approximate and efficient.
4. Token bucket: permits controlled bursts while enforcing an average refill rate.
5. Leaky bucket: smooths output at a controlled rate.

Use atomic Redis scripts or a dedicated rate-limit service for distributed enforcement. Define the key carefully: tenant, API key, user, IP or a combination. Return HTTP 429 and optionally `Retry-After`.

💻 **Code**

Token bucket logic for a single process (not a distributed implementation):

```java
final class TokenBucket {
    private final long capacity;
    private final double tokensPerNano;
    private double tokens;
    private long lastRefillNanos;

    TokenBucket(long capacity, double tokensPerSecond) {
        if (capacity <= 0 || capacity > 9_007_199_254_740_992L
                || !Double.isFinite(tokensPerSecond) || tokensPerSecond <= 0) {
            throw new IllegalArgumentException("capacity and finite refill rate must be positive and exactly representable");
        }
        this.capacity = capacity;
        this.tokensPerNano = tokensPerSecond / 1_000_000_000.0;
        this.tokens = capacity;
        this.lastRefillNanos = System.nanoTime();
    }

    synchronized boolean tryAcquire() {
        long now = System.nanoTime();
        long elapsed = Math.max(0, now - lastRefillNanos);
        tokens = Math.min(capacity, tokens + elapsed * tokensPerNano);
        lastRefillNanos = now;

        if (tokens < 1.0) return false;
        tokens -= 1.0;
        return true;
    }
}
```

⚠️ **Trap**

A synchronized in-memory limiter is per JVM. With 10 replicas, each replica can independently allow the full limit. Distributed limits need shared atomic state or gateway-level enforcement.

📖 **Remember:** 429 = caller exceeded a policy; 503 = service temporarily cannot serve, which is a different condition.

▶ **Follow-up:** How would you make a Redis token bucket atomic and resilient to Redis failure?

### 106. How do you design caching in a Spring Boot microservice?

**Preparation priority:** Very frequently asked.

🎯 **Answer**

Caching stores reusable data closer to the caller to reduce latency and backend load. I choose the cache based on data ownership, freshness requirements, access patterns, invalidation strategy and failure behavior.

🔍 **Depth**

- Local cache (Caffeine): very low latency, per-instance state, eventual inconsistency between replicas.
- Distributed cache (Redis): shared state across replicas, network hop and operational dependency.
- Cache-aside: application checks cache, loads from DB on miss, then populates cache.
- Read-through: cache abstraction/provider loads data on miss.
- Write-through: write cache and backing store in a coordinated path.
- Write-behind: asynchronous persistence; higher complexity and potential data-loss window.
- TTL: bounds staleness but does not guarantee immediate invalidation.
- Negative caching: cache known misses briefly to reduce repeated expensive lookups.

Use cache keys that include tenant and relevant query dimensions. Avoid caching sensitive data without appropriate access isolation and encryption controls.

💻 **Code**

```java
@Service
class ProductService {
    private final ProductRepository repository;

    ProductService(ProductRepository repository) {
        this.repository = repository;
    }

    @Cacheable(cacheNames = "products", key = "#id")
    public Product findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Product not found"));
    }

    @CacheEvict(cacheNames = "products", key = "#product.id")
    public Product update(Product product) {
        return repository.save(product);
    }
}
```

Enable caching with `@EnableCaching` and configure the cache provider, TTL, serialization and metrics explicitly. In production, consider transaction timing: method-level cache advice may evict before the surrounding database transaction commits, depending on advisor ordering. For strict after-commit invalidation, publish an event in the transaction and handle it with `@TransactionalEventListener(phase = AFTER_COMMIT)`, or use an outbox when invalidation must survive process failure. The consumer must be retryable and idempotent.

⚠️ **Trap**

Spring cache annotations are proxy-based by default. Self-invocation within the same bean can bypass the proxy and therefore bypass caching. Mutable cached objects can also be accidentally modified by callers.

📖 **Remember:** Cache-aside is simple; invalidation and consistency are the hard parts.

▶ **Follow-up:** What happens when 50,000 requests simultaneously miss the same cache key?

### 107. What are cache stampede, cache penetration and hot-key problems?

**Preparation priority:** Frequently asked.

🎯 **Answer**

- Stampede: many requests rebuild the same expired/missing key simultaneously.
- Penetration: repeated requests for keys that do not exist bypass the cache and hit the database.
- Hot key: one key receives disproportionate traffic and overloads a cache shard or backend.

🔍 **Depth**

Mitigations:

- Stampede: per-key single-flight locking, request coalescing, refresh-ahead, randomized TTL, stale-while-revalidate.
- Penetration: short-lived negative caching, input validation, Bloom filter where appropriate.
- Hot key: local near-cache, replication, request coalescing, key sharding or precomputed response.
- Avoid synchronized global locks that serialize unrelated keys.
- Apply bounded wait time and fallback behavior when the lock/cache is unavailable.

💻 **Code**

A simple single-process request coalescing pattern can use `ConcurrentHashMap<K, CompletableFuture<V>>`. In a multi-replica deployment, it only coalesces requests within one JVM; distributed coordination needs a carefully designed shared lock or cache refresh mechanism.

⚠️ **Trap**

A distributed lock is not automatically safe because it exists in Redis. Use unique lock ownership tokens, bounded leases and safe release; account for pauses and lease expiry. Do not let lock failure block all reads indefinitely.

📖 **Remember:** Randomized TTL reduces synchronized expiry; it does not solve every stampede.

▶ **Follow-up:** Would you serve stale data when Redis or the database is unavailable? Explain by data criticality.

### 108. How do you handle cache consistency and invalidation?

**Preparation priority:** Frequently asked.

🎯 **Answer**

There is no universal cache consistency strategy. The right choice depends on whether stale reads are acceptable and whether the cache is authoritative or derived.

🔍 **Depth**

- DB-first then cache eviction: avoids publishing cache data before commit, but a race can refill stale data between DB commit and eviction.
- Cache update after DB commit: can still fail after the DB succeeds; use retry/outbox/event-driven invalidation where needed.
- Versioned keys: reduce stale overwrite races by including entity version.
- TTL: provides a maximum age bound, not strong consistency.
- Event-driven invalidation: consumers must be idempotent and tolerate duplicate/out-of-order events.
- For financial balances or authorization decisions, do not rely on a loosely consistent cache as the source of truth.

💻 **Code**

A safe conceptual write path:

```text
BEGIN DB TRANSACTION
  update product and increment version
COMMIT
publish ProductUpdated(productId, version) through outbox
consumer evicts product cache if event version is newer
```

⚠️ **Trap**

“Update DB, then Redis” is a dual write. A process crash between the two writes can leave stale cache state. The transactional outbox closes the DB/event publication gap, but cache consumers still need idempotency.

📖 **Remember:** Define the consistency contract before choosing the cache pattern.

▶ **Follow-up:** When would you avoid caching entirely?

---

## 5.2 JVM Memory, Garbage Collection and Java Memory Model

### 109. Explain JVM runtime memory areas.

**Preparation priority:** Very frequently asked.

🎯 **Answer**

The JVM specification describes runtime data areas including the heap, per-thread JVM stacks, method area, run-time constant pools, native method stacks and the program counter register. HotSpot implements these concepts using concrete structures such as heap generations/regions and Metaspace.

🔍 **Depth**

- Heap: objects and arrays; shared across threads; managed by GC.
- Java stack: per-thread frames, local variables, operand stacks and method invocation state.
- Metaspace: HotSpot native-memory area for class metadata; replaced PermGen in JDK 8.
- Code cache: compiled native code generated by the JIT.
- Direct/native memory: off-heap allocations, direct buffers, JNI and native libraries.
- PC register: per-thread current JVM instruction position (conceptual behavior differs for native execution).

A static reference does not mean the referenced object is stored in Metaspace. The class metadata is associated with the class; static fields/references are managed according to JVM implementation and heap semantics.

💻 **Code**

Useful runtime inspection:

```bash
jcmd <pid> VM.flags
jcmd <pid> GC.heap_info
jcmd <pid> VM.native_memory summary
jcmd <pid> Thread.print
```

Native Memory Tracking must be enabled at JVM startup to provide its detailed accounting.

⚠️ **Trap**

Do not say “all objects are on stack” or “static variables live in Metaspace” as a universal rule. Escape analysis and scalar replacement may eliminate allocations; implementation details vary.

📖 **Remember:** Heap is shared; each Java thread has its own stack.

▶ **Follow-up:** How would you investigate an OutOfMemoryError when heap usage is normal?

### 110. Heap vs stack vs Metaspace vs direct memory.

**Preparation priority:** Very frequently asked.

🎯 **Answer**

Heap holds Java objects; stack holds per-thread execution frames; Metaspace holds class metadata in HotSpot; direct memory is native memory outside the Java heap.

🔍 **Depth**

| Area | Typical failure | Common diagnostic |
|---|---|---|
| Heap | `OutOfMemoryError: Java heap space` | Heap dump, GC logs |
| Java stack | `StackOverflowError`, native-thread resource failures | Thread dump, stack size, recursion |
| Metaspace | `OutOfMemoryError: Metaspace` | Class loading/unloading, classloader retention |
| Direct/native | Direct buffer or native allocation OOM | NMT, OS/container metrics, native tools |
| Native threads | Unable to create native thread | Thread count, process limits, memory |

💻 **Code**

Example JVM options for investigation:

```bash
-Xms2g -Xmx2g
-XX:MaxMetaspaceSize=512m
-Xss1m
-XX:NativeMemoryTracking=summary
-Xlog:gc*:file=/var/log/app/gc.log:time,uptime,level,tags
```

These are examples, not recommended universal production values. Size them from workload, container limits and load tests.

⚠️ **Trap**

Increasing `-Xmx` can make a container exceed its memory limit because total process memory includes heap plus native memory, metaspace, stacks, code cache and other allocations.

📖 **Remember:** JVM heap sizing is not the same as container memory sizing.

▶ **Follow-up:** How do you set `-Xmx` safely in Kubernetes?

### 111. Explain garbage collection and generational hypothesis.

**Preparation priority:** Very frequently asked.

🎯 **Answer**

Garbage collection reclaims memory occupied by objects that are no longer reachable from GC roots. Generational collectors exploit the observation that many objects become unreachable young, while a smaller fraction survive longer.

🔍 **Depth**

- GC roots include live thread stacks/registers, static references as applicable, JNI references and other VM roots.
- Young generation collection reclaims short-lived objects.
- Surviving objects may be promoted/aged into older regions.
- Reachability, not scope or whether a variable “looks unused” in source code, determines liveness.
- Reference types (`SoftReference`, `WeakReference`, `PhantomReference`) have specialized semantics; they are not substitutes for lifecycle design.

💻 **Code**

```java
List<byte[]> retained = new ArrayList<>();
for (int i = 0; i < 100; i++) {
    retained.add(new byte[1024 * 1024]); // still reachable
}
// GC cannot reclaim these arrays while retained remains reachable.
```

⚠️ **Trap**

Calling `System.gc()` is only a request/hint and is not a reliable production memory-management strategy. Finalization is deprecated for removal; do not build resource cleanup around finalizers. Use try-with-resources for closeable resources.

📖 **Remember:** GC reclaims unreachable memory; it does not close sockets, files or database connections for you.

▶ **Follow-up:** What is the difference between minor, mixed and full GC in G1?

### 112. Compare Serial, Parallel, G1, ZGC and Shenandoah collectors.

**Preparation priority:** Frequently asked.

🎯 **Answer**

Collectors trade throughput, pause time, CPU overhead and heap size. The right collector is workload- and JDK-dependent; benchmark with production-like allocation and latency patterns.

🔍 **Depth**

- Serial: simple, single-threaded GC; suitable for small heaps or constrained environments.
- Parallel: throughput-oriented, uses multiple GC threads; pauses can be longer.
- G1: region-based, balanced throughput and predictable pause goals; default on many HotSpot server configurations since JDK 9.
- ZGC: low-latency collector designed for very short pauses and large heaps; capabilities and generational mode vary by JDK release.
- Shenandoah: concurrent low-pause collector available in supported OpenJDK distributions; support depends on vendor/build.

Version notes:
- JDK 17: ZGC was non-generational; Generational ZGC was not yet generally available.
- JDK 21: Generational ZGC became a production feature (JEP 439).
- JDK 25: check the exact vendor build and release documentation for collector availability and defaults; do not assume every distribution exposes identical options.

💻 **Code**

```bash
# G1 with a pause-time goal (goal, not guarantee)
-XX:+UseG1GC -XX:MaxGCPauseMillis=200

# ZGC selection (verify supported options on the target JDK)
-XX:+UseZGC
```

⚠️ **Trap**

A pause-time target is not a hard real-time guarantee. Do not switch collectors based only on a single GC metric.

📖 **Remember:** Choose based on measured p95/p99 latency, throughput, allocation rate and memory headroom.

▶ **Follow-up:** Which GC metrics would you alert on?

### 113. How do you troubleshoot a Java memory leak?

**Preparation priority:** Very frequently asked.

🎯 **Answer**

A memory leak occurs when objects remain reachable even though the application no longer needs them. The heap may grow over time, old-generation occupancy may not fall after GC, and eventually the process can fail.

🔍 **Depth**

Investigation sequence:

1. Confirm whether heap, native memory, direct buffers or thread count is growing.
2. Capture time-series metrics and GC logs.
3. Take heap dumps at comparable load points.
4. Compare retained heap and dominator trees.
5. Inspect GC roots and paths to retained objects.
6. Identify ownership bug: static collection, unbounded cache, listener not removed, ThreadLocal, classloader, queue, session or callback retention.
7. Fix lifecycle/bounds and validate with a soak test.

Useful tools: Java Flight Recorder (JFR), Java Mission Control (JMC), `jcmd`, heap dump analyzers such as Eclipse MAT, and Native Memory Tracking.

💻 **Code**

A classic leak pattern:

```java
class EventRegistry {
    private static final List<Object> LISTENERS = new ArrayList<>();

    static void register(Object listener) {
        LISTENERS.add(listener); // no unregister; static list retains objects
    }
}
```

A lifecycle-aware alternative uses explicit registration handles or a bounded registry and removes listeners when subscriptions end.

⚠️ **Trap**

High allocation rate is not necessarily a leak. A leak is about unintended retention. A heap dump is sensitive data: protect access and retention.

📖 **Remember:** Find the retaining path, not merely the class with the largest allocation count.

▶ **Follow-up:** How would you distinguish a Java heap leak from native-memory growth?

### 114. What are common OutOfMemoryError types and how do you diagnose them?

**Preparation priority:** Very frequently asked.

🎯 **Answer**

`OutOfMemoryError` has multiple causes: heap exhaustion, Metaspace exhaustion, inability to create native threads, direct-buffer exhaustion or GC overhead limit.

🔍 **Depth**

- `Java heap space`: retained heap or allocation burst.
- `GC overhead limit exceeded`: GC spends excessive time reclaiming very little memory; a symptom, not root cause.
- `Metaspace`: class metadata growth, often classloader leaks or dynamic class generation.
- `unable to create native thread`: thread explosion, OS limits or insufficient native memory.
- `Direct buffer memory`: off-heap direct buffer pressure.
- Container OOM kill: process may be killed by the OS without a Java OOME or heap dump.

💻 **Code**

Useful diagnostic flags:

```bash
-XX:+HeapDumpOnOutOfMemoryError
-XX:HeapDumpPath=/var/dumps
-XX:+ExitOnOutOfMemoryError
```

Use an appropriate writable persistent volume and secure dump files. `ExitOnOutOfMemoryError` is a deliberate restart policy choice, not a substitute for diagnosis.

⚠️ **Trap**

Do not automatically increase heap. First identify which memory pool or OS resource is exhausted.

📖 **Remember:** Java OOME and Kubernetes `OOMKilled` are different failure modes.

▶ **Follow-up:** How do you diagnose a pod killed with exit code 137?

### 115. Explain the Java Memory Model (JMM).

**Preparation priority:** Very frequently asked.

🎯 **Answer**

The Java Memory Model defines the rules for visibility and ordering of memory operations across threads. It specifies when one thread's writes become visible to another and which reorderings are legal.

🔍 **Depth**

Key concepts:

- Atomicity: an operation appears indivisible (not guaranteed for compound operations such as `count++`).
- Visibility: one thread observes another thread's writes.
- Ordering: constraints that prevent unsafe reordering.
- Happens-before: a formal ordering relationship; if A happens-before B, A's effects are visible to B.
- Synchronization actions: monitor unlock/lock, volatile write/read, thread start/join and concurrency utilities establish ordering guarantees.

Examples:
- Unlocking a monitor happens-before a subsequent lock on the same monitor.
- A volatile write happens-before a subsequent read of that same volatile field.
- Actions before `Thread.start()` happen-before actions in the started thread.
- Actions in a thread happen-before another thread successfully returns from `join()` on it.

💻 **Code**

```java
class Config {
    private volatile boolean ready;
    private int value;

    void initialize() {
        value = 42;
        ready = true; // volatile write
    }

    int read() {
        if (ready) {  // volatile read
            return value; // guaranteed to see 42 after observing ready=true
        }
        return -1;
    }
}
```

⚠️ **Trap**

`volatile` does not make `value++` atomic. It also does not make arbitrary multi-field invariants thread-safe.

📖 **Remember:** Think in terms of happens-before, not “the CPU will probably flush memory.”

▶ **Follow-up:** Why is double-checked locking safe only when the instance reference is volatile?

### 116. What is safe publication? How do you make an object visible safely to other threads?

**Preparation priority:** Frequently asked.

🎯 **Answer**

Safe publication ensures another thread cannot observe a partially constructed object or stale state. Use final fields correctly, static initialization, volatile references, synchronized handoff, or concurrency utilities.

🔍 **Depth**

- Do not let `this` escape from a constructor.
- Immutable objects with properly initialized final fields have special JMM guarantees.
- Publish through a volatile field, lock-protected field, concurrent collection, or properly initialized static field.
- A thread-safe collection does not automatically make mutable objects stored inside it thread-safe.

💻 **Code**

```java
final class ServiceConfig {
    final String endpoint;
    final int timeoutMillis;

    ServiceConfig(String endpoint, int timeoutMillis) {
        this.endpoint = Objects.requireNonNull(endpoint);
        this.timeoutMillis = timeoutMillis;
    }
}

class ConfigHolder {
    private volatile ServiceConfig config;

    void publish(ServiceConfig value) {
        config = value;
    }

    ServiceConfig current() {
        return config;
    }
}
```

⚠️ **Trap**

A final reference does not make the referenced mutable object immutable. Deep immutability requires defensive copying or immutable nested values.

📖 **Remember:** Construction and publication are separate concerns.

▶ **Follow-up:** Is `final List<String>` thread-safe?

### 117. Explain deadlock, livelock and starvation. How do you investigate them?

**Preparation priority:** Very frequently asked.

🎯 **Answer**

- Deadlock: threads wait permanently for locks held by each other.
- Livelock: threads keep reacting but make no useful progress.
- Starvation: a thread repeatedly fails to obtain CPU time or a required resource.

🔍 **Depth**

Prevent deadlocks with global lock ordering, smaller critical sections, timed lock acquisition, avoiding external calls while holding locks, and reducing nested locks. Use thread dumps and look for `BLOCKED`, `WAITING`, lock ownership and deadlock reports.

💻 **Code**

```java
private static final Object TIE_LOCK = new Object();

static void withBothLocks(Object first, Object second, Runnable action) {
    Objects.requireNonNull(first);
    Objects.requireNonNull(second);
    Objects.requireNonNull(action);

    if (first == second) {
        synchronized (first) { action.run(); }
        return;
    }

    int firstHash = System.identityHashCode(first);
    int secondHash = System.identityHashCode(second);
    if (firstHash < secondHash) {
        synchronized (first) { synchronized (second) { action.run(); } }
    } else if (firstHash > secondHash) {
        synchronized (second) { synchronized (first) { action.run(); } }
    } else {
        synchronized (TIE_LOCK) {
            synchronized (first) { synchronized (second) { action.run(); } }
        }
    }
}
```

All callers acquiring the same object pairs must follow this convention. A stable, unique domain lock-order key is usually easier to reason about. This is an illustration, not a substitute for transaction-level concurrency control.

⚠️ **Trap**

Adding more threads often worsens contention and does not fix deadlock. Do not diagnose only from CPU usage; deadlocked threads may consume almost no CPU.

📖 **Remember:** Thread dump first; identify owner, waiter and lock-order cycle.

▶ **Follow-up:** What is the difference between `BLOCKED`, `WAITING` and `TIMED_WAITING`?

### 118. What are ThreadLocal leaks, and how do you prevent them?

**Preparation priority:** Frequently asked.

🎯 **Answer**

ThreadLocal stores values per thread. In pooled-thread environments, a worker thread can outlive a request, so values can remain associated with a reused thread unless removed.

🔍 **Depth**

Typical risks include request context, security context, tenant ID, tracing context and large per-thread buffers. Always clean up in `finally`, or use framework-managed context propagation.

💻 **Code**

```java
private static final ThreadLocal<String> TENANT = new ThreadLocal<>();

void handle(String tenantId) {
    try {
        TENANT.set(tenantId);
        processRequest();
    } finally {
        TENANT.remove();
    }
}
```

⚠️ **Trap**

ThreadLocal is not automatically propagated to asynchronous tasks or virtual threads. Context propagation must be explicit or framework-supported.

📖 **Remember:** Set and remove in the same lifecycle boundary.

▶ **Follow-up:** How would you propagate tracing and security context through `CompletableFuture`?

### 119. Explain false sharing and how to reduce it.

**Preparation priority:** Role/depth dependent.

🎯 **Answer**

False sharing occurs when independent variables used by different CPU cores occupy the same cache line. Cache-coherence traffic causes performance degradation even though threads do not logically share the variables.

🔍 **Depth**

It is a hardware-level performance issue. Diagnose with profiling and benchmarks; do not assume every contention problem is false sharing. Padding, data layout changes, batching or `@Contended` (with JVM/module/access constraints) may help.

💻 **Code**

There is no portable Java guarantee that arbitrary fields occupy separate cache lines. A benchmark should use JMH and compare layouts under realistic contention.

⚠️ **Trap**

Do not add padding without evidence. It increases memory footprint and can make locality worse.

📖 **Remember:** Measure cache contention; do not infer it from source code alone.

▶ **Follow-up:** What does JMH protect you from when benchmarking concurrency?

---

## 5.3 Java Runtime, Threads and Performance

### 120. How do platform threads differ from virtual threads in Java 21?

**Preparation priority:** Very frequently asked.

🎯 **Answer**

Platform threads are typically mapped to operating-system threads. Virtual threads are lightweight JVM-managed threads that allow a large number of blocking-style tasks to be expressed without requiring one OS thread per task.

🔍 **Depth**

- Java 21 virtual threads are a finalized feature (JEP 444).
- They are suitable for high-concurrency, mostly I/O-bound workloads.
- They do not make CPU-bound work faster; CPU parallelism remains limited by available cores.
- Use one virtual thread per task rather than pooling virtual threads.
- Avoid using thread-local state as an unbounded resource in very high virtual-thread counts.
- Monitor pinning and blocking behavior on the exact JDK and libraries.

Version note: JDK 21 had pinning concerns around blocking while holding intrinsic monitors/native frames. Later JDK releases have continued to improve virtual-thread behavior; do not repeat JDK 21 limitations as universal facts for JDK 25.

💻 **Code**

```java
try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
    List<Future<String>> futures = urls.stream()
            .map(url -> executor.submit(() -> httpCall(url)))
            .toList();

    for (Future<String> future : futures) {
        System.out.println(future.get());
    }
}
```

⚠️ **Trap**

Virtual threads do not replace connection-pool limits, downstream concurrency limits, timeouts or backpressure. A million virtual threads can still overwhelm a database.

📖 **Remember:** Cheap threads do not mean unlimited downstream capacity.

▶ **Follow-up:** Would you use virtual threads for CPU-heavy image processing?

### 121. What is structured concurrency, and what is its status across JDK versions?

**Preparation priority:** Role/depth dependent.

🎯 **Answer**

Structured concurrency treats related concurrent tasks as one logical unit with a clear lifetime, cancellation and error-handling boundary. It makes parent/child task relationships easier to reason about.

🔍 **Depth**

The API has been previewed across multiple JDK releases. Do not present it as a stable, finalized Java 21 API. Check the exact JDK release and preview status before using it. In Java 21, it was a preview feature (JEP 453); later JDKs continued preview iterations. JDK 25 status must be verified against the exact release documentation before describing it as final.

💻 **Code**

Use standard `ExecutorService`/`Future` patterns where preview APIs are not permitted. If using a preview API, compile and run with the matching `--enable-preview` flag and matching JDK release.

⚠️ **Trap**

Do not confuse structured concurrency with `CompletableFuture`; they address related but different concurrency composition models.

📖 **Remember:** Always label preview APIs and the JDK release in an interview answer.

▶ **Follow-up:** How should sibling tasks be cancelled when one critical task fails?

### 122. How do you size thread pools and database connection pools?

**Preparation priority:** Very frequently asked.

🎯 **Answer**

Pool sizing should follow workload, CPU count, blocking time, downstream limits and measured queueing. An unbounded queue or unlimited thread creation can turn overload into memory exhaustion and latency collapse.

🔍 **Depth**

- CPU-bound pool: often near available processor count, then benchmark.
- I/O-bound pool: can be larger, but size against downstream capacity and blocking ratio.
- Database pool: total connections across all application replicas must fit database capacity.
- Queue: bounded queue gives a defined overload boundary.
- Rejection policy: fail fast, caller-runs (carefully), or shed low-priority work.
- Use timeouts for queue wait, connection acquisition and downstream calls.

💻 **Code**

```java
int cpu = Runtime.getRuntime().availableProcessors();

ThreadPoolExecutor executor = new ThreadPoolExecutor(
        cpu,
        cpu * 2,
        30, TimeUnit.SECONDS,
        new ArrayBlockingQueue<>(500),
        Executors.defaultThreadFactory(),
        new ThreadPoolExecutor.AbortPolicy()
);
```

This is an example configuration only. Select values from load testing and operational limits.

⚠️ **Trap**

A 20-connection pool on 10 replicas can create 200 DB connections. Always calculate fleet-wide capacity.

📖 **Remember:** Pool size, queue size and timeout form one capacity-control design.

▶ **Follow-up:** What metrics reveal pool saturation?

### 123. Explain JIT compilation, warm-up and escape analysis.

**Preparation priority:** Role/depth dependent.

🎯 **Answer**

The JVM starts by interpreting bytecode and may compile hot code paths into optimized machine code. The JIT uses runtime profiling to optimize frequently executed methods. Escape analysis can enable optimizations such as scalar replacement and lock elimination.

🔍 **Depth**

- Tiered compilation balances startup and peak throughput.
- Warm-up affects benchmark validity.
- Deoptimization can occur when assumptions become invalid.
- Inlining and profile-guided optimization can make microbenchmarks misleading.
- JIT behavior is implementation-specific; HotSpot details should not be generalized to every JVM.

💻 **Code**

Use JMH for microbenchmarks rather than `System.nanoTime()` around a single loop. Include warm-up iterations, measurement iterations, forks and realistic state.

⚠️ **Trap**

Do not claim an object is always allocated on the stack because escape analysis exists. The JVM may eliminate an allocation; it is not a source-level guarantee.

📖 **Remember:** Benchmark steady state and startup separately.

▶ **Follow-up:** Why can dead-code elimination invalidate a benchmark?

### 124. What is the difference between `equals()` and `hashCode()` contracts?

**Preparation priority:** Very frequently asked.

🎯 **Answer**

If two objects are equal according to `equals`, they must return the same hash code. Unequal objects may share a hash code. Equality must be reflexive, symmetric, transitive and consistent, and return false for null.

🔍 **Depth**

Hash-based collections use hash to find a bucket and then equality to identify a key. Mutating fields used in equality/hash code after insertion can make a key unreachable in a HashMap.

💻 **Code**

```java
final class EmployeeKey {
    private final long id;

    EmployeeKey(long id) { this.id = id; }

    @Override
    public boolean equals(Object obj) {
        return this == obj || obj instanceof EmployeeKey other && id == other.id;
    }

    @Override
    public int hashCode() {
        return Long.hashCode(id);
    }
}
```

⚠️ **Trap**

The earlier transcript question about implementing only `hashCode()` is incomplete: HashMap uses `equals()` to distinguish keys within a bucket. If `equals()` is inherited from `Object`, distinct instances are not equal unless they are the same reference.

📖 **Remember:** Equal keys must have equal hash codes; hash collisions are legal.

▶ **Follow-up:** Why should fields used as map keys generally be immutable?

### 125. How do you choose between `synchronized`, `Lock`, atomics and concurrent collections?

**Preparation priority:** Very frequently asked.

🎯 **Answer**

Use the simplest primitive that correctly models the operation. `synchronized` is appropriate for simple critical sections; `Lock` offers timed/interruptible acquisition and conditions; atomics support lock-free single-variable operations; concurrent collections provide compound data-structure concurrency.

🔍 **Depth**

- AtomicInteger: atomic updates to one integer, not a multi-field transaction.
- LongAdder: high-contention counters; `sum()` is not an atomic snapshot during concurrent updates.
- ReentrantLock: timed lock, interruptible acquisition, multiple conditions.
- ConcurrentHashMap: concurrent operations; compound workflows may still need `compute`, `merge` or external coordination.
- StampedLock: optimistic reads for suitable read-heavy data; not reentrant and easier to misuse.

💻 **Code**

```java
ConcurrentHashMap<String, LongAdder> counts = new ConcurrentHashMap<>();

void record(String key) {
    counts.computeIfAbsent(key, ignored -> new LongAdder()).increment();
}
```

⚠️ **Trap**

“Lock-free” does not automatically mean faster. Contention, cache-line traffic, allocation and retry loops matter.

📖 **Remember:** Select the primitive based on the invariant you need to protect.

▶ **Follow-up:** Why can `LongAdder` be preferable to `AtomicLong` for high-contention metrics?

---

## 5.4 Logging, Monitoring, Tracing and Production Support

### 126. What is structured logging, and how would you design production logs?

**Preparation priority:** Frequently asked.

🎯 **Answer**

Structured logging emits machine-readable fields (typically JSON) rather than relying only on free-form strings. It makes logs searchable and supports aggregation, alerting and correlation.

🔍 **Depth**

Recommended fields:
- timestamp in UTC, severity, service, environment, version
- trace ID, span ID, request/correlation ID
- operation, route template, status code, duration
- safe tenant/customer reference where policy permits
- exception type and stack trace for unexpected failures

Never log passwords, access tokens, session cookies, full payment-card data, secrets or unnecessary personal data. Apply retention, access control, masking and sampling.

💻 **Code**

```java
log.info("Payment processed paymentId={} status={} durationMs={}",
        paymentId, status, durationMs);
```

Prefer structured encoder output in the logging framework rather than manually concatenating JSON strings.

⚠️ **Trap**

A correlation ID is not necessarily a distributed trace ID. Do not trust an arbitrary incoming ID without validation and length limits.

📖 **Remember:** Logs explain events; metrics quantify behavior; traces show cross-service paths.

▶ **Follow-up:** How would you correlate a request across Kafka and REST calls?

### 127. Explain the difference between logs, metrics and distributed traces.

**Preparation priority:** Very frequently asked.

🎯 **Answer**

- Logs: detailed event records.
- Metrics: numeric time-series measurements and aggregations.
- Traces: causal path of a request across services and dependencies.

🔍 **Depth**

Use metrics for alerting and trends (latency, traffic, errors, saturation). Use traces to find where distributed latency accumulates. Use logs for contextual diagnosis. Propagate W3C Trace Context where supported and link asynchronous messaging spans appropriately.

Avoid high-cardinality metric labels such as raw user IDs, order IDs or full URLs. Use route templates and bounded dimensions.

💻 **Code**

A typical trace context propagation path:

```text
HTTP request -> Gateway span
  -> Order Service span
      -> Kafka producer span
          -> Kafka consumer span
              -> Inventory Service span
```

⚠️ **Trap**

Sampling means not every request has a retained trace. Keep metrics and logs useful independently of traces.

📖 **Remember:** Three pillars complement each other; none replaces the others.

▶ **Follow-up:** What would you put on a service golden dashboard?

### 128. What are RED and USE metrics? What is a service-level objective?

**Preparation priority:** Frequently asked.

🎯 **Answer**

RED focuses on Rate, Errors and Duration for request-driven services. USE focuses on Utilization, Saturation and Errors for resources. An SLI is a measured indicator; an SLO is the target for that indicator over a defined window.

🔍 **Depth**

Example SLO: 99.9% of eligible requests complete successfully within 300 ms over a rolling 30-day window. Define eligibility, success, latency boundary and measurement source precisely.

An error budget is the allowed unreliability implied by the SLO. It supports decisions about release risk and reliability investment.

💻 **Code**

Example calculations:
- Availability SLI = successful eligible requests / total eligible requests.
- p95 latency = 95th percentile of request duration.
- Error budget for 99.9% over 1,000,000 eligible requests = 1,000 failed requests.

⚠️ **Trap**

Averages hide tail latency. A service can have excellent average latency and poor p99 behavior.

📖 **Remember:** SLOs should represent user experience, not just infrastructure health.

▶ **Follow-up:** How would you define an SLO for an asynchronous Kafka workflow?

### 129. How do you troubleshoot a production latency spike?

**Preparation priority:** Very frequently asked.

🎯 **Answer**

Start by establishing scope and timeline, then correlate user-facing latency with service metrics, traces, logs, deployment changes and dependency health. Form hypotheses and validate them with evidence.

🔍 **Depth**

1. Check request rate, error rate and p50/p95/p99.
2. Compare affected endpoints, tenants, regions and versions.
3. Inspect CPU, heap, GC pauses, threads, queues and connection pools.
4. Inspect downstream latency, DNS, network and database query plans.
5. Check recent deploys, configuration changes and traffic shifts.
6. Mitigate safely: rollback, reduce load, disable noncritical work or scale within dependency capacity.
7. Record timeline, root cause, contributing factors and prevention actions.

💻 **Code**

Useful commands:

```bash
jcmd <pid> Thread.print
jcmd <pid> GC.heap_info
jcmd <pid> JFR.start name=incident settings=profile duration=120s filename=/tmp/incident.jfr
```

Check command availability and permissions on the deployed JDK.

⚠️ **Trap**

Do not restart every pod immediately; that can destroy evidence and amplify load on dependencies. Capture diagnostics when safe.

📖 **Remember:** Diagnose the bottleneck before scaling the tier that is already overloaded.

▶ **Follow-up:** What if p99 latency rises but CPU remains low?

---

## 5.5 Distributed Systems, Resilience and Data Consistency

### 130. Explain service discovery and client-side vs server-side load balancing.

**Preparation priority:** Frequently asked.

🎯 **Answer**

Service discovery maps a logical service name to healthy instances. Client-side balancing selects an instance in the caller; server-side balancing sends traffic to a load balancer that selects the target.

🔍 **Depth**

Discovery can be DNS-based, registry-based or platform-native (for example Kubernetes Services). Consider DNS caching, endpoint propagation delay, health status, zone awareness and graceful deregistration.

💻 **Code**

```text
Client-side:
Order Service -> registry/DNS -> choose Inventory instance

Server-side:
Order Service -> internal load balancer -> Inventory instance
```

⚠️ **Trap**

Service discovery does not guarantee that an instance is ready to serve. Combine discovery with health checks, timeouts and graceful shutdown.

📖 **Remember:** Discovery answers “where”; load balancing answers “which one now?”

▶ **Follow-up:** How does Kubernetes Service discovery work inside a cluster?

### 131. How should retries, timeouts, circuit breakers and bulkheads work together?

**Preparation priority:** Very frequently asked.

🎯 **Answer**

Timeouts bound waiting. Retries handle selected transient failures. Circuit breakers stop repeated calls to a failing dependency. Bulkheads isolate resource pools so one dependency cannot consume all capacity.

🔍 **Depth**

- Set an end-to-end deadline and allocate smaller downstream budgets.
- Retry only transient errors and only when the operation is idempotent or protected by an idempotency key.
- Use exponential backoff with jitter and a bounded attempt count.
- Avoid retries at every layer; multiplicative retries can overload a dependency.
- Circuit breakers need meaningful failure/slow-call thresholds and half-open probes.
- Bulkheads isolate threads, connections or concurrency per dependency.

💻 **Code**

Illustrative Resilience4j configuration:

```yaml
resilience4j:
  circuitbreaker:
    instances:
      inventory:
        slidingWindowSize: 20
        failureRateThreshold: 50
        waitDurationInOpenState: 10s
  timelimiter:
    instances:
      inventory:
        timeoutDuration: 2s
```

Exact configuration and integration depend on the Resilience4j/Spring Boot versions in use.

⚠️ **Trap**

A retry around a non-idempotent payment operation can charge twice. A circuit breaker is not a replacement for timeout configuration.

📖 **Remember:** Deadline first, retry budget second, isolation always.

▶ **Follow-up:** How do you prevent retry storms during a regional outage?

### 132. Explain the transactional outbox pattern.

**Preparation priority:** Very frequently asked.

🎯 **Answer**

The outbox pattern atomically stores a business change and an event record in the same database transaction. A separate publisher reads the outbox and publishes events to a broker.

🔍 **Depth**

It solves the dual-write problem where a database commit succeeds but message publication fails, or vice versa. The publisher can use polling or CDC. Consumers must still be idempotent because duplicate delivery is possible.

💻 **Code**

```sql
BEGIN;

UPDATE orders
SET status = 'CONFIRMED'
WHERE id = :order_id;

INSERT INTO outbox_event(event_id, aggregate_id, event_type, payload, created_at)
VALUES (:event_id, :order_id, 'OrderConfirmed', :payload, CURRENT_TIMESTAMP);

COMMIT;
```

A publisher marks events as published or relies on CDC offsets. In the business transaction, verify that the expected aggregate update affected the intended row before inserting the outbox record; do not publish an event for a no-op or failed conditional update. Design indexes, retention, retries, poison-event handling and per-aggregate ordering explicitly.

⚠️ **Trap**

Outbox provides atomic persistence of state and event intent; it does not magically create end-to-end exactly-once effects.

📖 **Remember:** At-least-once publication plus idempotent consumption is a common reliable design.

▶ **Follow-up:** How would you partition and clean a high-volume outbox table?

### 133. Explain CQRS and when you would use it.

**Preparation priority:** Role/depth dependent.

🎯 **Answer**

Command Query Responsibility Segregation separates the write model (commands) from the read model (queries). It is useful when read and write workloads, data shapes or scaling needs differ substantially.

🔍 **Depth**

- Commands enforce business invariants.
- Events or change streams update read projections.
- Read models can be denormalized for query performance.
- Eventual consistency must be visible in API contracts and user experience.
- Operational complexity includes replay, projection rebuilds, schema evolution and reconciliation.

💻 **Code**

```text
POST /orders
  -> Command handler -> Order DB + outbox event
  -> Event consumer -> Order summary projection
GET /customers/{id}/orders
  -> Read model query
```

⚠️ **Trap**

CQRS does not require event sourcing. Do not introduce separate stores and asynchronous projections for a simple CRUD service without a measurable need.

📖 **Remember:** CQRS is a complexity trade-off, not a default microservice pattern.

▶ **Follow-up:** How would you rebuild a projection after a bug in its transformation logic?

### 134. Explain CAP theorem and its practical implications.

**Preparation priority:** Frequently asked.

🎯 **Answer**

During a network partition, a distributed system must choose between consistency and availability for a given operation. CAP is specifically about behavior when partitions occur; it is not a simple permanent choice of any two letters.

🔍 **Depth**

- Consistency in CAP means atomic/linearizable behavior, not merely “all replicas eventually match.”
- Availability means every request to a non-failing node receives a response.
- Partition tolerance means the system continues operating despite communication failures between nodes.
- Many systems make different choices per operation or data type.
- PACELC extends the discussion to latency vs consistency when there is no partition.

💻 **Code**

Use a bank transfer example: if replicas cannot communicate, accepting writes independently may create conflicting balances; refusing writes may preserve consistency but reduce availability.

⚠️ **Trap**

Do not label a database simply “CP” or “AP” without describing configuration, operation and failure scenario.

📖 **Remember:** Explain the partition scenario and the consistency guarantee actually required.

▶ **Follow-up:** How would you handle a read-your-writes requirement in an eventually consistent system?

### 135. Explain eventual consistency and how you design for it.

**Preparation priority:** Frequently asked.

🎯 **Answer**

Eventual consistency means replicas or projections may temporarily differ but converge if updates stop and propagation succeeds. The application must define what users can observe during that window.

🔍 **Depth**

Techniques include version numbers, monotonic reads, read-your-writes routing, conflict resolution, idempotent event handlers, reconciliation jobs and explicit pending states.

💻 **Code**

A consumer can reject stale events by comparing aggregate versions. For delta events, require the next expected version; for full-state snapshots, a newer version may safely replace an older projection:

```java
long current = projection.currentVersion();
if (event.version() == current + 1) {
    projection.applyDelta(event);       // update state and version atomically
} else if (event.version() <= current) {
    // duplicate or stale event: ignore
} else {
    // version gap: defer/retry, buffer, or rebuild from an authoritative snapshot
}
```

The version check and projection update must be atomic in the database. Do not silently apply a later delta when earlier deltas are missing.

⚠️ **Trap**

“Eventually” is not a useful SLA unless you define a target propagation delay and monitor it.

📖 **Remember:** Model the consistency contract in the API and user experience.

▶ **Follow-up:** How do you deal with out-of-order Kafka events?

### 136. Explain idempotency for REST APIs and message consumers.

**Preparation priority:** Very frequently asked.

🎯 **Answer**

An operation is idempotent if repeating it produces the same intended effect as performing it once. Use an idempotency key or business identifier to detect duplicate requests and persist the outcome.

🔍 **Depth**

- Scope keys by tenant/client and operation.
- Enforce uniqueness in durable storage.
- Store request hash and result/status.
- Reject reuse of the same key with a different payload.
- Handle concurrent duplicate requests atomically.
- Define retention long enough for the retry/replay window.
- For consumers, use an inbox/deduplication table or naturally idempotent upsert.

💻 **Code**

```sql
CREATE TABLE idempotency_record (
  tenant_id VARCHAR(100) NOT NULL,
  idempotency_key VARCHAR(150) NOT NULL,
  request_hash VARCHAR(128) NOT NULL,
  status VARCHAR(20) NOT NULL,
  response_json TEXT,
  PRIMARY KEY (tenant_id, idempotency_key)
);
```

⚠️ **Trap**

Checking for a key and then inserting in separate non-atomic steps creates a race. Let a unique constraint arbitrate concurrent requests.

📖 **Remember:** Idempotency is an application-level effect guarantee, not simply a Kafka setting.

▶ **Follow-up:** How do you handle a duplicate arriving while the first request is still processing?

### 137. How do you handle distributed transactions across microservices?

**Preparation priority:** Frequently asked.

🎯 **Answer**

Prefer local transactions per service with a Saga for multi-service business workflows. Each step commits locally and has a compensating action or a recovery strategy.

🔍 **Depth**

- Choreography: services react to events; fewer central dependencies but harder to visualize.
- Orchestration: a coordinator controls workflow state; clearer flow but introduces an orchestrator.
- Compensation is a business action, not a database rollback.
- Persist workflow state and make each step idempotent.
- Define timeout, retry, manual intervention and terminal failure paths.
- 2PC may be appropriate in tightly controlled environments but couples participants and affects availability.

💻 **Code**

```text
OrderCreated
 -> ReserveInventory
 -> AuthorizePayment
 -> ConfirmOrder

If payment fails:
 -> ReleaseInventory
 -> MarkOrderPaymentFailed
```

⚠️ **Trap**

A compensation may fail too. Sagas need retryable compensations, reconciliation and operational visibility.

📖 **Remember:** Design the failure path before implementing the happy path.

▶ **Follow-up:** How do you handle a payment that succeeds but its response is lost?

---

## 5.6 Database, API and Security Architecture

### 138. Explain database connection pooling and common production failures.

**Preparation priority:** Very frequently asked.

🎯 **Answer**

A connection pool reuses expensive database connections and limits concurrent database work. It must be sized against database capacity and the number of application replicas.

🔍 **Depth**

Common failures:
- Pool exhaustion due to slow queries or leaked connections.
- Long transactions holding connections.
- Too many connections across replicas.
- Connection validation/network idle timeout mismatch.
- Pool wait timeouts and retry storms.
- Incorrect transaction boundaries.

Monitor active, idle, pending, acquisition time, usage duration and timeout counts. Keep transactions short and avoid remote calls while holding a DB transaction open.

💻 **Code**

Spring Boot/HikariCP example:

```yaml
spring:
  datasource:
    hikari:
      maximum-pool-size: 20
      minimum-idle: 5
      connection-timeout: 2000
      idle-timeout: 600000
      max-lifetime: 1800000
```

Values are illustrative. Coordinate `maxLifetime` with database/proxy limits and calculate total connections across replicas.

⚠️ **Trap**

Increasing the pool can reduce application-side waiting while overloading the database and making total latency worse.

📖 **Remember:** A connection is a scarce database concurrency slot.

▶ **Follow-up:** How do you identify a connection leak versus a slow query?

### 139. Explain transaction isolation levels and common anomalies.

**Preparation priority:** Very frequently asked.

🎯 **Answer**

Isolation controls how concurrent transactions observe each other's changes. Standard anomalies include dirty reads, non-repeatable reads, phantom reads and lost updates. Actual behavior depends on the database implementation and MVCC model.

🔍 **Depth**

- Read Uncommitted: may permit dirty reads.
- Read Committed: prevents dirty reads; repeated reads can differ.
- Repeatable Read: protects repeated row reads; phantom behavior is database-specific.
- Serializable: strongest isolation, but may reduce concurrency or cause serialization failures.
- Snapshot isolation is common in MVCC databases but is not identical to serializable isolation.

💻 **Code**

Use explicit version columns for optimistic locking in JPA:

```java
@Version
private long version;
```

The persistence provider checks the version during update and raises an optimistic locking failure when another transaction has changed the row.

⚠️ **Trap**

Do not assume the same isolation label has identical implementation semantics across Oracle, PostgreSQL, MySQL and SQL Server.

📖 **Remember:** State the anomaly you need to prevent, then choose the database-specific mechanism.

▶ **Follow-up:** How would you prevent overselling inventory under concurrent requests?

### 140. How do you design pagination for large datasets?

**Preparation priority:** Frequently asked.

🎯 **Answer**

Offset pagination is simple but becomes expensive at large offsets and can produce duplicates/missing rows when data changes. Keyset (seek) pagination uses the last seen sort key and is usually more efficient for deep traversal.

🔍 **Depth**

- Always use deterministic ordering with a unique tie-breaker.
- Index the filter and sort columns.
- Keyset pagination is ideal for sequential browsing.
- Offset pagination is useful when arbitrary page jumps are required.
- Snapshot consistency may be needed for exports.
- Avoid returning unbounded result sets.

💻 **Code**

```sql
SELECT id, created_at, status
FROM orders
WHERE (created_at, id) < (:last_created_at, :last_id)
ORDER BY created_at DESC, id DESC
LIMIT :page_size;
```

Tuple comparison syntax varies by database; otherwise express the predicate as `created_at < ? OR (created_at = ? AND id < ?)`.

⚠️ **Trap**

Keyset pagination needs a stable ordering key and a matching index. Nullable sort columns complicate cursor logic.

📖 **Remember:** Use keyset pagination for deep, forward/backward traversal; offset for page-number UX when justified.

▶ **Follow-up:** How would you paginate while rows are continuously inserted?

### 141. Explain database indexing and how indexes affect writes.

**Preparation priority:** Very frequently asked.

🎯 **Answer**

An index is an auxiliary data structure that accelerates selected reads by allowing the database to locate rows without scanning the entire table. Indexes consume storage and add work to inserts, updates and deletes.

🔍 **Depth**

- B-tree indexes support equality, range and ordered access patterns.
- Composite index column order matters.
- Selectivity and query predicates matter.
- Covering indexes can satisfy queries without table lookups.
- Functions/casts on indexed columns can prevent index use unless supported by a functional index.
- Too many indexes increase write amplification and maintenance cost.

💻 **Code**

```sql
CREATE INDEX idx_orders_customer_created
ON orders(customer_id, created_at DESC);
```

Validate with the database's execution plan and actual runtime statistics; do not add indexes from query text alone.

⚠️ **Trap**

An index is not guaranteed to be used. The optimizer may prefer a scan for small tables or low-selectivity predicates.

📖 **Remember:** Design indexes from real query patterns and validate with plans.

▶ **Follow-up:** What is the difference between clustered and nonclustered indexes?

### 142. Explain OAuth2, OpenID Connect, JWT and opaque tokens.

**Preparation priority:** Very frequently asked.

🎯 **Answer**

OAuth 2.0 is an authorization framework. OpenID Connect adds an identity layer on top of OAuth 2.0. A JWT is a token format; an opaque token is an identifier whose claims are typically resolved by an authorization server or introspection endpoint.

🔍 **Depth**

- Access token: authorizes access to a resource.
- Refresh token: obtains a new access token; protect, rotate and revoke according to policy.
- ID token: communicates authentication information to the client in OIDC; it is not an API access token.
- JWT validation: signature, issuer, audience, expiry, not-before, allowed algorithm and key rotation.
- Authorization: roles/scopes/permissions must be checked at the resource server.
- PKCE is important for public clients such as native/mobile apps.
- Prefer Authorization Code flow with PKCE for interactive user sign-in; client credentials for service-to-service machine identity where appropriate.

💻 **Code**

Validation checklist:

```text
1. Verify signature using trusted issuer keys (JWKS/key rotation aware).
2. Verify iss and aud.
3. Verify exp and nbf with small clock-skew allowance.
4. Enforce allowed algorithms and token type.
5. Check scopes/authorities for the requested operation.
```

⚠️ **Trap**

JWT payloads are Base64URL-encoded, not encrypted by default. Never place secrets in a normal signed JWT payload.

📖 **Remember:** Authentication identifies the principal; authorization decides what the principal may do.

▶ **Follow-up:** When would you choose opaque tokens over JWTs?

### 143. Explain CORS and CSRF. Are they the same?

**Preparation priority:** Very frequently asked.

🎯 **Answer**

CORS is a browser-enforced cross-origin access policy. CSRF is an attack that tricks a browser into sending an authenticated request to a site where the browser automatically attaches credentials. They solve different problems.

🔍 **Depth**

- CORS controls which origins may read responses through browser APIs.
- CORS is not an authentication or authorization mechanism.
- CSRF protection is important when credentials are automatically attached, especially cookie-based sessions.
- Stateless bearer tokens explicitly supplied in an Authorization header have a different CSRF risk profile, but XSS/token theft remain concerns.
- SameSite cookies are useful defense-in-depth, not a universal substitute for CSRF design.
- Validate allowed origins narrowly; avoid wildcard origin with credentials.

💻 **Code**

Spring Security configuration should use an explicit `CorsConfigurationSource` and an intentional CSRF policy based on the authentication model. Do not copy a blanket `csrf.disable()` into a browser-session application.

⚠️ **Trap**

CORS does not stop a malicious site from causing every kind of request; it mainly governs browser access to responses. CSRF is not fixed by adding CORS headers.

📖 **Remember:** CORS = cross-origin response access; CSRF = unwanted authenticated action.

▶ **Follow-up:** Would you disable CSRF for a REST API using cookie authentication?

### 144. How do you secure service-to-service communication?

**Preparation priority:** Frequently asked.

🎯 **Answer**

Use strong workload identity, TLS (often mutual TLS where appropriate), least-privilege authorization, secret rotation, network policy and auditability. Do not rely only on network location.

🔍 **Depth**

- mTLS authenticates both client and server at transport level.
- OAuth2 client credentials or workload identity can provide scoped application authorization.
- Rotate certificates and secrets automatically.
- Validate service identity and audience.
- Restrict east-west traffic with network policies.
- Avoid hardcoded credentials and long-lived static secrets.
- Apply request signing only when justified by threat model and protocol requirements.

💻 **Code**

```text
Service A
 -> obtains short-lived workload credential
 -> establishes TLS/mTLS to Service B
 -> sends scoped access token
 -> Service B validates identity, audience and permissions
```

⚠️ **Trap**

mTLS proves workload identity at the connection layer; it does not automatically authorize every business operation.

📖 **Remember:** Authentication, authorization, transport security and network segmentation are separate controls.

▶ **Follow-up:** How do you rotate certificates without downtime?

### 145. How do you version REST APIs and maintain backward compatibility?

**Preparation priority:** Frequently asked.

🎯 **Answer**

Prefer additive, backward-compatible evolution. Version only when a breaking contract change is unavoidable, and define a deprecation and migration policy.

🔍 **Depth**

- Add optional response fields rather than changing existing field meaning.
- Do not change a field's type or semantics silently.
- Avoid making optional request fields required.
- Use tolerant readers carefully; reject invalid input rather than silently accepting dangerous values.
- Versioning options: URI (`/v1`), header or media type. Consistency matters more than the specific style.
- Publish OpenAPI contracts and consumer-driven tests.
- Track old-version traffic before retirement.

💻 **Code**

```text
GET /api/v1/accounts/{id}
GET /api/v2/accounts/{id}
```

Route versions to compatible application handlers or deployments. Keep business logic shared where safe, not duplicated blindly.

⚠️ **Trap**

A new optional response field is often compatible for JSON clients, but strict schema validators and generated clients may behave differently.

📖 **Remember:** Compatibility is about consumer behavior, not just whether JSON parses.

▶ **Follow-up:** How would you roll out a breaking change across 20 consumers?

---

## 5.7 Architecture, Design and Cloud-Native Engineering

### 146. Explain modular monolith vs microservices. When would you choose each?

**Preparation priority:** Very frequently asked (Senior/Lead).

🎯 **Answer**

A modular monolith is one deployable application with strong internal module boundaries. Microservices are independently deployable services with separately owned runtime and data boundaries. Start with the simplest architecture that meets organizational and scaling needs.

🔍 **Depth**

Modular monolith benefits:
- simpler deployment, transactions, debugging and local development
- lower network and operational overhead
- easier refactoring while boundaries are still evolving

Microservices benefits:
- independent deployment and scaling
- clear ownership and fault isolation when designed well
- technology/runtime autonomy

Costs:
- distributed transactions, network failures, observability, platform operations, versioning and data consistency
- cross-service changes require coordination
- poorly bounded services create a distributed monolith

💻 **Code**

Example modules: `customer`, `order`, `payment`, `inventory`, each with explicit public interfaces and no direct access to another module's persistence internals.

⚠️ **Trap**

Do not split services by database table or technical layer. Split around business capabilities and ownership.

📖 **Remember:** Architecture should follow domain boundaries and team ownership.

▶ **Follow-up:** What signals tell you a modular monolith should become multiple services?

### 147. Explain DDD bounded contexts and hexagonal architecture.

**Preparation priority:** Frequently asked.

🎯 **Answer**

A bounded context defines the boundary within which a domain model and its language have a consistent meaning. Hexagonal architecture separates domain/application logic from external adapters such as databases, REST APIs and messaging.

🔍 **Depth**

- Ubiquitous language aligns business and engineering.
- Aggregates enforce invariants within a consistency boundary.
- Domain events represent meaningful domain facts.
- Ports define required capabilities; adapters implement them.
- Anti-corruption layers translate between models owned by different contexts.
- Avoid sharing one large entity model across independently owned services.

💻 **Code**

```text
REST Controller (inbound adapter)
  -> PlaceOrderUseCase (input port)
      -> OrderRepository (output port)
          -> JPA adapter
```

⚠️ **Trap**

DDD is not a requirement to create dozens of classes or repositories. Use tactical patterns where domain complexity justifies them.

📖 **Remember:** Domain owns business rules; infrastructure implements technical details.

▶ **Follow-up:** How do you decide aggregate boundaries in a high-throughput order system?

### 148. Explain Kubernetes readiness, liveness and startup probes.

**Preparation priority:** Frequently asked.

🎯 **Answer**

- Startup probe gives a slow-starting container time to initialize.
- Liveness probe detects a process that should be restarted.
- Readiness probe determines whether the pod should receive traffic.

🔍 **Depth**

A failed readiness probe removes the pod from service endpoints but does not restart it. A failed liveness probe can restart the container. A startup probe delays liveness/readiness checks until startup succeeds.

Probe endpoints should be cheap and should not create dependency cascades. Readiness may include critical dependency checks, but avoid marking every pod unready because an optional dependency is down.

💻 **Code**

```yaml
startupProbe:
  httpGet:
    path: /actuator/health/liveness
    port: 8080
  failureThreshold: 30
  periodSeconds: 10

readinessProbe:
  httpGet:
    path: /actuator/health/readiness
    port: 8080
  periodSeconds: 5

livenessProbe:
  httpGet:
    path: /actuator/health/liveness
    port: 8080
  periodSeconds: 10
```

Configure Spring Boot Actuator health groups and Kubernetes settings for the deployed versions.

⚠️ **Trap**

Do not use a deep database query as a liveness check; a temporary DB outage can cause every application pod to restart and worsen recovery.

📖 **Remember:** Startup = initialized; readiness = can receive traffic; liveness = should continue running.

▶ **Follow-up:** What happens when readiness fails but liveness remains healthy?

### 149. How do you perform zero-downtime deployments and database migrations?

**Preparation priority:** Frequently asked.

🎯 **Answer**

Use backward-compatible expand-and-contract changes, rolling/canary deployment, readiness checks, graceful shutdown and observability. Application and schema versions must coexist during rollout.

🔍 **Depth**

1. Expand schema: add nullable column/table/index without breaking old code.
2. Deploy code that can read old and new formats.
3. Backfill safely in batches.
4. Switch writes/reads.
5. Verify old-version traffic is gone.
6. Contract: remove obsolete schema in a later release.

Use feature flags and rollback plans. Large index creation and data migrations require database-specific operational planning.

💻 **Code**

```text
Release A: add new nullable column
Release B: write old + new columns; read new with fallback
Backfill: populate new column in batches
Release C: read only new column
Release D: remove old column after compatibility window
```

⚠️ **Trap**

Application rollback may fail if the schema change is destructive. “Rolling deployment” alone does not guarantee zero downtime.

📖 **Remember:** Expand, migrate, switch, contract.

▶ **Follow-up:** How do you deploy a Kafka event schema change without breaking old consumers?

### 150. How do you design graceful shutdown for a Spring Boot service?

**Preparation priority:** Frequently asked.

🎯 **Answer**

Stop accepting new work, allow in-flight requests to finish within a bounded grace period, stop consumers safely, commit/acknowledge only completed work, close resources and exit before the orchestrator's termination deadline.

🔍 **Depth**

- Kubernetes sends SIGTERM and later SIGKILL after the grace period.
- Readiness should become false before process termination.
- Configure server shutdown behavior and lifecycle timeouts.
- Pause Kafka consumption and complete/rollback in-flight processing.
- Ensure idempotency because a message may be redelivered.
- Close executors, clients and pools.
- Align application shutdown timeout with pod `terminationGracePeriodSeconds`.

💻 **Code**

```yaml
server:
  shutdown: graceful
spring:
  lifecycle:
    timeout-per-shutdown-phase: 25s
```

⚠️ **Trap**

Do not acknowledge a Kafka message before its business transaction is durable. A forced kill can happen after the grace period.

📖 **Remember:** Graceful shutdown is a distributed-systems correctness concern, not merely a clean log message.

▶ **Follow-up:** How do you prevent duplicate processing when a consumer restarts during shutdown?

### 151. How do you approach capacity planning for a high-volume API?

**Preparation priority:** Very frequently asked (Senior/Lead).

🎯 **Answer**

Translate business traffic into request rates, concurrency, data growth and dependency demand. Load test realistic traffic patterns, establish headroom and define overload behavior.

🔍 **Depth**

Estimate:
- average and peak requests/second
- burst factor and seasonal growth
- request mix and cost per endpoint
- concurrency using Little's Law: `L = λ × W`
- DB queries and connection demand per request
- cache hit ratio and miss amplification
- Kafka throughput, partition count and consumer lag
- CPU, memory, network and storage
- availability-zone failure headroom

Use p95/p99 latency and saturation rather than average CPU alone. Capacity planning is iterative and must be validated by load, stress, soak and failover tests.

💻 **Code**

If throughput is 500 requests/s and average time in system is 0.2 seconds:

```text
Expected in-flight requests ≈ 500 × 0.2 = 100
```

This is Little's Law under stable conditions; burst and tail latency need additional headroom.

⚠️ **Trap**

Do not size only for average traffic. A system must survive bursts, slow dependencies and loss of a node/zone.

📖 **Remember:** Capacity = demand model + bottleneck measurement + failure headroom.

▶ **Follow-up:** How would you capacity-plan 50,000 account alerts per minute?

---

# SECTION 6: MASTER CODING COMPENDIUM — JAVA 17/21

**Conventions:** The snippets below are Java 17-compatible unless explicitly marked otherwise; they also run on Java 21. Assume `import java.util.*;`, `import java.util.function.*;`, `import java.util.stream.*;` and relevant `java.util.concurrent.*` imports where needed. Methods are intended to be placed inside a class. Validate nullability and input contracts according to the application.

## Coding task 9: Reverse a string while preserving spaces at their original indexes

💻 **Code**

```java
static String reverseKeepingSpaces(String input) {
    Objects.requireNonNull(input, "input");
    int[] codePoints = input.codePoints().toArray();
    int left = 0, right = codePoints.length - 1;
    while (left < right) {
        if (codePoints[left] == ' ') { left++; continue; }
        if (codePoints[right] == ' ') { right--; continue; }
        int temp = codePoints[left];
        codePoints[left] = codePoints[right];
        codePoints[right] = temp;
        left++;
        right--;
    }
    return new String(codePoints, 0, codePoints.length);
}
```

🎯 **Explanation:** Move two pointers inward. Skip a space without moving it; swap only non-space characters. Use `continue`, not `break`.

⚠️ **Edge cases:** null is rejected; empty string, one code point, supplementary Unicode characters, all spaces, leading/trailing spaces and repeated spaces are supported. This implementation preserves literal ASCII spaces only; tabs/newlines are treated as movable characters.

**Complexity:** O(n) time, O(n) extra space for the mutable character array.

## Coding task 10: Reverse the order of words without reversing characters inside words

💻 **Code**

```java
static String reverseWords(String input) {
    if (input == null || input.isBlank()) return "";
    String[] words = input.strip().split("(?U)\\s+");
    Collections.reverse(Arrays.asList(words));
    return String.join(" ", words);
}
```

🎯 **Explanation:** Normalize whitespace, split into words, reverse the list and join.

⚠️ **Edge cases:** null, blank, multiple spaces, tabs and newlines. This normalizes whitespace to one ASCII space and does not preserve original spacing.

**Complexity:** O(n) time and O(n) space.

## Coding task 11: Check whether a string is a palindrome

💻 **Code**

```java
static boolean isPalindrome(String value) {
    if (value == null) return false;
    int[] codePoints = value.codePoints().toArray();
    int left = 0, right = codePoints.length - 1;
    while (left < right) {
        if (codePoints[left++] != codePoints[right--]) return false;
    }
    return true;
}
```

🎯 **Explanation:** Compare symmetric characters while moving two pointers inward.

⚠️ **Edge cases:** Empty string returns true; null returns false by this contract. This compares Unicode code points and is case-sensitive; it does not ignore punctuation or normalize canonically equivalent text.

**Complexity:** O(n) time, O(1) extra space.

## Coding task 12: Find the first non-repeating character

💻 **Code**

```java
static OptionalInt firstNonRepeatingCodePoint(String input) {
    if (input == null || input.isEmpty()) return OptionalInt.empty();

    Map<Integer, Integer> counts = new LinkedHashMap<>();
    input.codePoints().forEach(cp -> counts.merge(cp, 1, Integer::sum));
    return counts.entrySet().stream()
            .filter(entry -> entry.getValue() == 1)
            .mapToInt(Map.Entry::getKey)
            .findFirst();
}
```

🎯 **Explanation:** `LinkedHashMap` preserves insertion order while counting frequencies.

⚠️ **Edge cases:** null, empty and all repeated. The implementation counts Unicode code points (not UTF-16 surrogate halves); canonically equivalent but differently normalized text still requires Unicode normalization if the requirement treats it as equivalent.

**Complexity:** O(n) time, O(k) space where k is distinct characters.

## Coding task 13: Character frequency using Streams

💻 **Code**

```java
static Map<Integer, Long> characterFrequency(String input) {
    if (input == null) return Map.of();

    return input.codePoints().boxed()
            .collect(Collectors.groupingBy(
                    Function.identity(),
                    LinkedHashMap::new,
                    Collectors.counting()));
}
```

🎯 **Explanation:** Convert the `IntStream` to characters and group by identity.

⚠️ **Edge cases:** null returns an empty map by contract. Keys are Unicode code points represented as integers, so supplementary characters are counted as one code point.

**Complexity:** O(n) expected time, O(k) space.

## Coding task 14: Check whether two strings are anagrams

💻 **Code**

```java
static boolean areAnagrams(String first, String second) {
    if (first == null || second == null) return false;
    int[] left = first.codePoints().toArray();
    int[] right = second.codePoints().toArray();
    if (left.length != right.length) return false;

    Map<Integer, Integer> counts = new HashMap<>();
    for (int cp : left) counts.merge(cp, 1, Integer::sum);
    for (int cp : right) {
        Integer count = counts.get(cp);
        if (count == null) return false;
        if (count == 1) counts.remove(cp);
        else counts.put(cp, count - 1);
    }
    return counts.isEmpty();
}
```

🎯 **Explanation:** Count characters in the first string and decrement using the second.

⚠️ **Edge cases:** null, empty, case sensitivity, spaces and punctuation. This compares exact Unicode code points; normalize Unicode (for example NFC) and case-fold/strip according to the business requirement before comparing if needed.

**Complexity:** O(n) expected time, O(k) space.

## Coding task 15: Group anagrams

💻 **Code**

```java
static List<List<String>> groupAnagrams(String[] words) {
    if (words == null) return List.of();

    Map<String, List<String>> groups = new LinkedHashMap<>();
    for (String word : words) {
        if (word == null) continue;

        int[] codePoints = word.codePoints().toArray();
        Arrays.sort(codePoints);
        String key = Arrays.toString(codePoints);
        groups.computeIfAbsent(key, ignored -> new ArrayList<>()).add(word);
    }
    return new ArrayList<>(groups.values());
}
```

🎯 **Explanation:** Anagrams share the same sorted-character signature.

⚠️ **Edge cases:** null array, null elements (ignored), empty strings, duplicates and case sensitivity. The key uses sorted Unicode code points; normalize/case-fold first only if the requirement says canonically equivalent or case-insensitive strings are anagrams.

**Complexity:** O(n × m log m) time; O(n × m) space for stored output/signatures.

## Coding task 16: Find duplicate elements in an array

💻 **Code**

```java
static <T> Set<T> duplicates(List<T> values) {
    if (values == null) return Set.of();

    Set<T> seen = new HashSet<>();
    Set<T> duplicates = new LinkedHashSet<>();

    for (T value : values) {
        if (!seen.add(value)) duplicates.add(value);
    }
    return duplicates;
}
```

🎯 **Explanation:** `Set.add` returns false if the element already exists.

⚠️ **Edge cases:** null list, null elements (HashSet permits one null), repeated duplicates. Correctness depends on valid `equals`/`hashCode`.

**Complexity:** O(n) expected time, O(n) space.

## Coding task 17: Find the second-highest distinct number

💻 **Code**

```java
static OptionalInt secondHighestDistinct(int[] values) {
    if (values == null) return OptionalInt.empty();

    Integer highest = null;
    Integer second = null;

    for (int value : values) {
        if (highest == null || value > highest) {
            if (highest == null || value != highest) second = highest;
            highest = value;
        } else if (value < highest && (second == null || value > second)) {
            second = value;
        }
    }
    return second == null ? OptionalInt.empty() : OptionalInt.of(second);
}
```

🎯 **Explanation:** Track the largest and second-largest distinct values in one pass.

⚠️ **Edge cases:** empty array, one distinct value, duplicates, negative numbers, integer boundaries. Do not use `Integer.MIN_VALUE` as a sentinel because it may be valid input.

**Complexity:** O(n) time, O(1) space.

## Coding task 18: Find the missing number from 1 through n

💻 **Code**

```java
static int missingNumber1ToN(int[] values, int n) {
    if (n < 1 || values == null || values.length != n - 1) {
        throw new IllegalArgumentException("Expected n-1 values");
    }

    long expected = (long) n * (n + 1L) / 2;
    long actual = 0;
    Set<Integer> seen = new HashSet<>();
    for (int value : values) {
        if (value < 1 || value > n) {
            throw new IllegalArgumentException("Out-of-range value: " + value);
        }
        if (!seen.add(value)) {
            throw new IllegalArgumentException("Duplicate value: " + value);
        }
        actual += value;
    }
    return Math.toIntExact(expected - actual);
}
```

🎯 **Explanation:** Sum of 1..n minus actual sum gives the missing value.

⚠️ **Edge cases:** n=1, invalid range, duplicate values (this contract does not detect every duplicate/missing combination), overflow. For untrusted input, validate uniqueness too.

**Complexity:** O(n) expected time, O(n) space for duplicate validation.

## Coding task 19: Two Sum

💻 **Code**

```java
static int[] twoSum(int[] values, int target) {
    if (values == null) return new int[0];

    Map<Integer, Integer> indexByValue = new HashMap<>();
    for (int i = 0; i < values.length; i++) {
        long complement = (long) target - values[i];
        if (complement >= Integer.MIN_VALUE && complement <= Integer.MAX_VALUE) {
            Integer previous = indexByValue.get((int) complement);
            if (previous != null) return new int[]{previous, i};
        }
        indexByValue.putIfAbsent(values[i], i);
    }
    return new int[0];
}
```

🎯 **Explanation:** Store previously seen values and check whether the complement exists.

⚠️ **Edge cases:** no solution, duplicates, negative numbers and integer-boundary values. The implementation widens subtraction to `long` before checking whether the complement can be represented as an `int`.

**Complexity:** O(n) expected time, O(n) space.

## Coding task 20: Find the maximum subarray sum (Kadane's algorithm)

💻 **Code**

```java
static long maxSubarraySum(int[] values) {
    if (values == null || values.length == 0) {
        throw new IllegalArgumentException("Array must not be empty");
    }

    long current = values[0];
    long best = values[0];

    for (int i = 1; i < values.length; i++) {
        current = Math.max(values[i], current + values[i]);
        best = Math.max(best, current);
    }
    return best;
}
```

🎯 **Explanation:** At each index, either extend the previous subarray or start a new one.

⚠️ **Edge cases:** all-negative array, one element, large sums. `long` reduces overflow risk but does not eliminate overflow for arbitrarily large inputs.

**Complexity:** O(n) time, O(1) space.

## Coding task 21: Merge two sorted arrays

💻 **Code**

```java
static int[] mergeSorted(int[] first, int[] second) {
    if (first == null) first = new int[0];
    if (second == null) second = new int[0];

    int[] result = new int[Math.addExact(first.length, second.length)];
    int i = 0, j = 0, k = 0;

    while (i < first.length && j < second.length) {
        result[k++] = first[i] <= second[j] ? first[i++] : second[j++];
    }
    while (i < first.length) result[k++] = first[i++];
    while (j < second.length) result[k++] = second[j++];

    return result;
}
```

🎯 **Explanation:** Two pointers select the smaller current value.

⚠️ **Edge cases:** null/empty arrays, duplicates, negative values. Inputs must already be sorted.

**Complexity:** O(n+m) time, O(n+m) output space.

## Coding task 22: Binary search in a sorted array

💻 **Code**

```java
static int binarySearch(int[] values, int target) {
    if (values == null) return -1;

    int left = 0, right = values.length - 1;
    while (left <= right) {
        int mid = left + (right - left) / 2;

        if (values[mid] == target) return mid;
        if (values[mid] < target) left = mid + 1;
        else right = mid - 1;
    }
    return -1;
}
```

🎯 **Explanation:** Each comparison discards half of the remaining search interval.

⚠️ **Edge cases:** empty array, target absent, duplicates (returns any matching index), integer boundary. Array must be sorted ascending.

**Complexity:** O(log n) time, O(1) space.

## Coding task 23: Longest substring without repeating characters

💻 **Code**

```java
static int longestUniqueSubstringLength(String input) {
    if (input == null) return 0;

    Map<Character, Integer> lastSeen = new HashMap<>();
    int left = 0, best = 0;

    for (int right = 0; right < input.length(); right++) {
        char current = input.charAt(right);
        Integer previous = lastSeen.put(current, right);

        if (previous != null && previous >= left) {
            left = previous + 1;
        }
        best = Math.max(best, right - left + 1);
    }
    return best;
}
```

🎯 **Explanation:** Sliding window maintains a substring with unique characters. `lastSeen` lets the left boundary jump past a duplicate.

⚠️ **Edge cases:** null, empty, all same characters, spaces and punctuation. The implementation indexes Unicode code points, so the returned length is in code points rather than UTF-16 code units.

**Complexity:** O(n) expected time, O(k) space.

## Coding task 24: Balanced parentheses

💻 **Code**

```java
static boolean hasBalancedBrackets(String input) {
    if (input == null) return false;

    Deque<Character> stack = new ArrayDeque<>();
    for (char c : input.toCharArray()) {
        if (c == '(' || c == '[' || c == '{') {
            stack.push(c);
        } else if (c == ')' || c == ']' || c == '}') {
            if (stack.isEmpty()) return false;

            char open = stack.pop();
            if ((c == ')' && open != '(')
                    || (c == ']' && open != '[')
                    || (c == '}' && open != '{')) {
                return false;
            }
        }
    }
    return stack.isEmpty();
}
```

🎯 **Explanation:** Push opening brackets; each closing bracket must match the most recent opening bracket.

⚠️ **Edge cases:** empty string returns true; null returns false. This ignores non-bracket characters. If the requirement is parentheses only, simplify accordingly.

**Complexity:** O(n) time, O(n) space.

## Coding task 25: Implement an LRU cache

💻 **Code**

```java
static final class LruCache<K, V> extends LinkedHashMap<K, V> {
    private final int capacity;

    LruCache(int capacity) {
        super(initialCapacity(capacity), 0.75f, true); // access-order
        this.capacity = capacity;
    }

    private static int initialCapacity(int capacity) {
        if (capacity <= 0 || capacity >= (1 << 30)) {
            throw new IllegalArgumentException("capacity must be positive and below HashMap's maximum capacity");
        }
        return capacity + 1;
    }

    @Override
    protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
        return size() > capacity;
    }
}
```

🎯 **Explanation:** Access-order `LinkedHashMap` moves recently accessed entries to the end. The eldest entry is removed when capacity is exceeded.

⚠️ **Edge cases:** capacity <= 0 or beyond the supported map capacity, null keys/values, concurrent access. This implementation is not thread-safe. Use a production cache such as Caffeine for expiry, concurrency and metrics.

**Complexity:** O(1) average `get`/`put`; O(capacity) storage.

## Coding task 26: Group employees by department, sort salary descending and calculate average

💻 **Code**

```java
record Employee(String name, String department, BigDecimal salary) {
    Employee {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(department, "department");
        Objects.requireNonNull(salary, "salary");
    }
}

static Map<String, List<Employee>> employeesByDepartment(List<Employee> employees) {
    if (employees == null) return Map.of();
    employees.forEach(Objects::requireNonNull);
    return employees.stream().collect(Collectors.groupingBy(
            Employee::department,
            TreeMap::new,
            Collectors.collectingAndThen(Collectors.toList(), list -> list.stream()
                    .sorted(Comparator.comparing(Employee::salary).reversed())
                    .toList())));
}

static Map<String, BigDecimal> averageSalaryByDepartment(List<Employee> employees) {
    if (employees == null) return Map.of();
    employees.forEach(Objects::requireNonNull);
    Map<String, List<Employee>> grouped = employees.stream()
            .collect(Collectors.groupingBy(Employee::department, TreeMap::new, Collectors.toList()));
    Map<String, BigDecimal> averages = new TreeMap<>();
    grouped.forEach((department, group) -> {
        BigDecimal total = group.stream().map(Employee::salary)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        averages.put(department, total.divide(
                BigDecimal.valueOf(group.size()), 2, RoundingMode.HALF_UP));
    });
    return averages;
}
```

🎯 **Explanation:** `groupingBy` groups by department; downstream collectors sort or average each group.

⚠️ **Edge cases:** null list, null employee, null department/name/salary and empty list. The record and methods reject null domain fields; `TreeMap` requires non-null department keys. Salary uses `BigDecimal` rather than binary floating point. Duplicate employees remain separate observations in the average.

**Complexity:** grouping O(n); sorting groups totals O(Σ nᵢ log nᵢ); output O(n).

## Coding task 27: Count word frequency using Streams

💻 **Code**

```java
static Map<String, Long> wordFrequency(String input) {
    if (input == null || input.isBlank()) return Map.of();

    return Arrays.stream(input.toLowerCase(Locale.ROOT).split("\\W+"))
            .filter(word -> !word.isBlank())
            .collect(Collectors.groupingBy(
                    Function.identity(),
                    TreeMap::new,
                    Collectors.counting()));
}
```

🎯 **Explanation:** Normalize case, tokenize and count using `groupingBy` with `counting`.

⚠️ **Edge cases:** null/blank, punctuation, apostrophes, Unicode tokenization and locale. The simple `\\W+` rule is not a full linguistic tokenizer.

**Complexity:** O(n) expected time, O(k) space.

## Coding task 28: Find the intersection of two arrays

💻 **Code**

```java
static Set<Integer> intersection(int[] first, int[] second) {
    if (first == null || second == null) return Set.of();

    Set<Integer> values = new HashSet<>();
    for (int value : first) values.add(value);

    Set<Integer> result = new LinkedHashSet<>();
    for (int value : second) {
        if (values.contains(value)) result.add(value);
    }
    return result;
}
```

🎯 **Explanation:** Build membership from one array and scan the other.

⚠️ **Edge cases:** null, empty, duplicates. This returns distinct common values, not multiset intersection.

**Complexity:** O(n+m) expected time, O(n) space.

## Coding task 29: Move all zeroes to the end while preserving non-zero order

💻 **Code**

```java
static void moveZeroesToEnd(int[] values) {
    if (values == null) return;

    int write = 0;
    for (int value : values) {
        if (value != 0) values[write++] = value;
    }
    while (write < values.length) values[write++] = 0;
}
```

🎯 **Explanation:** Compact non-zero values in order, then fill the remaining positions with zero.

⚠️ **Edge cases:** null, empty, all zeroes, no zeroes, negative values. Mutates the input.

**Complexity:** O(n) time, O(1) extra space.

## Coding task 30: Find the maximum product of two numbers

💻 **Code**

```java
static long maxProductOfTwo(int[] values) {
    if (values == null || values.length < 2) {
        throw new IllegalArgumentException("At least two values required");
    }

    long max1 = Long.MIN_VALUE, max2 = Long.MIN_VALUE;
    long min1 = Long.MAX_VALUE, min2 = Long.MAX_VALUE;

    for (int value : values) {
        long v = value;
        if (v > max1) { max2 = max1; max1 = v; }
        else if (v > max2) { max2 = v; }

        if (v < min1) { min2 = min1; min1 = v; }
        else if (v < min2) { min2 = v; }
    }
    return Math.max(max1 * max2, min1 * min2);
}
```

🎯 **Explanation:** The maximum product is either the two largest values or the two most negative values.

⚠️ **Edge cases:** fewer than two values, duplicates, all-negative values. `long` is sufficient for products of two Java `int` values.

**Complexity:** O(n) time, O(1) space.

## Coding task 31: Implement a thread-safe counter

💻 **Code**

```java
final class Counter {
    private final java.util.concurrent.atomic.AtomicLong value =
            new java.util.concurrent.atomic.AtomicLong();

    long incrementAndGet() {
        return value.incrementAndGet();
    }

    long get() {
        return value.get();
    }
}
```

🎯 **Explanation:** AtomicLong provides atomic read-modify-write operations for one counter.

⚠️ **Edge cases:** overflow follows Java long arithmetic; an atomic counter does not protect related multi-field invariants. For high-contention metrics, consider `LongAdder` if an exact instantaneous snapshot is not required.

**Complexity:** O(1) operation; contention affects latency.

## Coding task 32: Producer-consumer using BlockingQueue

💻 **Code**

```java
BlockingQueue<String> queue = new ArrayBlockingQueue<>(100);

// Producer
queue.put("event");

// Consumer
String event = queue.take();
```

🎯 **Explanation:** A bounded queue provides thread-safe handoff and backpressure. `put` waits when full; `take` waits when empty.

⚠️ **Edge cases:** interruption, shutdown, poison-pill protocol, producer failure and consumer failure. Restore interrupt status or propagate `InterruptedException`; do not swallow it.

**Complexity:** O(1) queue operation for typical bounded queue operations; capacity is O(n).

## Coding task 33: CompletableFuture parallel service calls with timeout and fallback

💻 **Code**

```java
static CompletableFuture<String> callWithFallback(
        Supplier<String> remoteCall,
        Executor executor) {

    return CompletableFuture.supplyAsync(remoteCall, executor)
            .orTimeout(2, TimeUnit.SECONDS)
            .exceptionally(ex -> "FALLBACK");
}
```

🎯 **Explanation:** The remote operation runs asynchronously on the supplied executor; timeout completes the future exceptionally, then fallback maps the failure to a value.

⚠️ **Edge cases:** `orTimeout` does not guarantee cancellation of the underlying network operation. Configure HTTP-client connect/read/response timeouts too. Do not use the common pool blindly for blocking I/O.

**Complexity:** Depends on the remote operation; orchestration overhead is small.

## Coding task 34: Find the top K frequent numbers

💻 **Code**

```java
static List<Integer> topKFrequent(int[] values, int k) {
    if (values == null || k <= 0) return List.of();

    Map<Integer, Integer> frequency = new HashMap<>();
    for (int value : values) frequency.merge(value, 1, Integer::sum);

    PriorityQueue<Map.Entry<Integer, Integer>> minHeap =
            new PriorityQueue<>(Comparator
                    .comparingInt((Map.Entry<Integer, Integer> e) -> e.getValue())
                    .thenComparing((a, b) -> Integer.compare(b.getKey(), a.getKey())));

    for (var entry : frequency.entrySet()) {
        minHeap.offer(entry);
        if (minHeap.size() > k) minHeap.poll();
    }

    List<Integer> result = new ArrayList<>();
    while (!minHeap.isEmpty()) result.add(minHeap.poll().getKey());
    Collections.reverse(result);
    return result;
}
```

🎯 **Explanation:** Count frequencies, then maintain a min-heap of size k.

⚠️ **Edge cases:** null, k <= 0, k larger than distinct count and ties. This implementation breaks ties deterministically by preferring the lower numeric value.

**Complexity:** O(n + u log k) time, O(u+k) space, where u is the number of unique values. Ties are deterministic: lower numeric values win when frequencies are equal.

## Coding task 35: Merge overlapping intervals

💻 **Code**

```java
record Interval(int start, int end) {
    Interval {
        if (start > end) throw new IllegalArgumentException("start > end");
    }
}

static List<Interval> mergeIntervals(List<Interval> input) {
    if (input == null || input.isEmpty()) return List.of();

    List<Interval> sorted = input.stream()
            .sorted(Comparator.comparingInt(Interval::start))
            .toList();

    List<Interval> result = new ArrayList<>();
    int start = sorted.get(0).start();
    int end = sorted.get(0).end();

    for (int i = 1; i < sorted.size(); i++) {
        Interval next = sorted.get(i);
        if (next.start() <= end) {
            end = Math.max(end, next.end());
        } else {
            result.add(new Interval(start, end));
            start = next.start();
            end = next.end();
        }
    }
    result.add(new Interval(start, end));
    return result;
}
```

🎯 **Explanation:** Sort by start and merge each interval that overlaps the current range.

⚠️ **Edge cases:** null/empty list, nested intervals, touching endpoints (this implementation merges touching intervals), invalid intervals.

**Complexity:** O(n log n) time, O(n) space.

## Coding task 36: Implement a bounded in-memory rate limiter (token bucket)

💻 **Code**

```java
final class SimpleTokenBucket {
    private final long capacity;
    private final double refillPerNano;
    private double tokens;
    private long lastRefill;

    SimpleTokenBucket(long capacity, double tokensPerSecond) {
        if (capacity <= 0 || capacity > 9_007_199_254_740_992L
                || !Double.isFinite(tokensPerSecond) || tokensPerSecond <= 0) {
            throw new IllegalArgumentException("capacity and finite refill rate must be positive and exactly representable");
        }
        this.capacity = capacity;
        this.refillPerNano = tokensPerSecond / 1_000_000_000.0;
        this.tokens = capacity;
        this.lastRefill = System.nanoTime();
    }

    synchronized boolean allow() {
        long now = System.nanoTime();
        long elapsed = Math.max(0, now - lastRefill);
        tokens = Math.min(capacity, tokens + elapsed * refillPerNano);
        lastRefill = now;

        if (tokens < 1) return false;
        tokens--;
        return true;
    }
}
```

🎯 **Explanation:** A token is consumed per accepted request; tokens refill over elapsed monotonic time.

⚠️ **Edge cases:** concurrent callers, invalid rates, long idle periods, process restart and multi-instance deployment. This is an in-memory single-JVM example, not a distributed API gateway limiter.

**Complexity:** O(1) time and O(1) space per bucket.

---

# SECTION 7: MASTER TOPIC INDEX

**How to use:** Search by topic, then revise the listed question numbers. The [Interview Frequency Priorities and Production Scenarios](interview-frequency-and-scenarios.md) guide classifies the 12 main topics and adds two production scenarios per topic. The original 1–101 questions are retained; JD-specific expected questions are referenced as `Synechron E1–E15` or `Globant E1–E15` because their numbering restarts within each interview section.

| Topic | Question numbers |
|---|---|
| Introduction, career, project architecture | 1–4, 98–101 |
| OOP, abstraction, interfaces, constructors | 5–7 |
| Design patterns, Factory, Strategy, extensibility | 8, 75–76; Synechron E4 |
| Immutability, defensive copying, String | 9–10, 95; Synechron E3–E4 |
| Sealed classes, Records, Java 17 | 11–12; Globant E1 |
| Collections, HashMap, TreeMap, ConcurrentHashMap | 13–14, 96; Synechron E5 |
| Synchronization, locks, atomics, volatile | 15–18, 97, 117, 119, 125 |
| Singleton, serialization, transient | 19–20 |
| Streams, collectors, grouping, partitioning | 21–24, 72–74; coding tasks 12–16, 26–28 |
| Spring exceptions and ControllerAdvice | 25 |
| Spring circular dependencies and Lazy | 26–27 |
| Bean lifecycle, dependency injection, scopes, lookup | 28, 61, 92–95; Synechron E13 |
| Spring AOP and transactions | 29–30; Globant E5 |
| Servlet Filter, MVC Interceptor | 31 |
| Custom annotations and validation | 32, 91 |
| JPA composite keys, locking, N+1 | 33, 41; Synechron E11; Globant E8 |
| SQL tuning, execution plans, indexing | 34; Synechron E11; 141 |
| REST, SOAP, gRPC, HTTP APIs | 35–37, 63–71, 77–84, 145 |
| API Gateway | 102–103; Globant E10 |
| Load balancing and service discovery | 78–84, 103–104, 130 |
| Rate limiting, throttling, quotas | 49–50, 105; Globant E10 |
| Caching, Redis, distributed cache | 106–108; Synechron E6, E12 |
| Circuit breaker, retry, timeout, bulkhead | 38, 43, 131; Globant E6 |
| Saga, 2PC, distributed transactions | 39–40, 132, 137; Globant E7 |
| Optimistic/pessimistic locking | 41, 139 |
| Distributed scheduling and locks | 42 |
| Kafka, producer, consumer, offsets | 44–48; Synechron E8–E9; Globant E9 |
| Idempotency and exactly-once effects | 46–47, 132, 136; Synechron E9; Globant E11 |
| JWT, OAuth2, OIDC, token security | 51–53, 87–90, 142 |
| CSRF, CORS, authorization | 87, 90, 143 |
| Service-to-service security, mTLS | 142–144 |
| CI/CD, Docker, Kubernetes, deployment | 54–56, 80–81, 148–150; Globant E12 |
| Testing, JUnit, Mockito | 57, 184 in Globant E13 |
| AI coding tools, code review, Git | 58–59 |
| JVM memory areas | 109–110 |
| Garbage collection and collectors | 111–112 |
| Memory leaks, OOME, native memory | 113–114 |
| Java Memory Model, happens-before | 115–116 |
| Deadlock, livelock, starvation, ThreadLocal | 117–118 |
| False sharing and benchmarking | 119, 123 |
| Virtual threads and structured concurrency | 120–121; Globant E2 |
| Thread pools and capacity limits | 122, 131, 151 |
| JIT, escape analysis, warm-up | 123 |
| equals/hashCode contract | 124, 96 |
| Logging, metrics, tracing, observability | 101, 126–129 |
| Latency and production troubleshooting | 34, 43, 101, 113–114, 122, 129 |
| CQRS, eventual consistency, CAP | 133–135 |
| Database pools, isolation, pagination, indexes | 138–141 |
| Modular monolith, microservices, DDD | 98–100, 146–147 |
| Kubernetes probes and graceful shutdown | 148–150 |
| Capacity planning and high-volume design | 43, 105, 122, 128–129, 151 |
| Coding: Employee service/controller/repository | Tasks 1–3 |
| Coding: Streams/filter/map/grouping | Tasks 4, 26–28 |
| Coding: Factory pattern | Task 5 |
| Coding: RestTemplate and Feign | Tasks 6–7 |
| Coding: reverse string with spaces | Task 8 and Task 9 |
| Coding: strings and frequency | Tasks 9–15, 23 |
| Coding: arrays, searching, sorting, intervals | Tasks 16–22, 28–30, 34–35 |
| Coding: stack and data structures | Tasks 24–25 |
| Coding: concurrency and rate limiting | Tasks 31–33, 36 |

## Version-sensitive interview checklist

| Feature / behavior | Version note |
|---|---|
| Lambdas, Streams, default interface methods, Optional, CompletableFuture | Java 8 |
| `var` for local variables, switch expressions (preview in 12/13; final in 14), text blocks (final in 15) | Java 10–15 |
| Records, sealed classes, pattern matching for `instanceof` | Final in Java 16/17 depending on feature |
| Virtual threads | Final in Java 21 |
| Sequenced Collections | Final in Java 21 |
| Record patterns and pattern matching for switch | Final in Java 21 |
| Generational ZGC | Final in Java 21 |
| Structured concurrency | Preview in Java 21; check exact later release status |
| Scoped Values | Preview in Java 21; check exact later release status |
| String Templates | Preview in Java 21 and subsequently changed/withdrawn from later release plans; do not describe as a stable Java 21/25 API |
| Compact Source Files and Instance Main Methods | Preview in Java 21; check the exact JDK release before use |
| Java 25 | Released as an LTS release in 2025; verify every feature's final/preview status against the exact vendor and JDK build |
| Spring Boot / Spring Cloud configuration | Version-sensitive; align Spring Boot, Spring Cloud release train and Java baseline |
| GC defaults and flags | JVM vendor/build and release-sensitive; inspect actual runtime flags |

**Interview discipline:** When asked about a version-specific feature, state the JDK version and whether the feature is final, preview or incubator. Do not present preview APIs as production-stable APIs.

---

# SECTION 8: FINAL PREPARATION PRIORITY

For Senior/Lead/Architect interviews, prioritize the following sequence:

1. **Java internals:** JMM, HashMap/ConcurrentHashMap, immutability, GC, memory leaks, virtual threads, thread pools.
2. **Spring and persistence:** AOP proxies, transaction propagation/isolation, bean scopes, JPA performance, connection pools.
3. **Distributed systems:** API Gateway, load balancing, rate limiting, caching, idempotency, outbox, Saga, retries, circuit breakers.
4. **Production engineering:** structured logging, metrics, tracing, SLOs, incident diagnosis, graceful shutdown, Kubernetes probes.
5. **System design:** capacity planning, consistency, API evolution, security, modular monolith vs microservices, DDD.
6. **Coding practice:** solve each coding task without looking at the answer, explain complexity, then discuss edge cases and production suitability.

**Recommended interview answer sequence:** State the direct answer → explain internal working → give a production example → discuss trade-offs/failure modes → close with the decision rule. This keeps answers concise while demonstrating senior-level judgment.

**Document maintenance note:** The original file itself states that seven interview transcripts from Nov 26–Dec 9 were not available. This appendix does not reconstruct those missing transcripts or claim that its additions came from them. It adds a general Senior/Architect preparation layer based on common interview coverage.

---

**END OF APPENDIX — Original content preserved; added master questions 102–151, coding tasks 9–36, topic index and version checklist.**