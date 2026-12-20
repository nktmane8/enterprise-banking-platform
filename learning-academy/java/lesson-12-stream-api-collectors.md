# Java 17 Lesson 12 — Stream API and Collectors

> **Curriculum order:** 8 — Stream API and collectors  
> **Status:** Authored with an executable Java 17 lab; exact-head CI and review pending  
> **Lab:** `java-learning-labs`, package `com.enterprisebanking.learning.streams`  
> **Data:** Synthetic transaction records only

## What you will learn

By the end of this lesson, you should be able to:

- Explain why streams exist and when a normal loop is clearer.
- Read a pipeline from its source through intermediate operations to a terminal operation.
- Explain laziness, traversal, short-circuiting and stateful operations.
- Choose between `map`, `flatMap`, `filter`, `sorted`, `distinct`, `reduce` and `collect`.
- Group, partition and aggregate data using downstream collectors.
- Explain the five parts of a `Collector`: supplier, accumulator, combiner, finisher and characteristics.
- Decide when parallel streams are appropriate and explain their ordering and concurrency risks.
- Build and test a custom collector without losing exact monetary precision.

The lab analyses an in-memory list of synthetic transaction records. It does not authorize payments, update balances, persist transactions or call external services.

## Step 0 — Start with a business problem

Assume a reporting service receives a batch of transaction records. It needs to:

1. Select settled debit transactions.
2. Calculate the debit total for each account.
3. Count transactions by status.
4. Find settled transactions above a threshold.
5. Return the largest settled debits in deterministic order.

A loop can implement all of this. The difficulty is not that loops are wrong; it is that each new report can repeat filtering, grouping, sorting and accumulation logic. Streams provide a composable way to express a data-processing pipeline.

A stream is **not a collection**. A collection stores elements. A stream describes a sequence of operations to process elements from a source. It normally does not store the results of those operations.

## Step 1 — Understand the pipeline

A stream pipeline has three parts:

```text
Source -> Intermediate operations -> Terminal operation
```

- **Source:** a collection, array, generated sequence, I/O source or another stream source.
- **Intermediate operation:** transforms or filters the stream and returns another stream.
- **Terminal operation:** produces a result or side effect and triggers traversal.

Example:

~~~java
BigDecimal settledDebitTotal = transactions.stream()
        .filter(tx -> tx.type() == TransactionRecord.Type.DEBIT)
        .filter(tx -> tx.status() == TransactionRecord.Status.SETTLED)
        .map(TransactionRecord::amount)
        .reduce(BigDecimal.ZERO, BigDecimal::add);
~~~

Read this from top to bottom:

1. Start a stream over the transaction list.
2. Keep only debit records.
3. Keep only settled records.
4. Transform each remaining record into its amount.
5. Add the amounts and return one result.

The pipeline is declarative: it describes *what* should happen. The stream implementation controls traversal and execution.

### What happens inside the JDK?

The public Stream API is a contract; exact implementation classes are JDK details. In OpenJDK 17, reference streams are commonly represented by pipeline stages built on `AbstractPipeline` (with reference stages such as `ReferencePipeline`). Intermediate stages are linked rather than eagerly materializing a new collection after every operation. When a terminal operation runs, the pipeline connects stage logic through internal `Sink` wrappers and traverses the source using a `Spliterator`. Stateless stages such as filter and map can be fused into one traversal. Stateful stages such as sorted or distinct may need buffering or retained state.

A collection's `Spliterator` can report characteristics such as `ORDERED`, `SIZED`, `DISTINCT`, `SORTED`, `NONNULL`, `IMMUTABLE` and `CONCURRENT`. These characteristics help the implementation choose traversal and splitting strategies. Do not code against internal class names or assume every source has every characteristic; rely on the Stream/Spliterator contracts.

## Step 2 — Learn laziness and execution timing

Intermediate operations are lazy. Calling `filter`, `map` or `sorted` does not normally process the source immediately. The terminal operation triggers the pipeline.

~~~java
Stream<TransactionRecord> pipeline = transactions.stream()
        .filter(tx -> tx.status() == TransactionRecord.Status.SETTLED)
        .peek(tx -> System.out.println("Selected " + tx.transactionId()));

// No traversal has happened yet.
// The terminal operation triggers evaluation.
long count = pipeline.count();
~~~

Use `peek` only as a debugging aid. Do not build business logic, persistence or mandatory auditing around it: optimizations and short-circuiting can mean not every element reaches every stage.

A stream is single-use. Once a terminal operation consumes it, do not attempt another terminal operation on the same stream. Create a new stream from the source when another traversal is required.

### Intermediate operations

