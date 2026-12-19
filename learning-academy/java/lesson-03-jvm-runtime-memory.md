# Java Lesson 03 — JVM Runtime Memory: Heap, Stack and Metaspace

## Learning outcomes
Explain where Java objects and method frames are represented at runtime, distinguish heap from thread stacks and Metaspace, understand reachability and garbage collection, and diagnose common memory failures.

This is a conceptual model of a typical HotSpot JVM. Exact implementation details vary by JVM, release, flags and runtime optimizations.

## 1. Start with a small program

~~~java
public class MemoryExample {
    public static void main(String[] args) {
        Customer customer = new Customer("C-100");
        process(customer);
    }

    static void process(Customer customer) {
        String status = "ACTIVE";
        System.out.println(customer.id() + status);
    }

    record Customer(String id) {}
}
~~~

The JVM loads class metadata, creates a main-thread stack frame, allocates objects as required, executes bytecode and may compile hot code. The physical placement of every value is not a simple one-variable-one-memory-slot rule: JIT compilation can optimize or eliminate allocations.

## 2. Runtime memory areas

| Area | Purpose | Typical failure |
|---|---|---|
| Heap | Object allocation; shared by application threads | OutOfMemoryError: Java heap space |
| Java thread stack | Per-thread frames and call bookkeeping | StackOverflowError; native-thread/resource exhaustion |
| Metaspace | Class metadata in native memory in HotSpot | OutOfMemoryError: Metaspace |
| Code cache | JIT-compiled native code | Code-cache exhaustion / compiler pressure |
| PC register | Per-thread bytecode instruction position (conceptually) | Rarely a direct application tuning target |
| Native method stack | Native execution support; implementation-specific | Native memory / stack-related failures |

These are not one contiguous heap. The Java heap and several runtime structures have different allocation and management characteristics.

## 3. Heap and object reachability

The heap is generally where objects and arrays are allocated. It is shared across Java threads.

A useful generational mental model:
- **Young generation:** new objects are commonly allocated here.
- **Eden:** typical initial allocation region.
- **Survivor spaces:** objects that survive young collections may be copied or promoted.
- **Old generation:** longer-lived objects may be promoted or allocated here depending on collector and configuration.

This is a teaching model, not a guarantee that every collector uses identical regions. G1, for example, organizes the heap into regions and uses remembered sets.

An object is eligible for collection when it is no longer reachable from the JVM's live root set, such as active thread stacks, static references and JVM-managed references. Eligibility does not mean immediate collection.

A Java memory leak often means the application retains references to objects it no longer needs. GC cannot reclaim reachable objects just because the business operation has finished.

## 4. Stack and method frames

Each Java thread has its own JVM stack. Method invocation creates a frame; method return removes it.

A frame conceptually holds:
- Local variables and parameters.
- Operand-stack state used by bytecode execution.
- Runtime constant-pool context for the method's class.
- Return and exception-handling bookkeeping.

A local variable that refers to an object does not mean the entire object is stored in the stack frame. The reference and object have distinct runtime roles. JIT optimization can further change physical representation.

### StackOverflowError
A common cause is unbounded or excessively deep recursion:

~~~java
static void recurse() {
    recurse();
}
~~~

Each call needs execution state. Eventually the thread's stack limit is reached. Do not solve every stack overflow by increasing -Xss; inspect recursion, cycles, input bounds and call depth first.

## 5. Metaspace and class metadata

In HotSpot, class metadata is stored in native memory called Metaspace, not in the Java heap.

Potential causes of growth include repeated class loading, class-loader leaks, generated-class proliferation, redeployment patterns that retain old class loaders, and incorrect plugin/framework lifecycle management.

A class loader and its defined classes can generally be unloaded only when the relevant loader becomes unreachable and JVM unloading conditions are met.

## 6. Garbage collection in production

GC reclaims memory occupied by unreachable objects. It has CPU, latency and throughput costs.

Important concepts:
- Allocation rate: how quickly objects are created.
- Live set: memory occupied by objects that remain reachable.
- Collection frequency and duration.
- Pause time and tail latency.
- Promotion and old-generation pressure.
- Collector-specific large-object behaviour.
- Native memory outside the Java heap.

A high heap-used value after a collection is often more informative than a transient allocation spike. Diagnose trends, not one screenshot.

## 7. Production troubleshooting workflow

