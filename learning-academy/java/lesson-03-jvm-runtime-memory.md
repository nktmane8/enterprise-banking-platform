# Java Lesson 03 — JVM Runtime, Memory, Class Loading and JIT

## Learning outcomes

After this lesson, you should be able to:

- Distinguish JVM runtime data areas and Java heap from total process/container memory.
- Explain object reachability, GC roots, allocation pressure and retained heap.
- Describe class loading, linking, initialization and class-loader retention.
- Explain how HotSpot tiered compilation and JIT optimizations affect observed execution and allocation.
- Classify common memory failures and collect evidence safely in a local/test environment.

This lesson describes the Java 17 language/runtime contract and typical HotSpot behaviour. The Java Virtual Machine Specification defines runtime areas; details such as Metaspace, TLABs, G1 regions and compilation tiers are implementation-specific and can vary by JVM build and flags.

## 1. Runtime data areas

| Area | Scope | Purpose | Typical symptom |
|---|---|---|---|
| Heap | Shared | Objects and arrays; managed by GC | `OutOfMemoryError: Java heap space` |
| Java stack | Per thread | Frames, local execution state and operand stacks | `StackOverflowError`; native-memory pressure with many threads |
| PC register | Per thread | Current JVM instruction position for the executing thread | Rarely a direct tuning target |
| Method area | Shared, JVM specification concept | Runtime constant pools, method/class data and code | Implementation-specific |
| Native method stack | Per thread / implementation-specific | Native method execution support | Native stack/resource failures |

In HotSpot, class metadata is stored in **Metaspace**, which uses native memory. The JIT code cache also uses native memory. Direct byte buffers, JNI allocations, thread stacks, GC structures and other native allocations contribute to process memory.

**Important distinction:** `-Xmx` limits the Java heap; it does not cap total process RSS or container memory. A process can exceed its container limit while heap usage is below `-Xmx`.

## 2. Heap allocation and object reachability

The heap is shared by application threads. HotSpot commonly uses Thread-Local Allocation Buffers (TLABs) to make many small allocations cheap: a thread can allocate from its local region without contending on a global allocation path for every object. Large or exceptional allocations may use a different path.

A simplified generational mental model is useful:
- New objects are commonly allocated in young-generation regions.
- Objects surviving collections may be copied or promoted.
- Long-lived objects contribute to the old-generation live set.

Do not treat Eden/Survivor/Old as a universal physical layout. G1 uses regions and remembered sets; collectors differ in their organisation and collection strategy.

An object is eligible for collection when it is no longer reachable from the JVM's live roots. Typical root categories include references from active thread stacks/registers, static fields, JNI handles and JVM-internal references. Eligibility does not mean immediate reclamation.

A **memory leak in Java** usually means references remain reachable after the application no longer needs the objects. Common retaining paths include static collections, unbounded caches, listeners that are never deregistered, ThreadLocals on long-lived threads, executor queues and class-loader references.

### Allocation rate versus retained heap

- **Allocation rate** measures how quickly new objects are created. A high rate can cause frequent collections and CPU churn even when the live set remains stable.
- **Retained heap** is memory kept alive through reference paths. A rising post-GC live set often points to retention or an intentionally growing workload.
- **Heap occupancy** at one instant is not enough to diagnose a leak. Compare trends under comparable load and after collections.

## 3. Thread stacks and frames

Each Java thread has a JVM stack. A method invocation creates a frame; returning from the method removes that frame. A frame conceptually contains local-variable slots, an operand stack, runtime constant-pool context and return/exception bookkeeping.

A local variable that references an object is not the same thing as the object itself. Also, do not claim that every local variable is physically stored on the native machine stack: the JIT may keep values in registers, eliminate them or transform the execution representation.

`StackOverflowError` commonly results from unbounded/deep recursion. Investigate recursion depth, cyclic traversal, input bounds and accidental recursion before increasing `-Xss`. More threads also mean more native stack reservation/commit pressure.

## 4. Class loading, linking and initialization

The lifecycle is commonly explained in these stages:

1. **Loading:** locate the binary representation and create the `Class` object.
2. **Linking:** verify bytecode/type correctness, prepare static storage with default values, and resolve symbolic references. Resolution may be lazy.
3. **Initialization:** execute class initialization logic (`<clinit>`), including static field initializers and static initializer blocks, under JVM initialization rules.

The built-in class-loader delegation model is commonly parent-first, but custom loaders and frameworks can use different delegation strategies. Do not assume every environment follows a single parent-first rule.

Class unloading is possible when a class's defining class loader can be reclaimed and JVM conditions permit unloading. A class-loader leak can occur when a supposedly retired application/plugin loader remains reachable through a thread, ThreadLocal, static registry, callback or executor.

## 5. JIT compilation and runtime optimization

HotSpot commonly uses tiered compilation: code may begin interpreted, then be compiled at different optimization levels as profiling identifies hot methods/loops. The JIT uses runtime observations to optimize frequently executed paths.

Relevant concepts:

- **Inlining:** replace a call with the callee body when profitable, enabling further optimization.
- **Escape analysis:** analyse whether an object escapes a method/thread scope.
- **Scalar replacement:** an object that does not need identity may be decomposed into scalar values; this can eliminate an allocation. Do not describe this as a guarantee that the object is allocated on the stack.
- **Deoptimization:** optimized code can be invalidated and execution can return to a less-optimized representation when assumptions no longer hold.
- **Code cache:** stores generated native code; it is distinct from the Java heap.

Microbenchmarks must account for warm-up, dead-code elimination, constant folding, JIT compilation and measurement noise. Use JMH for controlled microbenchmarks rather than hand-written loops and wall-clock timing.

## 6. Garbage collection and Java 17 context

Garbage collectors trade throughput, CPU overhead, memory footprint and pause-time behaviour. G1 is the default collector in typical server-class HotSpot configurations in Java 17, but verify actual flags and runtime. ZGC is available in Java 17 as a low-latency option; collector availability and behaviour depend on the exact JDK build and configuration.

Understand these signals:
- Allocation rate and allocation hot spots.
- Post-collection live set and promotion pressure.
- Pause duration/frequency and safepoints.
- Concurrent GC CPU usage and throughput impact.
- Humongous/large-object behaviour for the selected collector.
- Native memory and direct-buffer usage outside the heap.

A larger heap may reduce collection frequency but increases memory reservation and can change collection behaviour. It does not repair unbounded retention, native-memory leaks or thread exhaustion.

## 7. Failure classification

| Failure | What it usually means | First evidence to collect |
|---|---|---|
| `Java heap space` | Heap allocation could not be satisfied | GC log, heap histogram/dump, retained paths, `-Xmx` |
| `GC overhead limit exceeded` | Excessive GC time with little progress under the configured policy | GC log, post-GC live set, allocation/retention |
| `Metaspace` | Class metadata native-memory pressure | Class-loader statistics, class load/unload trend, NMT |
| `Direct buffer memory` | Direct-buffer native allocation pressure | Direct-buffer pools, allocation/release paths, NMT |
| `unable to create native thread` | OS/container thread or memory resource limit | Thread count, `-Xss`, process limits, container memory |
| `StackOverflowError` | A thread exceeded its stack capacity | Thread dump, recursion/cycle analysis, `-Xss` |

## 8. Safe diagnostic workflow

1. Capture the exact exception, JVM version, flags, container limit and process exit reason.
2. Compare heap metrics with process RSS and container memory; they are not interchangeable.
3. Enable unified GC logging in a controlled environment, for example `-Xlog:gc*,safepoint:file=gc.log:time,uptime,level,tags`.
4. Use `jcmd <pid> GC.heap_info` and `jcmd <pid> GC.class_histogram` to inspect heap state. Treat histograms as potentially expensive on large heaps.
5. Capture a heap dump only when approved and storage capacity is sufficient: `jcmd <pid> GC.heap_dump /secure/path/heap.hprof`.
6. Inspect dominator trees, retained sizes and reference paths. Heap dumps may contain sensitive customer data; restrict access, retention and transfer.
7. For native memory, start the JVM with `-XX:NativeMemoryTracking=summary` (or `detail`) and inspect with `jcmd <pid> VM.native_memory summary`. NMT must be enabled at startup and adds overhead.
8. Use `jcmd <pid> Thread.print` for thread state and `jcmd <pid> JFR.start` for a controlled Java Flight Recorder capture.
9. Correlate evidence with traffic, cache cardinality, deployment/reload events, batch jobs and request latency.
10. Change one variable at a time and validate with representative workload measurements.