| Operation | Purpose | Important behaviour |
|---|---|---|
| `filter` | Keep matching elements | Stateless; preserves encounter order when the source has one |
| `map` | Transform one element into one value | Stateless; one input produces one output |
| `flatMap` | Transform one element into zero or more values and flatten them | Useful for nested collections |
| `distinct` | Remove duplicates | Stateful; relies on `equals` and `hashCode` |
| `sorted` | Order elements | Stateful; generally must see all input before emitting sorted output |
| `limit` / `skip` | Bound or skip elements | `limit` is short-circuiting; `skip` discards preceding elements and can be costly for ordered parallel streams |
| `peek` | Observe elements while debugging | Not a reliable business side-effect boundary |

### Terminal operations

| Operation | Purpose |
|---|---|
| `collect` | Accumulate into a collection or domain result |
| `reduce` | Combine elements into one value |
| `count` | Count elements |
| `min` / `max` | Select an extremum |
| `findFirst` / `findAny` | Find an element |
| `anyMatch` / `allMatch` / `noneMatch` | Test a condition; can short-circuit |
| `forEach` / `forEachOrdered` | Perform a terminal action |

A pipeline can short-circuit when the terminal operation does not need every element. For example, `anyMatch` can stop as soon as it finds a match. A stateful operation such as `sorted` may still need to consume the full source before a later `limit` can choose the top values.

## Step 3 — Choose map, flatMap, reduce and collect correctly

### map versus flatMap

Use `map` when one input becomes one output:

~~~java
List<BigDecimal> amounts = transactions.stream()
        .map(TransactionRecord::amount)
        .toList();
~~~

Use `flatMap` when each input produces a stream of values and you want one flattened stream:

~~~java
List<String> references = accountStatements.stream()
        .flatMap(statement -> statement.transactionReferences().stream())
        .distinct()
        .toList();
~~~

### reduce versus collect

Use `reduce` for an associative combination into an immutable result, such as adding `BigDecimal` values:

~~~java
BigDecimal total = amounts.stream()
        .reduce(BigDecimal.ZERO, BigDecimal::add);
~~~

Use `collect` when the operation needs a mutable accumulation container or a structured result. Do not use a mutable object as the identity of a three-argument `reduce`; parallel reduction can expose incorrect sharing/combination behaviour. Use a collector with a supplier that creates independent accumulation containers.

### toList and Collectors.toList

- `Stream.toList()` returns an unmodifiable list.
- `Collectors.toList()` does not promise a particular list implementation or mutability.
- If callers require an explicit mutable `ArrayList`, use `Collectors.toCollection(ArrayList::new)`.
- If callers require an immutable defensive result, use `toList()` or an explicit immutable-copy finisher.

Do not let callers depend on unspecified mutability.

## Step 4 — Use collectors for grouping and reporting

The JDK provides collectors for common aggregation patterns.

~~~java
Map<String, BigDecimal> totalsByAccount = transactions.stream()
        .filter(tx -> tx.type() == TransactionRecord.Type.DEBIT)
        .filter(tx -> tx.status() == TransactionRecord.Status.SETTLED)
        .collect(Collectors.groupingBy(
                TransactionRecord::accountId,
                TreeMap::new,
                Collectors.reducing(
                        BigDecimal.ZERO,
                        TransactionRecord::amount,
                        BigDecimal::add)));
~~~

The outer collector groups by account. The downstream `reducing` collector combines amounts inside each group.

Useful collectors include:

- `groupingBy`: create groups using a classifier; it normally produces a non-concurrent map and may need partial-map merging in parallel pipelines.
- `groupingByConcurrent`: concurrent grouping for suitable unordered/parallel workloads; do not expect encounter-order preservation.
- `partitioningBy`: split into the two Boolean groups for a predicate.
- `counting`: count elements.
- `mapping`: transform values before applying another collector.
- `filtering`: filter elements inside a downstream group (Java 9+).
- `summingInt`, `summingLong`, `averagingInt`, `summarizingLong`: numeric summaries; choose the numeric representation carefully.
- `reducing`: combine values using an identity and associative operation.
- `collectingAndThen`: apply a finishing transformation, such as making a list immutable.
- `toMap`: create key/value maps; provide a merge function when duplicate keys are possible.

A common production defect is using `toMap(keyMapper, valueMapper)` when duplicate keys are possible. The two-argument overload throws `IllegalStateException` for duplicate keys. Decide explicitly whether duplicates should be rejected, summed, merged by version or resolved by a deterministic rule.

For monetary values, keep `BigDecimal` through the aggregation. Avoid converting to `double` for convenience: binary floating-point cannot exactly represent many decimal fractions, and `averagingDouble` is not an exact monetary average. For primitive numeric workloads, inspect `IntStream`, `LongStream` and `DoubleStream`, or `mapToLong`/ `mapToInt`, to avoid unnecessary boxing; use them only when their primitive domain matches the data.

