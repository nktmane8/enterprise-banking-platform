# Coding and Data Structures & Algorithms Interview Guide

Use Java 17 for examples. For complete coding interview answers, follow the [Interview Answer Template](../../../docs/interview-preparation/INTERVIEW_ANSWER_AUTHORING_GUIDE.md) and [Technical Answer Quality Standard](../../../docs/TECHNICAL_ANSWER_FRAMEWORK.md). In addition to the seven interview sections, explain problem-solving intuition, DSA pattern, formula/mathematical reasoning, invariant, step-by-step dry run, optimized Java 17 implementation, time/space complexity, edge cases/overflow and alternatives. Explain the invariant before coding, test boundary cases and state complexity precisely. The examples below are educational; production code also needs input contracts, error handling and workload-specific limits.

For pattern selection, reusable formulas, the 36-task concept map and expected model questions, see the [DSA Coding Patterns and Formula Reference](../../dsa/coding-patterns-and-formula-reference.md).

## Problem-solving sequence

1. Restate the problem and clarify constraints, ordering, mutation and null policy.
2. Work through a normal example and at least one edge case.
3. Establish a correct baseline before optimizing.
4. Choose data structures based on required operations.
5. State the loop/recursion invariant and prove why each step preserves it.
6. Implement readable Java with meaningful names.
7. Test empty, singleton, duplicate, negative, overflow and boundary inputs as applicable.
8. State time and auxiliary-space complexity.
9. Discuss alternatives and production constraints.


**Further question: How do you know an optimization is actually better?**

Prove that it preserves the required result, derive time and space complexity, then benchmark representative inputs. Include constants, allocation, cache locality and worst-case distributions; asymptotic improvement alone may not help small or skewed workloads.


## Reverse a string while preserving whitespace positions

Use two pointers. The left pointer skips whitespace at its original position; the right pointer does the same. Swap only non-whitespace characters.

```java
static String reverseKeepingSpaces(String input) {
    Objects.requireNonNull(input, "input");
    int[] codePoints = input.codePoints().toArray();
    int left = 0, right = codePoints.length - 1;

    while (left < right) {
        if (Character.isWhitespace(codePoints[left])) {
            left++;
            continue;
        }
        if (Character.isWhitespace(codePoints[right])) {
            right--;
            continue;
        }
        int temp = codePoints[left];
        codePoints[left++] = codePoints[right];
        codePoints[right--] = temp;
    }
    return new String(codePoints, 0, codePoints.length);
}
```

Think of the input as fixed whitespace slots with movable non-whitespace code points. The invariant is that every position outside the current [left, right] window is already final, and every whitespace code point remains at its original index. For `a b c`, the swaps produce `c b a`; the middle space is never moved. The code-point array makes the operation O(n) time and O(n) auxiliary space. Supplementary code points are not split, but grapheme clusters (such as a letter plus combining mark) may still be split semantically; use Unicode grapheme segmentation if that is the actual requirement. `Character.isWhitespace` defines the whitespace policy used here.


**Further question: Does reversing a Java String reverse user-perceived characters correctly?**

Not necessarily. String indexes UTF-16 code units, so naive char reversal can split surrogate pairs and combining sequences. If the requirement is Unicode code-point reversal, iterate by code point; if it is grapheme-cluster reversal, use a Unicode text segmentation library and define locale/normalization expectations.


## Find the largest prime factor

Repeatedly divide by the smallest factor. First remove factor 2, then test odd divisors while divisor <= n/divisor (avoids overflow from divisor*divisor). The remaining n greater than 1 is prime.

```java
static long largestPrimeFactor(long value) {
    if (value < 2) throw new IllegalArgumentException("value must be >= 2");
    long n = value;
    long largest = 1;

    while (n % 2 == 0) {
        largest = 2;
        n /= 2;
    }
    for (long divisor = 3; divisor <= n / divisor; divisor += 2) {
        while (n % divisor == 0) {
            largest = divisor;
            n /= divisor;
        }
    }
    return n > 1 ? n : largest;
}
```

The invariant is that all prime factors removed so far are represented by `largest`, while `n` contains only factors not yet processed. For 84, remove two twice (remaining 21), remove three (remaining 7), then stop because no divisor up to the square root remains; the residual 7 is prime. The loop condition `divisor <= n / divisor` avoids multiplication overflow. Worst-case time is O(√n), auxiliary space O(1). Test a prime, a power of two, repeated factors, 2, and Long.MAX_VALUE. Values below two are rejected.


