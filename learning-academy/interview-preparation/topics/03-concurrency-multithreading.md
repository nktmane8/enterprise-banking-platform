# Concurrency and Multithreading — Interview Questions and Model Answers

Examples target Java 17 unless a later JDK feature is explicitly labelled. Correctness comes before throughput: identify shared state, invariants, ownership and cancellation semantics before selecting a primitive.

## synchronized versus ReentrantLock

**Model answer**

Both provide mutual exclusion and memory visibility. Entering a synchronized monitor happens-before a later successful acquisition of the same monitor after release. The JVM also supports monitor inflation/optimisations; do not assume every synchronized block always uses an expensive OS mutex.

`synchronized` is lexically scoped and released automatically on normal or exceptional exit. It supports `wait/notify/notifyAll` through the monitor. `ReentrantLock` offers capabilities not directly available with intrinsic locks: interruptible acquisition, timed `tryLock`, optional fairness and multiple `Condition` queues. It must always be unlocked in `finally`.

```java
private final ReentrantLock lock = new ReentrantLock();

void update() {
    lock.lock();
    try {
        // protect one invariant
    } finally {
        lock.unlock();
    }
}
```

Prefer synchronized for straightforward critical sections. Choose ReentrantLock when timed/interruptible acquisition, fairness or multiple conditions are required. Fairness can reduce starvation but often lowers throughput. Keep critical sections small and never perform slow network/database I/O while holding a lock.


**Further question: When would ReentrantLock be preferable to synchronized?**

Use it when you need timed or interruptible lock acquisition, multiple Conditions, or optional fairness. Otherwise synchronized is simpler and releases the monitor automatically on scope exit. Always release explicit locks in finally and measure before selecting a more complex primitive.



## What is the difference between a process and a thread?

A process is an operating-system execution and resource-isolation unit with its own address space and process-level resources. A thread is an execution path within a process; threads in the same process share heap and process resources but have their own call stacks and scheduling state. Threads communicate through shared memory, which is efficient but creates synchronization and visibility requirements.

A process boundary provides stronger isolation but usually requires inter-process communication. Threads are lighter-weight in many environments, but a failure or memory corruption in one thread can affect the entire process. Java platform threads map to operating-system threads in common JVM implementations; Java virtual threads are JVM-managed lightweight threads introduced as a final feature in Java 21.

**Further question: Does creating more threads always increase throughput?**

No. CPU-bound work is limited by available cores, while blocking workloads are limited by downstream resources and concurrency budgets. Excess threads add scheduling, memory and contention overhead; use measurements and bounded resource controls.

**Further question: What is shared between threads in one Java process?**

Heap objects, static fields and process resources are shared when references are accessible. Each thread has its own stack and program counter. Shared mutable state must be protected using synchronization, locks, atomics or immutable message passing.

## volatile versus AtomicInteger

**Model answer**

A volatile read sees a value written by a preceding volatile write to the same variable under the Java Memory Model, and volatile accesses impose ordering constraints. It does not make compound operations atomic. `count++` is a read, add and write sequence; concurrent increments can be lost.

AtomicInteger exposes atomic read-modify-write operations, commonly implemented using compare-and-set (CAS). CAS compares the current value with an expected value and conditionally installs a new one. A failed CAS indicates another thread changed the value, so the operation retries or returns failure.

```java
private final AtomicInteger accepted = new AtomicInteger();
int next = accepted.incrementAndGet();
```

Use volatile for independently readable/writable state flags or immutable reference publication with a correct protocol. Use atomic classes for single-variable atomic transitions. For multi-field invariants, use a lock, immutable aggregate with CAS, or transactional design.


**Further question: Why does volatile not make increment atomic?**

count++ is a read-modify-write sequence: read the value, add one, then write. Volatile provides visibility and ordering for individual accesses, not an indivisible compound operation. Use AtomicInteger.incrementAndGet(), a lock, or confinement.