## Step 5 — Understand the Collector contract

A collector has four type parameters/concepts:

```text
Collector<T, A, R>
T = input element
A = mutable intermediate accumulation type
R = final result type
```

Its five parts are:

1. **Supplier:** creates a fresh empty accumulator.
2. **Accumulator:** incorporates one input element into an accumulator.
3. **Combiner:** merges two partial accumulators. This is essential for parallel reduction.
4. **Finisher:** transforms the accumulator into the final result.
5. **Characteristics:** describe properties such as `IDENTITY_FINISH`, `UNORDERED` and `CONCURRENT`.

For a collector to be safe in parallel, partial results must combine consistently with sequential accumulation. The combination must respect the collector's identity and associativity constraints. A non-concurrent collector can still be used by a parallel stream: the framework creates isolated partial accumulators and combines them. Do not mark a collector `CONCURRENT` unless the same accumulator can safely accept concurrent updates.

The lab's custom collector accumulates a `BigDecimal` total and a count. Each partition gets its own accumulator. The combiner adds both partial totals and counts, and the finisher returns an immutable `TransactionAmountSummary`.

## Step 6 — Understand parallel streams before using them

A parallel stream may split the source into partitions, process partitions on worker threads and combine partial results. For standard collection sources, splitting is commonly driven by a `Spliterator`. Parallel stream tasks commonly use the shared ForkJoin common pool.

Parallel streams are not automatically faster.

Use them only after measuring a CPU-bound workload with enough data and sufficiently cheap per-element work. Consider:

- **Splitting cost:** small collections or expensive splitting can erase any benefit.
- **Combining cost:** grouping and reduction may require substantial merging.
- **Ordering:** `forEach` does not preserve encounter order; `forEachOrdered` does, with potential coordination cost. `findAny` may return any matching element.
- **Shared mutable state:** never append to an ordinary shared `ArrayList` or update a shared `HashMap` from a parallel `forEach`.
- **Blocking work:** do not use the common pool for blocking database, HTTP or file operations as a general-purpose executor.
- **Thread-local context:** do not assume request context, security context or MDC values automatically propagate.
- **Database work:** a parallel stream does not create a transaction across database calls and can overload a connection pool.
- **Determinism:** define tie-breaking and ordering explicitly if the result is used for reports or reconciliation.

The custom collector test compares sequential and parallel results for correctness. It does not claim that parallel execution is faster.

## Step 7 — Inspect the executable lab

The lab contains:

- `TransactionRecord`: immutable synthetic transaction data with validation.
- `TransactionAmountSummary`: immutable total/count result.
- `TransactionAnalytics`: grouping, downstream aggregation, partitioning, deterministic top-N, reduction and a custom collector.
- `TransactionAnalyticsTest`: JUnit 5 tests for expected values, exact decimal arithmetic, ordering, immutability, empty input, invalid boundaries and parallel-combiner correctness.

Key methods:

~~~java
Map<String, BigDecimal> totals =
        TransactionAnalytics.settledDebitTotalsByAccount(records);

Map<Boolean, List<TransactionRecord>> highValue =
        TransactionAnalytics.partitionSettledByAmount(
                records, new BigDecimal("1000.00"));

List<TransactionRecord> topTen =
        TransactionAnalytics.topSettledDebits(records, 10);

TransactionAmountSummary summary =
        TransactionAnalytics.summarizeSettledDebits(records);
~~~

The example snapshots the input using `List.copyOf`, so a null list or null element is rejected at the boundary. It returns immutable maps/lists. The account grouping uses a `TreeMap` to make key order deterministic. Top-N uses amount descending and transaction ID ascending as a tie-breaker.

All amounts in the fixture are assumed to share one currency. A real multi-currency report must group by currency or convert under an explicit, auditable FX policy before adding values.

## Step 8 — Correctness, complexity and failure cases

For (n) transaction records and (k) distinct account IDs:

| Operation | Expected time | Additional space |
|---|---:|---:|
| Filter + reduce total | (O(n)) | (O(1)) accumulator, excluding the input snapshot |
| Group by account | Expected (O(n)) | (O(k)) groups plus retained grouped values |
| Group + exact debit reduction | Expected (O(n)) | (O(k)) |
| Partition settled records | (O(n)) | (O(n)) output lists |
| Sort then top-N | (O(n log n)) | (O(n)) buffering in the general case |
| Custom summary collector | (O(n)) | (O(p)) partial accumulators for (p) parallel partitions |

The input snapshot itself costs (O(n)) time and references. Collector/grouping costs depend on the selected data structure and downstream collector.

Important correctness points:

- `reduce` needs an identity and associative accumulator/combiner. Subtraction is not associative and is not a safe parallel reduction operator.
- A collector combiner must merge partial state correctly. Returning one partial accumulator without incorporating the other loses data.
- `BigDecimal.add` preserves decimal arithmetic; do not use `double` for money totals.
- `sorted().limit(n)` is not a constant-memory top-N algorithm; sorting generally processes and buffers all input.
- A stream pipeline is not a transaction. Exceptions abort the terminal operation, but external side effects already performed are not rolled back.
- Streams do not make a mutable source safe for concurrent modification. The lab snapshots the list before processing.
- A stream cannot be reused after a terminal operation.
- Null elements should be rejected or handled intentionally; do not assume every stream operation has a useful null policy.
- A collector that uses mutable state must not be shared concurrently unless it correctly declares and implements concurrent semantics.

## Step 9 — Run the tests

From the repository root:

~~~bash
mvn -f java-learning-labs/pom.xml -Dtest=TransactionAnalyticsTest test
mvn -f java-learning-labs/pom.xml clean verify
~~~

The Maven compiler release is Java 17. CI also runs the same project on Java 21 to detect runtime compatibility issues; Java 21 APIs are not used by this lesson.

## Step 10 — Exercises

1. Add a method that returns settled credit totals by account without duplicating the grouping algorithm.
2. Add a downstream collector that returns the count and total amount per account.
3. Add a `toMap` example with duplicate transaction IDs and implement an explicit merge/rejection policy.
4. Add a `flatMap` exercise that flattens statement records into transaction references.
5. Add a test for a large batch and explain why `sorted().limit(10)` still performs a full sort.
6. Compare sequential and parallel results for a larger deterministic fixture. Do not claim a speed-up without a repeatable benchmark.
7. Explain why a side effect inside `peek` or `forEach` is not a substitute for a transactional persistence boundary.

Completion requires all tests to pass on Java 17 and Java 21, a correct explanation of laziness and the collector combiner, and the ability to justify when a loop is clearer than a stream.

## Senior interview answer

**Question: How does the Java Stream API work, and how do you use collectors in an enterprise application?**

A stream is a pipeline over a data source, not a data structure that stores elements. Intermediate operations such as filter, map, flatMap and sorted describe transformations; they are generally lazy, and traversal begins when a terminal operation such as collect, reduce, count or findFirst is invoked. A pipeline can short-circuit when the terminal operation does not need all elements. In an enterprise reporting flow, I use streams to filter transaction records, group them by account, partition them by a business predicate and aggregate exact BigDecimal values. Collectors encapsulate the accumulation contract: a supplier creates state, an accumulator adds an element, a combiner merges partial state, a finisher creates the result, and characteristics describe constraints such as concurrency and ordering. For immutable associative values, reduce is appropriate; for mutable or structured aggregation, collect is clearer. Parallel streams can split work through a Spliterator and commonly use the ForkJoin common pool, but they are not automatically faster and can introduce ordering, shared-state, blocking and context-propagation problems. I measure before using them, avoid blocking I/O in the common pool, define deterministic tie-breakers, and keep financial side effects outside the stream pipeline. A stream improves expression of in-memory transformations; it does not provide transactionality, authorization or distributed consistency.

### Senior follow-up questions

1. **Why are intermediate operations lazy?** They build a pipeline description so the terminal operation can traverse the source and avoid work for elements that do not contribute to the result.
2. **What is the difference between map and flatMap?** map creates one output per input; flatMap maps each input to a stream and flattens the resulting streams.
3. **When do you use reduce versus collect?** reduce combines values into one result with an associative operation; collect uses a supplier/accumulator/combiner/finisher contract for mutable or structured aggregation.
4. **Why must a parallel reduction be associative?** The runtime may split input and combine partial results in a different grouping. A non-associative operation can produce a different answer.
5. **Can a non-concurrent collector run in parallel?** Yes. Each partition gets an isolated accumulator and the combiner merges partial results. CONCURRENT is only for collectors that support shared concurrent accumulation.
6. **What is the difference between groupingBy and groupingByConcurrent?** groupingBy builds a normal map and may require merging partial maps; groupingByConcurrent is concurrent and generally does not preserve encounter order.
7. **Why can sorted().limit(10) be expensive?** Sorting is stateful and generally needs all input before it can determine the first ten sorted elements.
8. **Does parallelStream use a dedicated executor?** Standard parallel streams commonly use the ForkJoin common pool. Do not assume a request-specific executor or automatic context propagation.
9. **Why is BigDecimal preferable to double for monetary aggregation?** BigDecimal provides decimal arithmetic suitable for exact decimal amounts; double uses binary floating-point and can introduce representation error.
10. **When is a loop preferable?** When the algorithm needs complex control flow, early exits with resource handling, stateful steps, checked-exception management or a simple sequence that is clearer imperatively.