**Further question: How do you avoid overflow in the factorization loop?**

Use a loop condition such as divisor <= n / divisor rather than divisor * divisor <= n, which can overflow. Define behaviour for values below two and handle the signed minimum integer carefully if negative input is accepted.


## Frequency map and top K frequent values

Count in O(n) expected time with HashMap, then maintain a min-heap of size k. For deterministic ties, include a comparator tie-breaker.

```java
static List<Integer> topKFrequent(int[] values, int k) {
    if (values == null) throw new IllegalArgumentException("values is null");
    if (k <= 0 || values.length == 0) return List.of();

    Map<Integer, Integer> counts = new HashMap<>();
    for (int value : values) counts.merge(value, 1, Integer::sum);

    Comparator<Map.Entry<Integer, Integer>> order =
        Comparator.<Map.Entry<Integer, Integer>>comparingInt(Map.Entry::getValue)
            .thenComparing((left, right) -> Integer.compare(right.getKey(), left.getKey()));

    PriorityQueue<Map.Entry<Integer, Integer>> heap =
        new PriorityQueue<>(order);

    for (var entry : counts.entrySet()) {
        heap.offer(entry);
        if (heap.size() > k) heap.poll();
    }

    List<Integer> result = new ArrayList<>();
    while (!heap.isEmpty()) result.add(heap.poll().getKey());
    Collections.reverse(result);
    return List.copyOf(result);
}
```

Use a frequency map followed by a size-k min-heap: the heap invariant is that it contains the best k candidates seen so far, with the least desirable candidate at its root. For `[1,1,1,2,2,3]` and k=2, the counts are 1→3, 2→2, 3→1; the heap discards 3 and returns 1 and 2. Expected time is O(n + u log k), space O(u + k), where u is the number of distinct values. If k exceeds u, all distinct values are returned. Equal-frequency values are returned in ascending numeric-key order after the final reverse; make this tie rule part of the API contract.


**Further question: When does a heap beat sorting for top-K?**

A size-k heap is useful when k is much smaller than the number of distinct values u, giving O(u log k) selection after counting. Sorting all u entries costs O(u log u) but can be simpler and faster when k is close to u or deterministic full ordering is required. Benchmark and state tie-breaking rules.


## Merge overlapping intervals

Sort intervals by start, then scan once while maintaining the current merged range. Merge when next.start <= current.end (this treats touching endpoints as overlapping); otherwise emit and start a new range.

```java
record Interval(int start, int end) {
    Interval {
        if (start > end) throw new IllegalArgumentException("invalid interval");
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
    return List.copyOf(result);
}
```

Sorting establishes nondecreasing start positions. The scan invariant is that `start..end` is the merged union of all intervals processed since the last emitted range. For `[(1,3),(2,6),(8,10),(15,18)]`, the first two merge to `(1,6)`, while the remaining intervals are emitted separately. Sorting costs O(n log n); the result and sorted copy require O(n) space. This implementation treats touching endpoints as overlapping (`next.start() <= end`) and does not mutate the input list.


**Further question: How would you adapt interval merging for streaming input?**

If intervals arrive sorted by start, keep only the current merged interval and emit it when the next interval no longer overlaps, using O(1) working state. If input is unsorted and cannot be buffered or externally sorted, exact merging generally requires retaining or sorting enough state; define ordering and memory constraints first.


## Breadth-first search (BFS)

BFS explores vertices in increasing distance (number of edges) from a source in an unweighted graph. A queue drives the frontier; mark a vertex visited when enqueuing, not when dequeuing, to prevent duplicate queue entries.

```java
static List<Integer> bfs(Map<Integer, List<Integer>> graph, int source) {
    Set<Integer> visited = new HashSet<>();
    Queue<Integer> queue = new ArrayDeque<>();
    List<Integer> order = new ArrayList<>();

    visited.add(source);
    queue.add(source);

    while (!queue.isEmpty()) {
        int current = queue.remove();
        order.add(current);
        for (int neighbour : graph.getOrDefault(current, List.of())) {
            if (visited.add(neighbour)) queue.add(neighbour);
        }
    }
    return List.copyOf(order);
}
```

