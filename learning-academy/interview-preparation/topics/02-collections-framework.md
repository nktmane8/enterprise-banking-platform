# Java Collections Framework — Interview Questions and Model Answers

Examples target Java 17. Complexity below describes expected or worst-case behaviour where relevant; actual performance depends on key distribution, comparator cost, allocation and contention.

## HashMap, LinkedHashMap and TreeMap

**Model answer**

- `HashMap` stores key/value mappings in a hash table. It has no iteration-order guarantee, allows one null key and null values, and normally offers expected O(1) get/put/remove.
- `LinkedHashMap` adds a doubly linked encounter-order chain. It can preserve insertion order or access order and is useful for deterministic iteration and simple bounded LRU caches.
- `TreeMap` is a sorted NavigableMap backed by a red-black tree. Basic lookup/update is O(log n), and it supports range queries, floor/ceiling and ordered traversal.

Choose by required semantics, not by microbenchmark alone. A TreeMap comparator must be consistent with equals if Map's general contract is to be preserved. Null keys are not supported with natural ordering; a custom comparator may define a null policy. LinkedHashMap access-order mode changes iteration order on access and is not automatically thread-safe.


**Further question: How do you choose between HashMap, LinkedHashMap and TreeMap?**

Use HashMap when key lookup is primary and iteration order is irrelevant; LinkedHashMap when insertion or access order matters; and TreeMap when sorted-key navigation or range queries are required. Compare expected O(1) hashing with O(log n) tree operations and include memory and ordering requirements.



## ArrayList versus LinkedList

ArrayList stores elements in a resizable array. Indexed reads are O(1), appending is amortized O(1), and inserting/removing near the front or middle is O(n) because elements shift. LinkedList is a doubly linked list: insertion/removal through an already-held node or iterator is O(1), but locating an index is O(n), and each node adds object/reference overhead. In typical application workloads, ArrayList's cache locality and lower allocation overhead make it the better default.

Choose based on actual access patterns, not the slogan that linked lists have fast insertion. If the position must first be found, traversal cost remains. For queue/deque operations, ArrayDeque is usually a better fit than LinkedList.

**Further question: When can LinkedList insertion really be O(1)?**

When the insertion point is already represented by a ListIterator or node reference, linking the new node is constant time. If the code first searches for an index or value, locating that position is O(n), so the end-to-end operation is not O(1).

**Further question: Why can ArrayList outperform LinkedList even when both do linear traversal?**

ArrayList stores references contiguously, improving cache locality and reducing per-element object overhead. LinkedList traversal follows pointers between separately allocated nodes, which can cause more cache misses and garbage-collection pressure.

## How does HashMap work internally?

**Model answer**

HashMap computes a spread hash from the key's `hashCode()`, maps it to a bucket index using the table's power-of-two capacity, and searches that bucket. A bucket can contain a linked list or, after collision thresholds/capacity conditions are met, a red-black tree bin. Equality is checked after hash matching; hash equality alone does not mean key equality.

On insertion, the map resizes when its size exceeds the threshold (capacity × load factor, default load factor 0.75). Resizing allocates a larger table and redistributes entries based on the newly available capacity bit. In modern JDK implementations, a resize can split a bucket into low/high groups rather than recomputing every index from scratch.

Expected get/put is O(1) with well-distributed hashes. Severe collisions can degrade list-bin operations toward O(n); tree bins improve lookup toward O(log n) when keys are suitably comparable/tie-breakable. Resizing is O(n) work and can cause latency spikes and allocation pressure.

**Correctness pitfalls**

- A key must keep stable equality/hash fields while stored. Mutating them can make the entry unreachable by normal lookup.
- `equals` and `hashCode` must obey the contract: equal keys must have equal hashes.
- HashMap is not thread-safe. Concurrent structural mutation requires external synchronization or a concurrent collection.
- Iterators are fail-fast on a best-effort basis, not a concurrency control mechanism.

**Capacity planning:** If the expected number of entries is known, size initial capacity to reduce repeated resizing, while accounting for load factor and memory. Do not blindly allocate huge maps for speculative capacity.


**Further question: How would you diagnose a HashMap lookup regression caused by poor hash distribution?**

Inspect key hashCode distribution, collision rates and allocation/profile data with representative keys. Confirm equals/hashCode consistency, avoid mutable keys, and benchmark realistic workloads. Tree bins mitigate some collision patterns but do not repair pathological or adversarial key design.


## What data structure does TreeMap use?

**Model answer**

TreeMap is a red-black binary search tree. The comparator (or natural ordering) determines key placement. Red-black balancing maintains logarithmic tree height through recolouring and rotations after insertions/deletions. Therefore search, insertion and deletion are O(log n); full traversal is O(n).

It is useful for ordered keys and range operations such as `subMap`, `headMap`, `tailMap`, `floorEntry` and `ceilingEntry`. It is not a hash map: it pays O(log n) for ordering and generally allocates node objects. A comparator that returns zero for distinct objects causes TreeMap to treat them as the same key, even if `equals` says otherwise.