## Explain the Java Memory Model and happens-before

The Java Memory Model defines which writes a thread is guaranteed to observe and how instruction reordering is constrained. A happens-before edge is a correctness guarantee: if action A happens-before action B, B must observe the effects of A as defined by the memory model.

Important edges include:
- Program order within one thread.
- Monitor unlock happens-before a subsequent lock of the same monitor.
- A volatile write happens-before a subsequent read of that same variable.
- Calling `Thread.start()` happens-before actions in the started thread.
- All actions in a thread happen-before another thread successfully returns from `join()`.
- Properly constructed final fields have special initialization-safety guarantees, provided `this` does not escape during construction.

Without a happens-before edge, a data race can allow stale or surprising observations. Do not rely on source-code order alone across threads.

```java
final class ServiceState {
    private volatile boolean ready;
    private Config config;

    void initialize(Config value) {
        config = value;
        ready = true; // publish after config is fully assigned
    }

    Config currentConfig() {
        return ready ? config : null;
    }
}
```

The volatile write/read pair safely publishes the prior config write. If config itself is subsequently mutated without synchronization, that separate mutation still needs a concurrency policy.


**Further question: How would you prove that a publication pattern is safe under the Java Memory Model?**

Identify a specified happens-before edge—such as monitor unlock/lock, volatile write/read, thread start/join, or the special final-field initialization guarantees when the object does not escape during construction—and show that every reader is ordered after the publishing write. If no such edge exists, timing or testing is not proof; use synchronization or immutable safe publication.


## Safely increment a shared counter without synchronized

Use `AtomicInteger.incrementAndGet()` for a simple exact counter. Under high contention, `LongAdder` can increase update throughput by distributing increments across cells, but `sum()` is not an atomic snapshot while updates are active. For a counter that participates in a strict invariant or must be read linearly consistently, choose an atomic/lock-based design that meets that contract.

Avoid `volatile int count; count++`: volatile visibility does not turn increment into one indivisible operation.


**Further question: When would you choose LongAdder over AtomicLong?**

Choose LongAdder for highly contended statistical counters where throughput matters more than an instantaneous exact read. Choose AtomicLong when each update/read must be linearizable or participates in a correctness decision, such as allocating a unique sequence.


## How does CAS work, and what is the ABA problem?

CAS atomically changes a memory location only if it still equals an expected value. It enables lock-free algorithms but does not automatically make an entire algorithm correct. Under contention, repeated CAS failures can waste CPU.

The ABA problem occurs when a value changes A→B→A. A thread comparing only the current value with A may assume nothing changed even though an intermediate state occurred. Version stamps (for example, AtomicStampedReference) or algorithm-specific ownership/versioning can detect such transitions. Object reclamation and memory reuse create further complexity in native lock-free algorithms.


**Further question: How can ABA be mitigated?**

Use a versioned/stamped value such as AtomicStampedReference when the algorithm must detect that a value changed away and then back. Alternatively redesign around immutable versioned state or a lock. The right choice depends on whether intermediate transitions matter to correctness.


## Thread pools and ExecutorService

**Model answer**

A thread pool separates task submission from thread creation and reuses worker threads. A ThreadPoolExecutor has core/max pool sizes, keep-alive policy, a work queue, thread factory and rejection handler. When workers are busy, tasks queue; when queue and pool limits are reached, the rejection policy applies.

An unbounded queue can hide overload: latency and memory use grow while active thread count remains near corePoolSize. An unbounded maximum pool can create too many threads. Configure bounded queues, explicit concurrency limits, task deadlines and a rejection policy that propagates backpressure or fails fast.

```java
ExecutorService executor = new ThreadPoolExecutor(
    8, 16, 30, TimeUnit.SECONDS,
    new ArrayBlockingQueue<>(500),
    Executors.defaultThreadFactory(),
    new ThreadPoolExecutor.AbortPolicy());
```

