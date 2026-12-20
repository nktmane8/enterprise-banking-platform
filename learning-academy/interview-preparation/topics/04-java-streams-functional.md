# Streams and Functional Programming — Interview Questions and Model Answers

Examples target Java 17. Streams describe a computation pipeline; they are not collections and should not be used as a disguise for uncontrolled mutation.

## Intermediate versus terminal operations

Intermediate operations (`filter`, `map`, `distinct`, `sorted`, `limit`) return another stream and are generally lazy. Terminal operations (`collect`, `reduce`, `forEach`, `count`, match/find operations) trigger traversal and consume the stream. A stream is single-use; reusing it after a terminal operation throws IllegalStateException.

Stateless operations can process an element without remembering prior elements. Stateful operations such as `sorted` and `distinct` may buffer elements or need global knowledge. Short-circuiting operations such as `findFirst`, `anyMatch` and `limit` may stop traversal early.

A stream pipeline is usually evaluated in a fused traversal rather than materializing a collection after every stage. This can reduce intermediate allocations, but operations such as sorting still require buffering.


**Further question: Why are intermediate stream operations called lazy?**

They build a pipeline description and generally do not traverse the source until a terminal operation begins. This allows the implementation to fuse operations and short-circuit where possible. A stream is single-use; do not reuse it after a terminal operation.



## What do filter(), map() and reduce() do in a stream?

filter keeps elements that satisfy a predicate, map transforms each element into another value, and reduce combines elements into one result using an accumulator. A common pipeline filters valid transactions, maps them to amounts and sums the values. Intermediate operations such as filter and map are lazy; reduce is terminal and triggers traversal.

The reduction operation must match the data semantics. For parallel execution, the operation must be associative and the identity/combiner must be valid. For money, avoid binary floating-point totals; use BigDecimal with an explicit scale/rounding policy or integer minor units when the currency model supports it.

**Further question: Why should map() be a transformation rather than a place for side effects?**

A mapping function should ideally be stateless and non-interfering. Side effects make laziness, parallel execution, retries and short-circuiting harder to reason about, and can cause duplicate or missing effects. Perform external effects at an explicit boundary with clear failure semantics.

**Further question: Why is reduce() unsafe for mutable accumulation such as an ArrayList?**

Parallel reduction may create and combine partial results in ways that require a valid identity and associative combiner. A shared mutable identity can be reused or raced incorrectly. Use collect() with a Collector that creates isolated accumulation containers.

## Group employees by department, sort salary descending and calculate averages

For ordinary integer/decimal reporting, group first and then apply a downstream collector. Salary should be represented as BigDecimal in financial/business code; do not use averagingDouble when exact decimal semantics are required.

```java
Map<String, List<Employee>> byDepartment = employees.stream()
    .collect(Collectors.groupingBy(Employee::department));

Map<String, List<Employee>> sortedBySalary = employees.stream()
    .collect(Collectors.groupingBy(
        Employee::department,
        Collectors.collectingAndThen(
            Collectors.toList(),
            list -> list.stream()
                .sorted(Comparator.comparing(Employee::salary).reversed())
                .toList()
        )
    ));
```

For exact average, aggregate sum and count and apply an explicit scale/rounding policy:

```java
record SalaryStats(BigDecimal total, long count) {
    BigDecimal average(int scale) {
        if (count <= 0) throw new IllegalStateException("no employees in group");
        return total.divide(BigDecimal.valueOf(count), scale, RoundingMode.HALF_UP);
    }
}
```

Handle empty groups explicitly; division by zero is not a meaningful average. If sorting all groups is unnecessary, avoid the extra O(n log n) sorting cost.


**Further question: How do you avoid sorting every group when only the top employee is needed?**

Use a downstream maxBy collector or maintain a maximum per group rather than sorting the entire group. Sorting costs O(m log m) for a group of size m, while finding a maximum is O(m). Define tie-breaking and null salary policy explicitly.


## Count the frequency of each item

```java
Map<String, Long> frequencies = items.stream()
    .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));
```

Expected time is O(n) with a hash-based map and O(k) space for k distinct values. Use a map supplier such as TreeMap::new if sorted keys are required; that changes the expected time to O(n log k). Define null handling explicitly because collector/map implementations may differ in null-key support.


**Further question: When can groupingByConcurrent help?**

It can help a parallel pipeline aggregate into a concurrent map when the collector and downstream operations support the required semantics and contention is acceptable. Hot keys can still serialize updates, and unordered results may differ in iteration order. Benchmark against sequential grouping.


## groupingBy versus partitioningBy

`groupingBy` groups by an arbitrary classifier and can produce any number of buckets. `partitioningBy` classifies using a Predicate and creates the true/false partitions. Both support downstream collectors such as counting, mapping, summing, reducing and collectingAndThen.

Use partitioningBy when the domain is genuinely binary; use groupingBy for categories such as department, status or transaction type. A partition may contain an empty list/count; do not assume both sides are non-empty.


**Further question: When is partitioningBy clearer than groupingBy?**

