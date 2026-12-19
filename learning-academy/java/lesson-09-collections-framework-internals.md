# Java 17 Lesson 09 — Collections Framework Internals

> **Curriculum order:** 5 — Collections Framework
> **Status:** Authored for review
> **Lab:** java-learning-labs, package com.enterprisebanking.learning.collections
> **Data:** Synthetic transfer references and request fingerprints only

## 1. Concept and production context

Collections are not interchangeable containers. Choose a collection from its access pattern, ordering requirement, concurrency model, null policy and memory profile.

- List: ordered, duplicates allowed; ArrayList is the default general-purpose list.
- Set: uniqueness; HashSet for average constant-time membership, TreeSet for sorted order.
- Map: key/value lookup; HashMap for local non-concurrent access, ConcurrentHashMap for concurrent access.
- Queue/Deque: work scheduling and FIFO/LIFO; ArrayDeque is usually preferable to LinkedList for in-memory queues/stacks.
- Sorted maps/sets: TreeMap and TreeSet provide comparator-based ordering with logarithmic operations.
- Specialized collections: EnumMap, EnumSet, LinkedHashMap, PriorityQueue and CopyOnWriteArrayList fit narrower access patterns.

In a payment system, an idempotency index needs fast lookup by key and atomic registration. A settlement queue needs predictable FIFO behaviour. A top-N retry scheduler needs priority ordering. A reporting export may need deterministic key order. The workload determines the data structure.

## 2. Internal working and JDK 17 details

### ArrayList

- Backed by an Object[] array; random access is O(1).
- Append is amortized O(1); insert/remove in the middle is O(n) because elements shift.
- OpenJDK 17 grows the backing array by approximately 1.5x when capacity is exhausted. This is an implementation detail, not an API guarantee.
- Use ensureCapacity when a batch size is known. Avoid LinkedList for indexed access.
- Iterators use a modification count and are fail-fast on a best-effort basis, not thread-safety enforcement.

### LinkedList

- Doubly linked nodes store element, previous and next references.
- Adding/removing at a known end or through an existing ListIterator is O(1); finding an arbitrary index is O(n).
- Each element has node/object-reference overhead and poor cache locality.
- For normal queues and stacks, ArrayDeque usually has lower allocation and better locality.

### HashMap and HashSet

- HashSet is backed by a HashMap; a set element is stored as a map key.
- HashMap spreads the hash using high bits and maps to a power-of-two table with an index equivalent to (capacity - 1) bitwise-AND hash.
- Default load factor is 0.75. Resizing re-distributes entries when the threshold is exceeded.
- Average get/put/remove is O(1); collisions can degrade performance. OpenJDK 17 can treeify sufficiently large bins, with implementation thresholds (treeify at 8 entries and table capacity at least 64; untreeify at a smaller bin size).
- Treeification is a collision defence, not a reason to ignore poor hashCode implementations.
- A key's equals/hashCode-relevant state must not mutate while it is in the map. Otherwise lookup/removal may fail.

### LinkedHashMap, TreeMap and PriorityQueue

- LinkedHashMap maintains a linked encounter order. Access-order mode supports a simple LRU structure, but the map is not thread-safe.
- TreeMap is a red-black tree. Lookup/insert/remove are O(log n); iteration is sorted by natural order or comparator.
- A TreeMap comparator should be consistent with equals when the map is expected to obey the general Map contract.
- PriorityQueue is a binary heap: peek O(1), offer/poll O(log n). Equal-priority ordering is not stable.

### ConcurrentHashMap

- Java 17 uses a concurrent hash table based on CAS for empty-bin insertion and synchronized bin-level coordination for contended updates; it is not the old segmented Java 7 design.
- Reads are generally non-blocking; writes coordinate at bin level. Resizing can be cooperatively assisted by threads.
- Per-key operations such as putIfAbsent, compute and computeIfPresent are atomic for that key. They do not create a multi-key transaction.
- Iterators are weakly consistent: they do not throw ConcurrentModificationException and may reflect some concurrent updates.
- Null keys and values are prohibited, avoiding ambiguity in concurrent get/absence semantics.
- Mapping functions should be short and side-effect-free. Do not perform network calls, database calls or long blocking work inside computeIfAbsent/compute.