The numbers are illustrative, not universal. Size pools based on workload type, downstream capacity, CPU count, latency objectives and load tests. Separate CPU-bound work from blocking I/O. Propagate context deliberately; ThreadLocal values do not automatically follow arbitrary executor task handoffs.


**Further question: How would you size and isolate executors for CPU, blocking I/O and downstream-limited workloads?**

Use a bounded CPU pool near available processor capacity for CPU-bound work. For blocking I/O, size against measured wait time, concurrency limits and downstream capacity; virtual threads can simplify blocking code but do not create database connections. Separate bulkheads by dependency, bound queues, reject or shed load deliberately, and monitor queue wait, active threads and rejection.



## Runnable versus Callable and Future

Runnable represents a task that returns no result and cannot declare checked exceptions in its run() method. Callable returns a value and can throw checked exceptions. Submitting a Callable to an ExecutorService typically returns a Future, which represents completion and allows result retrieval, cancellation and status checks. Future.get() blocks until completion and wraps task failure in ExecutionException.

Use a bounded executor and define rejection, timeout and shutdown policies. A Future timeout does not guarantee the underlying operation has stopped; cancellation is cooperative and the task/client must respond to interruption or cancellation. For dependent asynchronous stages, CompletableFuture offers composition APIs, but executor choice and failure propagation remain important.

**Further question: What is the difference between submit() and execute()?**

execute() accepts a Runnable and does not return a Future. submit() accepts Runnable or Callable and returns a Future, allowing the caller to observe completion and exceptions through that Future. Unobserved submitted-task failures can be easy to miss.

**Further question: Does Future.cancel(true) forcibly stop a running task?**

No. It requests interruption when possible. The task must cooperate by checking interruption or calling interruptible APIs; code that ignores interruption may continue running. Always design bounded timeouts and cleanup behaviour.

## Deadlock, livelock and starvation

- **Deadlock:** threads wait in a cycle for locks/resources held by one another. Prevent with a global lock order, reduced lock scope, timeouts and avoiding nested locks where possible.
- **Livelock:** threads remain active but repeatedly react to each other without making progress. Add backoff, randomisation or a single coordinator.
- **Starvation:** a thread rarely obtains CPU/lock/resource access. Fair locks can help in specific cases but have throughput costs; bounded queues and workload isolation also matter.

Diagnose with thread dumps (`jcmd <pid> Thread.print` or `jstack`), lock ownership/wait chains and repeated samples. One dump is a snapshot; compare multiple dumps to identify persistent waits.


**Further question: How would you investigate a suspected deadlock?**

Capture repeated thread dumps and identify threads blocked while holding locks needed by one another. Inspect lock ownership and acquisition order, correlate with application traces, and use JVM deadlock detection as supporting evidence. Fix by imposing a global lock order, reducing lock scope or replacing nested locks with atomic operations.


## Thread.start() versus run()

Calling `start()` asks the JVM to schedule a new thread of execution; the new thread invokes `run()`. Calling `run()` directly is an ordinary method call on the current thread and creates no concurrency. A Thread instance can be started only once; a second start throws IllegalThreadStateException. Prefer Runnable/Callable tasks submitted to an ExecutorService over manually managing raw threads.


**Further question: What happens if start() is called twice on the same Thread?**

A Thread instance can be started only once; a second start throws IllegalThreadStateException. run() called directly is an ordinary method invocation on the current thread and does not create a new execution context.


## ThreadLocal: uses and risks

ThreadLocal associates a value with the current thread, often used for legacy request context or per-thread formatters. Pool threads are reused, so a value can leak from one request/task into the next if not removed. In servlet or executor environments, always clear values in `finally`; prefer explicit context passing or framework-managed context propagation when possible.

ThreadLocal is not a general replacement for dependency injection or method parameters. It also does not automatically propagate to child threads, virtual threads or asynchronous callbacks.


**Further question: Why can ThreadLocal cause memory leaks in application servers?**