Use partitioningBy for a boolean predicate that divides elements into true and false groups. Use groupingBy when there are multiple classification keys or a meaningful classifier value. Both can accept downstream collectors for counts, sums or nested reductions.


## map versus flatMap

`map` transforms one input element into one output element. `flatMap` transforms one input into a stream of outputs and flattens those nested streams into one pipeline. For example, map an order to its list of line items, then flatMap to process every line item.

```java
List<LineItem> allItems = orders.stream()
    .flatMap(order -> order.items().stream())
    .toList();
```

Close resource-backed streams (for example, Files.lines) with try-with-resources. Do not return a stream backed by a resource that has already been closed.


**Further question: When does flatMap outperform a nested loop, and when is a loop clearer?**

flatMap is expressive when each input naturally maps to a stream of outputs and the pipeline remains readable. It is not inherently faster; nested loops may be clearer for indexed access, early exits, complex state or performance-sensitive hot paths. Benchmark representative data before choosing on speed.


## reduce versus collect

`reduce` combines elements into a single value using an associative accumulator (and, for parallel reduction, a compatible combiner). It is suited to immutable reductions such as sum/product or combining values into one result.

`collect` uses a mutable reduction container and a Collector with supplier, accumulator, combiner and optional finisher. It is suited to building lists, maps and grouped summaries. Do not use reduce with a mutable identity such as ArrayList; use collect instead.

For parallel correctness, the reduction must be associative and the combiner must correctly merge partial results. Floating-point addition is not mathematically associative due to rounding, so parallel sums can differ slightly from sequential sums.



**Further question: Why must a parallel reduction be associative?**

The runtime may split input into partitions and combine partial results in a different grouping. Associativity means regrouping does not change the result, so (a op b) op c equals a op (b op c). Subtraction and floating-point addition do not satisfy exact mathematical associativity; use an operation and numeric model whose semantics tolerate parallel regrouping.


### What must a custom Collector guarantee?

A `Collector<T, A, R>` describes a mutable reduction using four cooperating functions: `supplier` creates an accumulation container, `accumulator` folds an input element into it, `combiner` merges partial containers, and `finisher` converts the accumulated state to the final result. The collector contract requires identity and associativity constraints so a partitioned computation is equivalent to a sequential one.

For a parallel stream, the supplier may be called more than once. Each call must return a fresh container; sharing one mutable list across suppliers is incorrect. The combiner must merge partial results correctly and be compatible with the accumulator. A collector is not automatically safe for concurrent accumulation just because the stream is parallel.

The characteristics communicate additional properties:
- `CONCURRENT`: the accumulator can be called concurrently on the same result container.
- `UNORDERED`: the result does not depend on encounter order.
- `IDENTITY_FINISH`: the intermediate container can be treated as the final result without a transforming finisher.

A concurrent reduction is only eligible when the stream is parallel, the collector is `CONCURRENT`, and either the stream is unordered or the collector is `UNORDERED`. If encounter order matters, a concurrent unordered collector may change the result's ordering semantics.

```java
Collector<String, StringJoiner, String> joiningWithPipe =
    Collector.of(
        () -> new StringJoiner("|"),
        StringJoiner::add,
        StringJoiner::merge,
        StringJoiner::toString
    );

String result = values.stream().collect(joiningWithPipe);
```

This collector is intended for ordered sequential or partition-and-combine use and joins values with a pipe delimiter; StringJoiner correctly preserves delimiters even when an input element is an empty string. It does not declare `CONCURRENT`. Its combiner preserves the order in which the left and right partial results are combined. A production collector must also define null handling, escaping/delimiter rules and memory limits if the input is untrusted or large.

**Further question:** Why can a collector that mutates a private ArrayList still be correct in a parallel stream? Because non-concurrent parallel collection can use isolated containers per partition and combine them; it does not require every accumulator call to share one container.


**Further question: Explain the supplier, accumulator, combiner and finisher contract.**

The supplier creates a fresh accumulation container; the accumulator incorporates one element; the combiner merges two partial containers; and the finisher converts accumulated state to the result. Identity and associativity constraints ensure partitioned and sequential reductions are equivalent. Declare CONCURRENT or UNORDERED only when the implementation truly satisfies those semantics.


## What is a functional interface?

A functional interface has exactly one abstract method (default/static methods do not count). It can be implemented with a lambda or method reference. Common types include Predicate<T> (boolean test), Function<T,R> (R apply), Consumer<T> (void accept), Supplier<T> (T get) and UnaryOperator<T> (T-to-T).

```java
Predicate<Employee> eligible = e -> e.active() && e.salary().signum() > 0;
Function<Employee, String> toName = Employee::name;
List<String> names = employees.stream().filter(eligible).map(toName).toList();
```

Captured local variables must be final or effectively final. Lambdas capture values/references; they do not automatically make captured mutable objects thread-safe.


**Further question: Can a functional interface contain default and static methods?**

Yes. It must have exactly one abstract method after accounting for methods matching public Object methods; default and static methods do not add abstract-method obligations. The @FunctionalInterface annotation asks the compiler to verify the contract.