1. Identify the exact failure: heap OOM, Metaspace OOM, native allocation failure, thread creation failure or stack overflow.
2. Check container memory limit, JVM flags and process RSS.
3. Inspect GC logs and allocation/heap metrics.
4. Capture a heap dump when safe and approved.
5. Analyze dominator tree, retained size and reference paths.
6. Check thread count, thread dumps and stack sizes.
7. Inspect class-loader statistics and native memory tracking where enabled.
8. Correlate growth with traffic, deployment, batch jobs and cache cardinality.
9. Reproduce with representative load and verify the fix with measurements.

Useful tools include jcmd, jstack, jmap (where supported), Java Flight Recorder, GC logs and heap-dump analyzers. Heap dumps can contain sensitive customer data; protect and dispose of them according to policy.

## 8. Banking-platform examples

- A transaction-history endpoint loads millions of rows into one list: heap pressure and long GC pauses. Use bounded pagination or streaming with explicit resource management.
- A cache has no maximum size and retains every customer lookup: live-set growth. Add bounded capacity, expiry and invalidation.
- A request recursively traverses cyclic customer relationships: stack overflow. Use iterative traversal and cycle detection.
- Repeated hot deployment retains class loaders: Metaspace growth. Inspect thread locals, static references, executor threads and lifecycle.
- One thread per request exhausts native resources: use bounded executors or an appropriately configured concurrency model.

## 9. Common misconceptions

- **All local variables are physically on the stack:** not a safe implementation claim; JIT can optimize values and allocations.
- **GC frees objects as soon as a method returns:** only unreachable objects are eligible, and collection timing is not deterministic.
- **Heap size equals process memory:** native memory, thread stacks, Metaspace, code cache and direct buffers also consume memory.
- **A bigger heap fixes every OOM:** it may delay failure while increasing resource use or pause risk.
- **Every object is promoted after a fixed number of collections:** collector and runtime behaviour differ.

## 10. Exercises
1. Create a bounded allocation workload and observe heap metrics.
2. Create a retained-reference example and inspect a heap dump locally.
3. Compare bounded and unbounded cache implementations.
4. Run controlled deep recursion and observe stack failure.
5. Inspect class loading and unloading with diagnostic commands.
6. Enable JFR and correlate allocation pressure with a synthetic API workload.

Never run deliberate OOM experiments in a shared or production environment.

## 11. Senior interview follow-ups
1. How do heap reachability and GC roots work?
2. Why can an application OOM while heap usage is below -Xmx?
3. What is the difference between allocation rate and retained heap?
4. How do class-loader leaks cause Metaspace growth?
5. How do G1 and ZGC differ in design goals and trade-offs?
6. How would you investigate rising p99 latency correlated with GC?
7. How do container limits affect JVM sizing?

**Lesson outcome:** draw the JVM runtime memory model, explain object reachability, distinguish heap and native memory, and describe evidence-driven production diagnosis.

### Suggested answers

1. GC roots include live thread references, static references and JVM-managed references. Objects reachable from roots are retained; unreachable objects become eligible for collection, but collection timing is nondeterministic.
2. `-Xmx` limits only the Java heap. Metaspace, direct/native buffers, code cache, thread stacks and other native allocations also consume process/container memory and can fail first.
3. Allocation rate is how quickly new objects are created; retained heap is the live memory still reachable after collection. High allocation can cause churn even with a small live set, while retention grows the live set.
4. A class loader that remains reachable keeps its loaded classes and metadata alive. Leaked thread locals, static references or executor threads can retain old loaders and cause Metaspace growth across reloads.
5. G1 is a region-based collector designed to balance throughput with configurable pause goals. ZGC emphasizes very low pause times through highly concurrent work; it can trade additional CPU/memory overhead for latency. Compare the supported JVM version and measured workload rather than assuming one is universally faster.
6. Correlate p99 with GC logs/JFR pauses, allocation rate, post-GC live set, safepoints and request traces. Check whether pauses align with spikes, then inspect allocation/retention sources and verify changes under representative load.
7. Size heap below the container limit and reserve measured headroom for native memory, stacks and buffers. Use container-aware JVM settings, account for CPU/memory limits, and validate RSS and GC behaviour under the real deployment limits.

**Lesson outcome:** draw the JVM runtime memory model, explain object reachability, distinguish heap and native memory, and describe evidence-driven production diagnosis.