Pool threads outlive requests, so values can remain attached to reused threads and retain request or class-loader objects. Always remove values in finally, avoid storing large request graphs, and prefer explicit context propagation where asynchronous execution crosses threads.


## Singleton thread safety and safe publication

The initialization-on-demand holder idiom relies on JVM class initialization guarantees:

```java
final class Registry {
    private Registry() {}
    private static class Holder {
        static final Registry INSTANCE = new Registry();
    }
    static Registry instance() { return Holder.INSTANCE; }
}
```

Double-checked locking is correct only when the instance reference is volatile and the second null check occurs inside synchronization. Enum singletons are robust against ordinary Java serialization creating a second instance. A singleton's construction safety does not make its mutable fields thread-safe.

In Spring, singleton scope means one bean instance per application context, not one instance across a cluster. Singleton beans should normally be stateless or protect mutable state explicitly.


**Further question: Is double-checked locking safe in Java?**

It is safe only when the instance field is volatile and initialization is correctly synchronized; volatile prevents unsafe publication/reordering. The initialization-on-demand holder idiom or enum singleton is often simpler and less error-prone.


## Virtual threads (Java 21)

Virtual threads are lightweight threads scheduled by the JVM over a smaller set of carrier/platform threads. They make thread-per-request style practical for large numbers of mostly-blocking tasks, reducing the need to multiplex application logic manually with callbacks. They do not make CPU-bound work faster and do not increase database connection limits or downstream service capacity.

Java 21 virtual threads are final. Use `Executors.newVirtualThreadPerTaskExecutor()` for task-per-virtual-thread execution where appropriate. Avoid pooling virtual threads merely to limit their count; use semaphores/bulkheads to bound scarce resources such as DB connections and remote API concurrency.

Pinning can occur when a virtual thread blocks while holding a monitor or in certain native/foreign calls, preventing its carrier from doing other work. The exact pinning behaviour is JDK-version-sensitive; use current JDK diagnostics and avoid long blocking operations inside synchronized regions. ReentrantLock may be preferable for long blocking critical sections, but lock semantics and contention still need measurement.


**Further question: How do virtual threads change concurrency design without changing capacity limits?**

They make large numbers of blocking tasks cheaper to represent and simplify thread-per-request code. They do not increase database pool size, remote-service quotas, CPU, memory or broker throughput. Keep semaphores/bulkheads around scarce resources and measure pinning and blocking behaviour on the target JDK.


## CompletableFuture and asynchronous composition

CompletableFuture represents a completion stage. Non-async continuations may execute on the thread that completes the previous stage; async variants without an explicit executor generally use the common ForkJoinPool. For blocking I/O, supply a dedicated bounded executor or use an appropriate virtual-thread strategy rather than blocking the common pool.

Compose dependent asynchronous operations with `thenCompose`; use `thenCombine` for independent stages. Handle exceptions deliberately with `handle`, `exceptionally` or `whenComplete`. Cancellation and timeout must be propagated to underlying work where the client supports it; timing out a future does not necessarily stop the remote operation.


**Further question: What evidence should be gathered before changing a lock or thread-pool configuration?**

Capture thread dumps, lock contention, CPU and allocation profiles, queue depth/wait time, throughput, tail latency, rejection rates and downstream saturation under representative load. Change one variable at a time and compare against an explicit SLO; avoid tuning from thread count alone.


## Serialization and singleton identity

Default Java deserialization can instantiate a separate object, so a serializable singleton can lose identity. A `readResolve` method can return the canonical instance, but enum singletons are the simplest robust Java serialization approach. `transient` only excludes a field from default serialization; it is not encryption or secure deletion.


**Further question: How can serialization break singleton identity?**

Default deserialization can create a new instance. An enum singleton receives serialization guarantees from the Java platform; a serializable class can use readResolve() to return the canonical instance, while also considering reflection and cloning attack surfaces.