## Why should stream operations avoid side effects?

Side effects make ordering, parallel execution and failure handling harder to reason about. A stream pipeline may execute lazily, may short-circuit, and a parallel stream may process elements on different threads and in different orders. Mutating a shared ArrayList from a parallel forEach is unsafe.

Prefer transformations and collectors. If an operation must cause an external effect (for example, publish a message), make the boundary explicit and consider partial failure: a stream does not provide transactionality or exactly-once side effects.


**Further question: Why is modifying an external ArrayList inside parallel forEach unsafe?**

Multiple worker threads may mutate the same non-thread-safe list concurrently, causing data races or corruption. Use a collector that owns isolated accumulation containers, or use a correctly synchronized concurrent structure when shared mutation is truly required.


## Sequential versus parallel streams

Parallel streams split a source using Spliterator, process partitions on worker threads (commonly the shared ForkJoinPool), then combine partial results. They can help for sufficiently large, CPU-bound, independent workloads with cheap splitting and associative reductions.

They can be slower when:
- The dataset is small or splitting/combining overhead dominates.
- Work blocks on network/database I/O.
- The source splits poorly or is highly imbalanced.
- The pipeline performs shared synchronization or allocation-heavy work.
- The common ForkJoinPool is saturated by unrelated tasks.

Benchmark with representative data and production-like concurrency. Do not use parallel streams as an ad hoc replacement for a bounded executor or as a way to parallelize database calls without controlling connection-pool pressure.


**Further question: How would you prevent a parallel stream from overwhelming a database?**

Do not issue unbounded blocking database calls from a parallel stream. Prefer batching, bounded executors, explicit concurrency limits and database-side joins/aggregation. The common ForkJoinPool is shared process capacity, not a database admission controller.


## Encounter order and findFirst versus findAny

Ordered streams preserve encounter order for operations that require it. `findFirst` honours encounter order and may constrain parallel execution. `findAny` may return any matching element and can be more flexible for parallel processing. Calling `unordered()` can enable optimizations only when the application does not require the original order.

A HashMap stream has no guaranteed encounter order. Never rely on an unspecified order for a business decision or deterministic API response.


**Further question: When can findAny be preferable to findFirst?**

findAny permits the implementation to return any matching element and can short-circuit more freely in parallel pipelines. findFirst must respect encounter order when one exists. Use findAny only when any match satisfies the business requirement.


## Optional and null handling

Optional is primarily intended as a return type for a possibly absent value, not as a universal replacement for nullable fields, method parameters or collections. Use `map`, `flatMap`, `filter` and `orElseGet` to compose absence. `orElse` evaluates its argument eagerly; `orElseGet` invokes the supplier only when empty.

Avoid calling `get()` without checking presence. Do not use Optional.get as a substitute for domain-specific error handling.


**Further question: What is the difference between Stream.toList() and Collectors.toList()?**

Stream.toList() returns an unmodifiable list (Java 16+). Collectors.toList() makes no guarantee about the concrete list type or mutability. If mutability or a specific implementation is required, request it explicitly with toCollection(ArrayList::new).


## Performance and correctness checklist

- Prefer primitive streams (`IntStream`, `LongStream`, `DoubleStream`) when they avoid boxing in numeric pipelines.
- Avoid repeated expensive work in a mapping function; precompute only when semantics remain correct.
- Use immutable outputs such as `Stream.toList()` (unmodifiable in modern JDKs) when mutation is not required; distinguish it from Collectors.toList(), whose mutability is not guaranteed by the API.
- Preserve deterministic ordering only when required; sorting costs O(n log n).
- Use explicit BigDecimal aggregation for monetary values.
- Do not assume a parallel stream is faster or safe for side effects.
- Close I/O-backed streams and handle exceptions at the boundary.


**Further question: How would you profile a stream pipeline before optimizing it?**

Measure end-to-end throughput and latency with representative input sizes and distributions, use JMH for isolated JVM microbenchmarks, and inspect allocation/CPU profiles. Check boxing, repeated traversal, stateful operations, poor splitting and contention. Preserve semantics and add correctness tests before comparing alternatives.



## What are IntStream, LongStream and DoubleStream?

They are primitive-specialized stream types that avoid much of the boxing and unboxing overhead associated with Stream<Integer>, Stream<Long> and Stream<Double>. They provide numeric operations such as sum, average, min and max, and can convert to or from object streams using mapToInt, boxed and related methods.

Use primitive streams when processing primitive numeric data at scale or when their numeric operations make the intent clearer. They do not automatically make every pipeline faster; conversion, allocation, source splitting and downstream work still matter. IntStream.sum() can overflow an int, so choose LongStream or checked/wider arithmetic when the domain range requires it.

**Further question: Why can IntStream.sum() overflow?**

It accumulates into a 32-bit signed int, so a mathematical total outside the int range wraps according to Java integer arithmetic. Use mapToLong or another explicitly wider representation when the possible total exceeds that range, and use checked arithmetic if overflow must be rejected rather than wrapped.
