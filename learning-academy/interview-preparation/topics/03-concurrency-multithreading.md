# Concurrency and Multithreading — Interview Questions and Model Answers

This is a general-purpose technical interview reference. Questions are technology-focused; answers explain mechanisms, design choices, edge cases and operational implications. Examples use neutral domain terminology and synthetic data.

## How to answer technical questions

1. State the core concept precisely.
2. Explain the internal mechanism, not just the definition.
3. Give a small implementation or production example.
4. Cover complexity, correctness and important edge cases.
5. Explain trade-offs and when another approach is preferable.
6. Close with operational considerations where relevant.

Do not claim a tool, framework feature or production experience unless you can explain and substantiate it.

---

## synchronized versus ReentrantLock?

**Model answer**

Both provide mutual exclusion and visibility. synchronized is automatically released at block exit and integrates with monitor wait/notify. ReentrantLock supports timed/interruptible acquisition, optional fairness and multiple Conditions, but unlock must be in finally. Prefer synchronized unless advanced lock features are required.

---

## volatile versus AtomicInteger?

**Model answer**

volatile provides visibility and ordering for reads/writes, but count++ is still a non-atomic read-modify-write. AtomicInteger provides atomic operations such as incrementAndGet using CAS and visibility guarantees. Use volatile for independent state flags and atomic types for concurrent updates.

---

## How does ConcurrentHashMap support concurrent access?

**Model answer**

Reads generally do not lock; writes use CAS for empty bins and coordinate at the affected bin under contention. Tree bins improve collision handling and resizing can be shared by threads. Iterators are weakly consistent. A multi-step business invariant still needs compute/merge or external transaction/locking.

---

## How do you implement a thread-safe Singleton?

**Model answer**

The initialization-on-demand holder idiom uses JVM class initialization guarantees. Double-checked locking works only when the instance field is volatile and the second check is inside synchronization. An enum singleton handles serialization robustly in many cases.

---

## What happens to a Singleton during Java serialization?

**Model answer**

Default deserialization may create another instance; readResolve can return the canonical instance. Enum singletons are serialization-safe by specification. transient excludes a field from default serialization but does not encrypt it.