Never run deliberate OOM, thread-exhaustion or stack-overflow experiments on shared or production infrastructure.

## 9. Executable learning lab

Run the isolated Java 17 lab:

~~~bash
mvn -f java-learning-labs/pom.xml clean verify
~~~

The `jvm` package contains:

- `RuntimeHeapSnapshot`: samples approximate used, committed and maximum Java-heap bytes from `Runtime`. It is not a process-memory or container-memory probe; readings can change immediately.
- `RetentionBuffer<T>`: a deliberately single-threaded bounded collection that makes strong-reference retention, eviction and explicit release visible without relying on nondeterministic GC timing.

The tests verify non-negative heap counters, capacity calculations, bounded retention, eviction order, immutable snapshots, release semantics and invalid inputs. They intentionally do not assert that `System.gc()` runs or that a particular object is reclaimed.

## 10. Enterprise and banking scenarios

- An API loads an unbounded transaction history into a list: allocation spikes and heap pressure. Use bounded pagination or streaming with explicit resource closure.
- A cache retains every customer lookup indefinitely: the live set grows. Define capacity, expiry, invalidation and cardinality metrics.
- A long-lived executor thread retains request context through ThreadLocal: references can survive request completion. Clear ThreadLocals in `finally` or use framework-managed context propagation.
- Repeated plugin/application reloads retain old class loaders: inspect thread, static and executor references alongside Metaspace trends.
- A service creates one platform thread per request: native thread/stack pressure can exhaust container resources before Java heap reaches `-Xmx`.
- A high allocation-rate transformation creates many short-lived intermediate objects: profile allocation sites before rewriting code; modern JIT optimizations may already eliminate some allocations.

## 11. Senior interview answer

**Question: How would you investigate a Java service whose p99 latency is rising and memory usage keeps increasing?**

Start by separating Java heap from process/container memory and classifying the symptom. Correlate p99 with GC pauses, safepoints, allocation rate, post-GC live set, thread count and native memory. Use GC logs/JFR for temporal evidence, heap histograms/dumps for retained-object paths, thread dumps for blocked or excessive threads, and NMT/class-loader statistics for native/Metaspace growth. Form a hypothesis—allocation churn, retained references, cache cardinality, thread growth or native buffers—then change one cause and validate under representative load. Avoid increasing `-Xmx` until the evidence shows heap capacity, rather than retention or native pressure, is the constraint.

## 12. Follow-up questions

1. Why can a JVM process be OOM-killed while heap usage is below `-Xmx`?
2. How do GC roots and a dominator tree help find a memory leak?
3. What is the difference between allocation rate and post-GC live set?
4. How can a ThreadLocal cause a class-loader leak?
5. Why does escape analysis not mean Java objects are generally allocated on the stack?
6. What is the difference between class loading, linking and initialization?
7. Why should a JMH benchmark warm up, and how can dead-code elimination invalidate a benchmark?
8. When would you investigate native memory instead of taking a heap dump?

## Exercises and completion criteria

1. Run the tests and explain why the retention lab does not call `System.gc()`.
2. Change the retention buffer capacity and show how the maximum retained reference count changes.
3. Explain why a heap snapshot cannot report total process RSS.
4. Draw the class-loading lifecycle and identify where static initialization runs.
5. Compare allocation churn with a growing post-GC live set.
6. Prepare a safe local diagnostic command sequence for a heap OOM and a Metaspace OOM.

**Completion criteria:** explain runtime areas, reachability and collector trade-offs; distinguish Java heap from native/process memory; describe class loading and JIT basics; run the bounded-retention/heap-snapshot lab; and present an evidence-driven diagnostic workflow.