### Immutability, views and iteration

- List.of, Set.of and Map.of create unmodifiable collections and reject nulls and duplicate Set/Map keys.
- Map.copyOf and List.copyOf create unmodifiable shallow copies; contained objects may still be mutable.
- Collections.unmodifiableMap is a read-only view of its backing map, not a detached snapshot.
- Arrays.asList is fixed-size and backed by the original array: set is supported, add/remove are not.
- List.subList is a view backed by the original list. Structural modification through another path can invalidate its assumptions.
- Stream.toList returns an unmodifiable list; do not assume Collectors.toList has the same mutability contract.
- Fail-fast iterators are diagnostic checks, not a concurrency guarantee. Synchronize, use immutable snapshots or use a concurrent collection according to the required semantics.

## 3. Synthetic banking lab — transfer reference index

The lab implements an in-memory idempotency-key index using ConcurrentHashMap:

- putIfAbsent selects exactly one winner for a new key.
- Reuse with the same payload fingerprint returns the existing registration.
- Reuse with a different fingerprint raises an idempotency conflict.
- compute atomically moves one registration from IN_PROGRESS to COMPLETED.
- Map.copyOf returns an unmodifiable shallow copy; the snapshot is weakly consistent if writers are active.

This is an educational in-memory example. It is not a durable or distributed idempotency store. A real banking API must persist the idempotency key, request fingerprint, transfer identity and outcome in a transactional database with a unique constraint and retention policy.

## 4. Java 17 implementation

See:
- java-learning-labs/src/main/java/com/enterprisebanking/learning/collections/TransferReferenceIndex.java
- java-learning-labs/src/main/java/com/enterprisebanking/learning/collections/IdempotencyConflictException.java

Key implementation points:
- Validate keys and fingerprints before interacting with the map.
- Use immutable Registration records as map values.
- Use putIfAbsent for atomic registration.
- Use compute for a per-key state transition.
- Never use a mutable object as a hash key.
- Return Optional for lookup absence and Map.copyOf for a read-only snapshot.

## 5. JUnit 5 test coverage

TransferReferenceIndexTest verifies:
- first registration and idempotent duplicate registration;
- payload-fingerprint mismatch;
- idempotent completion;
- unknown-key completion;
- immutable snapshot behaviour;
- concurrent registration with 32 contenders and exactly one winner;
- null and blank input rejection.

Run the isolated lab:

~~~bash
mvn -f java-learning-labs/pom.xml clean verify
~~~

## 6. Production failure scenarios

| Failure | Root cause | Prevention or response |
|---|---|---|
| HashMap lookup misses an existing key | Mutable key changed equals/hashCode after insertion | Use immutable keys; keep equality fields final |
| Duplicate idempotency requests both execute | Check-then-put race | Use database unique constraints or atomic putIfAbsent for an in-memory index |
| ConcurrentHashMap computeIfAbsent stalls | Mapping function performs blocking I/O or expensive work | Keep mapping functions short; perform I/O outside map computation |
| ConcurrentModificationException | Structural mutation while using fail-fast iterator | Do not treat fail-fast as synchronization; use a safe iteration strategy |
| Snapshot unexpectedly changes | unmodifiableMap view wraps a live mutable map | Use Map.copyOf when a detached shallow copy is required |
| LRU map races under concurrency | LinkedHashMap access-order mutation is not thread-safe | Synchronize or use a purpose-built concurrent cache |
| TreeMap treats distinct objects as the same key | Comparator returns zero despite unequal objects | Make comparator consistent with equals |
| Large HashMap has high allocation/resize cost | Unknown capacity and repeated growth | Estimate capacity, use ensureCapacity where available and profile with realistic data |

## 7. Complexity and architecture trade-offs