**Further question: What must a comparator guarantee?**

It must impose a consistent total ordering for the keys used by the map. If compare(a,b) returns zero, TreeMap treats the keys as the same map key even if equals() says they differ. Keep comparator behaviour stable while keys are stored and make it consistent with equals when practical.


## How does ConcurrentHashMap support concurrent access?

**Model answer**

In modern Java (Java 8+ implementation), ConcurrentHashMap uses a bucket table rather than the old fixed-segment design. Reads are generally non-blocking/lock-free at the bucket level using volatile-style visibility guarantees. Insertion into an empty bin can use CAS. When a bin is occupied, updates coordinate on that bin; heavily collided bins can be treeified. Resizing is cooperative: threads may help transfer bins.

The implementation provides thread-safe individual operations and weakly consistent iterators. It does not make a multi-operation business transaction atomic. For example, `if (!map.containsKey(k)) map.put(k,v)` is racy; use `putIfAbsent`, `computeIfAbsent` or a domain-level synchronization/transaction strategy.

```java
ConcurrentHashMap<String, LongAdder> counts = new ConcurrentHashMap<>();
counts.computeIfAbsent("PAYMENT_ACCEPTED", ignored -> new LongAdder())
      .increment();
```

This pattern is useful for high-contention counters. LongAdder spreads updates across cells under contention and sums them when read; a sum is not an atomic snapshot while updates continue. Use AtomicLong when a linearizable read-modify-write value is required.

ConcurrentHashMap rejects null keys and values. Null rejection avoids ambiguity because null is used to represent absence in several operations. Do not assume a concurrent map provides ordering or atomicity across multiple keys.



**Further question: What does computeIfAbsent guarantee, and what should its mapping function avoid?**

For a missing key, the mapping operation is atomic for that key and the function is invoked at most once during that invocation. Keep it short and simple: do not recursively modify the same map, perform blocking remote I/O, or place a multi-system business transaction inside it. This is not distributed or durable exactly-once execution.


### What exactly is atomic about ConcurrentHashMap.computeIfAbsent?

For `ConcurrentHashMap`, the mapping operation for a missing key is atomic: within one invocation, the mapping function is invoked once if the key is absent, and not invoked if a non-null mapping is already present. Other updates may be delayed while the computation is in progress. The function must therefore be short, simple and must not modify the same map during computation; a detectable recursive update can fail with `IllegalStateException`.

This is stronger than assuming that every implementation of the `Map` interface provides the same guarantee. The default `Map.computeIfAbsent` contract does not itself promise atomicity; the concrete implementation documents its concurrency semantics. Do not generalise ConcurrentHashMap's guarantee to every ConcurrentMap implementation.

```java
ConcurrentHashMap<String, Config> configs = new ConcurrentHashMap<>();

Config config = configs.computeIfAbsent(
    tenantId,
    id -> loadSmallLocalConfiguration(id)
);
```

The loader above should be bounded and side-effect-safe. Do not perform a slow remote call, acquire unrelated locks, recursively update the map or perform a payment/database transaction inside the mapping function. For slow I/O, use an explicit in-flight future/cache design with timeouts, failure removal and duplicate-load policy rather than holding up map updates during the computation.

The map safely publishes the value placed into it, but it does not make later mutation of that value safe. Prefer immutable values, or give the value its own concurrency policy.

**Further question:** Is `computeIfAbsent` exactly-once execution for the business operation? No. Its guarantee is local to the map operation and key; it is not a distributed lock, durable idempotency key or transaction across services.

## What is the difference between synchronizedMap and ConcurrentHashMap?

**Model answer**

`Collections.synchronizedMap` wraps a regular map and serializes access through a common monitor. It can be appropriate for small maps with low contention or when a simple wrapper is enough. Iteration still requires synchronizing on the wrapper for the entire iteration.

ConcurrentHashMap supports concurrent retrievals and more granular update coordination, usually improving throughput when many threads access a shared map. Its iterators are weakly consistent rather than fail-fast snapshots. It also provides atomic compound methods such as `compute`, `merge` and `putIfAbsent`.

Neither choice automatically protects invariants involving other objects or database state.


**Further question: Does synchronizedMap make iteration automatically safe?**

No. The caller must synchronize on the returned map while iterating its views, following the wrapper's documented protocol. ConcurrentHashMap instead provides weakly consistent iterators that tolerate concurrent updates without requiring a whole-map external lock.


## When should you use LinkedHashMap for an LRU cache?

**Model answer**

Access-order LinkedHashMap moves an entry to the tail when it is accessed. Overriding `removeEldestEntry` can bound the number of entries:

```java
final class BoundedLru<K, V> extends LinkedHashMap<K, V> {
    private final int maximumSize;

    BoundedLru(int maximumSize) {
        super(16, 0.75f, true); // access order
        if (maximumSize <= 0) throw new IllegalArgumentException();
        this.maximumSize = maximumSize;
    }

    @Override
    protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
        return size() > maximumSize;
    }
}
```

This is a simple single-process example. It is not thread-safe, has no TTL/weight eviction and does not coordinate across application instances. A production cache may need concurrency, maximum weight, expiration, metrics and distributed invalidation; use a cache library or Redis when those requirements exist.


**Further question: How would you add TTL, maximum weight, stampede protection and metrics to a cache?**

Use a cache implementation with explicit expiry and weight-based eviction rather than extending a bare LinkedHashMap ad hoc. Coordinate concurrent loads with per-key in-flight futures, bound loader duration, remove failed futures safely, and expose hit/miss/eviction/load-latency metrics. Define whether expiry is access- or write-based.


## HashSet versus TreeSet

**Model answer**

HashSet is backed by a HashMap and offers expected O(1) add/contains/remove with no order guarantee. TreeSet is backed by a NavigableMap (typically TreeMap), keeps elements sorted and costs O(log n) for basic operations. Both rely on stable equality/ordering semantics. TreeSet comparator equality (compare returns zero) defines uniqueness, which can differ from equals.


**Further question: How does TreeSet decide whether two elements are duplicates?**

TreeSet uses its comparator or natural ordering; elements comparing as zero are treated as the same set element. If ordering is inconsistent with equals, the set's behaviour can surprise callers. HashSet instead relies on hashCode and equals.


## What happens if equals() is overridden but hashCode() is not?

Hash-based collections may place logically equal objects in different buckets because their inherited identity-based hash codes differ. A lookup using an equal-but-distinct key may fail, and a set may contain what the application considers duplicates. Always implement the pair consistently or use records/value types where generated equality matches the domain.


**Further question: Why is a mutable entity dangerous as a HashMap key?**

If fields used by equals() or hashCode() change after insertion, the entry remains in the bucket selected by its old hash while lookup uses the new hash. Prefer immutable value keys; if an entity must be keyed, use a stable immutable identifier.


## Fail-fast versus weakly consistent iterators

Fail-fast iterators (for example, many HashMap iterators) may throw ConcurrentModificationException when they detect structural modification outside the iterator's permitted operations. This is best-effort bug detection, not a thread-safety guarantee. ConcurrentHashMap iterators are weakly consistent: they can reflect some concurrent changes without throwing, but do not represent a frozen snapshot.

If a stable snapshot is required, copy under appropriate synchronization or use an immutable snapshot/versioned data structure.


**Further question: Why is fail-fast iteration not a concurrency strategy?**

Fail-fast behaviour is a best-effort bug detector for unexpected structural modification; it is not synchronization and does not guarantee detection. Use immutable snapshots, explicit locking, or a concurrent collection with documented iteration semantics.


## Choosing a collection by workload

| Requirement | Suitable starting point | Key consideration |
|---|---|---|
| Fast lookup by key, no order | HashMap | Stable key equality/hash; not thread-safe |
| Preserve insertion/access order | LinkedHashMap | Extra linked-list memory; not thread-safe |
| Sorted keys and range queries | TreeMap | Comparator semantics; O(log n) |
| Concurrent key/value access | ConcurrentHashMap | Per-key operations, not multi-key transactions |
| Unique unordered values | HashSet | Backed by HashMap |
| Unique sorted values | TreeSet | Comparator defines uniqueness |
| Immutable snapshot | List/Set/Map copy factories | Shallow immutability; elements may remain mutable |


**Further question: When is LongAdder preferable to AtomicLong, and when is its sum insufficient?**

LongAdder spreads contended updates across cells and is useful for high-throughput statistics. Its sum() is not an atomic snapshot during concurrent updates. Use AtomicLong when each read must observe one linearizable value, such as a sequence or strict limit.



## What is the difference between List, Set and Map?

A List is an ordered sequence that permits duplicates and supports positional access. A Set models unique membership according to its equality/ordering contract. A Map associates unique keys with values; keys are unique, while values may repeat. Implementations add different guarantees: ArrayList preserves index order, LinkedHashSet preserves insertion order, TreeSet sorts by comparator, HashMap does not promise iteration order, and TreeMap orders keys.

Choose the abstraction from the invariant the application needs. If duplicate values are meaningful, use a List; if uniqueness is essential, use a Set; if lookup by key is required, use a Map. Do not rely on iteration order unless the chosen implementation explicitly guarantees it.

**Further question: Does a Set always preserve insertion order?**

No. HashSet does not guarantee iteration order. LinkedHashSet preserves insertion order, while TreeSet iterates according to natural ordering or its comparator.

**Further question: Can a Map contain duplicate keys?**

No. Inserting a value for an existing key replaces the prior mapping. If multiple values per key are required, model that explicitly with a collection value such as `Map<K, List<V>>` or a multimap abstraction.