The queue contains discovered vertices whose neighbours have not yet all been explored; `visited` is updated at enqueue time, so each vertex enters the queue at most once. For edges 1→2, 1→3, 2→4 and 3→4, starting at 1 visits `[1,2,3,4]`; vertex 4 is enqueued only once. Time is O(V+E) over the reachable component and auxiliary space is O(V). The method visits only vertices reachable from `source`; for a disconnected graph, start a BFS from every still-unvisited vertex. BFS gives shortest paths by edge count in unweighted graphs; use Dijkstra for non-negative weights or Bellman–Ford when negative weights are allowed.


**Further question: Why mark a BFS node visited when enqueuing rather than when dequeuing?**

Marking on enqueue ensures each vertex enters the queue at most once, preventing duplicate work and keeping queue space bounded by the number of vertices. In an unweighted graph, the first discovery also gives the shortest edge-count distance.



**Further question: What changes when a graph is weighted or disconnected?**

For unweighted graphs, BFS finds shortest paths by edge count. For non-negative weighted edges, use Dijkstra; with negative edges, Bellman-Ford can handle them and detect reachable negative cycles. For disconnected graphs, start a traversal from each unvisited vertex to cover every component.


## LRU cache design

A least-recently-used cache evicts the entry that has gone unused for the longest time. A classic implementation combines a hash map with a doubly linked list so lookup, promotion and eviction are O(1) on average. Java's access-order `LinkedHashMap` already maintains this ordering and is a concise Java 17 implementation:

```java
final class LruCache<K, V> extends LinkedHashMap<K, V> {
    private final int capacity;

    LruCache(int capacity) {
        super(Math.max(1, capacity), 0.75f, true);
        if (capacity < 1) throw new IllegalArgumentException("capacity must be positive");
        this.capacity = capacity;
    }

    @Override
    protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
        return size() > capacity;
    }
}
```

The access-order flag makes a successful `get` move the entry to most-recently-used position. With capacity two, `put(A)`, `put(B)`, `get(A)`, `put(C)` evicts B because A was just accessed. The invariant is that iteration order runs from least recently used to most recently used and the map never retains more than `capacity` entries after a put. Expected get/put time is O(1); space is O(capacity). This class is not thread-safe. A synchronized wrapper serializes access and iteration still requires synchronizing on the wrapper; a production cache may need bounded weight, TTL, load coalescing and metrics.


**Further question: How would you make an LRU cache safe under concurrency and bounded by weight?**

A simple synchronized LinkedHashMap serializes access but can become a contention point and does not provide TTL/weight policy automatically. Prefer a mature cache library with concurrency control, maximum weight, expiry, loader coalescing and metrics; define eviction semantics and test races between load, invalidate and expiry.


## Complexity reference

| Structure / operation | Typical complexity | Notes |
|---|---:|---|
| Array indexed read | O(1) | Insert/remove in middle O(n) |
| HashMap get/put | Expected O(1) | Worst case depends on collisions |
| TreeMap get/put | O(log n) | Ordered keys |
| PriorityQueue offer/poll | O(log n) | Peek O(1) |
| ArrayDeque add/remove at ends | O(1) amortized | Preferred stack/queue implementation |
| BFS / DFS adjacency list | O(V + E) | Visits reachable vertices |
| Comparison sort | O(n log n) | General lower bound for comparison sorting |
| Binary search | O(log n) | Requires sorted/searchable monotonic range |


**Further question: Which algorithmic assumptions change when input is too large for memory?**

You may need streaming algorithms, external sorting, partitioning, sketches or database/distributed processing. Revisit whether exact answers are required, whether multiple passes are possible, and how to bound state. Include I/O and network costs rather than quoting CPU complexity alone.


## Java-specific correctness checks

- Prefer long when intermediate integer arithmetic can overflow.
- Use BigDecimal with explicit scale and rounding for money.
- Avoid == for String content comparison.
- Consider Unicode code points/graphemes when the requirement is character-based rather than UTF-16 code-unit-based.
- Do not mutate shared state from parallel streams.
- State whether input mutation is allowed.
- For concurrent structures, explain synchronization and visibility, not just the collection name.
- Validate null, empty, duplicate, negative, overflow and extreme-size cases according to the problem contract.