| Collection | Lookup | Insert | Remove | Ordering | Thread safety |
|---|---:|---:|---:|---|---|
| ArrayList | O(1) by index | amortized O(1) append; O(n) middle | O(n) | insertion order | no |
| LinkedList | O(n) by index | O(1) at known end/node | O(1) at known node; O(n) search | insertion order | no |
| HashMap / HashSet | average O(1) | average O(1) | average O(1) | none | no |
| LinkedHashMap | average O(1) | average O(1) | average O(1) | insertion/access order | no |
| TreeMap / TreeSet | O(log n) | O(log n) | O(log n) | sorted | no |
| PriorityQueue | O(n) arbitrary search; O(1) head | O(log n) | O(log n) head | priority heap | no |
| ConcurrentHashMap | expected O(1) | expected O(1) | expected O(1) | none | concurrent per operation |

Complexities are expected or amortized where indicated. They do not include expensive equals/hashCode, resizing pauses, contention, allocation pressure or cache misses.

Trade-offs:
1. Prefer the simplest structure matching the access pattern; do not choose LinkedList based on theoretical O(1) insertion when you must first search for the node.
2. ConcurrentHashMap protects individual map operations, not a business transaction spanning multiple keys, a database and Kafka.
3. Immutable snapshots improve reader safety but cost O(n) time and memory and are shallow unless values are immutable too.

## 8. Production best practices

- Use immutable value objects for map keys and values.
- Implement equals/hashCode together and test the contract.
- Pre-size known large collections; do not guess capacity without measurement.
- Use ArrayDeque for queues/stacks and PriorityQueue for priority scheduling.
- Use EnumMap/EnumSet when keys are enum values.
- Use ConcurrentHashMap only when concurrent mutation is required; a plain HashMap is simpler for thread-confined data.
- Do not rely on iteration order of HashMap or Map.copyOf.
- Do not use map size as a transactional correctness check while concurrent writes occur.
- Keep compute/merge functions deterministic, short and free of remote calls.
- Use database uniqueness and transactions for distributed idempotency; an in-memory collection is process-local and lost on restart.
- Benchmark with representative workloads using JMH; avoid conclusions from ad hoc nanoTime loops.

## 9. Senior interview answer

**Question: How do you choose between HashMap and ConcurrentHashMap in a high-throughput payment service?**

"I first establish the concurrency boundary. If the map is created, used and discarded within one request or one thread, HashMap is simpler and avoids concurrency coordination. If multiple threads update a shared in-memory index, ConcurrentHashMap provides atomic per-key operations such as putIfAbsent and computeIfPresent. I still do not treat it as a transaction across keys or a durable idempotency guarantee. For payment idempotency, the database unique constraint and transactional outcome record remain authoritative across instances and restarts. I also validate key immutability, hash distribution, memory sizing, iteration semantics and contention under realistic load."

## 10. Senior follow-up questions

1. Explain HashMap resize and treeification in OpenJDK 17. Which details are API guarantees and which are implementation details?
2. Why can a mutable key make HashMap.get return null even though the entry is still present?
3. What atomicity does ConcurrentHashMap.computeIfAbsent guarantee, and why should the mapping function not call a remote service?
4. Compare fail-fast, weakly consistent and snapshot iteration.
5. When would you choose TreeMap over HashMap, and what comparator contract matters?
6. Why is Collections.unmodifiableMap not equivalent to Map.copyOf?
7. How would you implement an LRU cache and make it safe under concurrent access?
8. Why is an in-memory ConcurrentHashMap insufficient for distributed API idempotency?

## 11. Completion checklist

- [ ] Explain ArrayList and LinkedList memory/access trade-offs.
- [ ] Explain HashMap hashing, resize, collision handling and key immutability.
- [ ] Explain HashSet's relationship to HashMap.
- [ ] Compare HashMap, LinkedHashMap, TreeMap and ConcurrentHashMap.
- [ ] Explain fail-fast versus weakly consistent iteration.
- [ ] Complete the transfer reference index lab and all JUnit tests.
- [ ] Explain why the in-memory lab is not a durable distributed idempotency solution.
