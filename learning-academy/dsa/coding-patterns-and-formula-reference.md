# DSA Coding Patterns, Formula Reference and Interview Question Map

**Language baseline:** Java 17.  
**Purpose:** A practical pattern-recognition and revision guide. It complements the progressive DSA curriculum and the repository's transcript-derived coding tasks; it does not replace understanding, proof or tests.

## 1. How to choose an algorithm

Before choosing a pattern, record:

1. Input shape: array, string, linked list, tree, graph, interval, stream, matrix or numeric range.
2. Required output: one value, count, range, path, top-K, all combinations, minimum/maximum or feasibility.
3. Constraints: n, value range, sortedness, duplicates, negative values, mutation permission, memory limit and streaming requirement.
4. Invariant: what must remain true after every loop/recursive step?
5. Cost target: estimate whether O(n²), O(n log n), O(n), O(log n) or exponential work is viable.

| Input scale | Common target | Typical approaches |
|---:|---|---|
| n <= 20 | Exponential may be viable | Backtracking, bitmask DP |
| n around 10³ | O(n²) may be viable | Pair scans, interval DP |
| n around 10⁵ | O(n log n) or O(n) | Sorting, hashing, two pointers, prefix sums, heaps |
| n around 10⁶ or streaming | O(n), bounded memory | One-pass scans, counters, monotonic structures |
| Huge numeric answer range | O(log range) checks | Binary search on answer |

This is only a first estimate; use the actual constraints and operation budget.

## 2. Pattern recognition index

| Problem clue | First pattern | Core invariant / structure | Typical complexity |
|---|---|---|---|
| Seen before, duplicate, frequency, complement, grouping | HashMap / HashSet | Store value -> count/index/state | O(n) expected |
| Sorted array, pair/triplet, in-place compaction | Two pointers | Move only when a proof eliminates candidates | O(n) after sorting |
| Contiguous substring/subarray with a constraint | Sliding window | Maintain a valid [left,right] window | O(n) if pointers only advance |
| Range sums, count subarrays with target sum | Prefix sum (+ HashMap) | Prefix difference equals target | O(n) |
| Sorted input or minimum feasible threshold | Binary search | Maintain a true/false boundary | O(log n) or O(n log R) |
| Linked-list cycle, middle, kth from end | Fast/slow pointers | Relative pointer speed | O(n), O(1) |
| Matching brackets, next greater/smaller | Stack / monotonic stack | Nesting or monotonic order | O(n) |
| Top-K, kth item, merge K streams, median | Heap | Retain best K or two balanced halves | O(n log k) |
| Overlapping ranges | Sort + interval sweep | Current interval covers merged items seen so far | O(n log n) |
| Level order / minimum unweighted steps | BFS | First discovery gives minimum edge distance | O(V+E) |
| Reachability, components, cycle, tree path | DFS | Explore branch then backtrack | O(V+E) |
| All subsets/permutations/combinations | Backtracking | Choose -> recurse -> undo; prune | Exponential |
| Prerequisites / dependency order | Topological sort | Process zero-indegree vertices | O(V+E) |
| Dynamic connectivity / merge groups | Union-Find | Each item belongs to one representative set | O(alpha(n)) amortized |
| Count ways / min cost / max profit with overlap | Dynamic programming | State captures enough prior information | States x transitions |
| Prefix lookup / autocomplete | Trie | One edge per symbol | O(L) per lookup |
| Repeated range updates | Difference array | Store boundary deltas, then prefix-scan | O(1) update, O(n) materialize |

A pattern is a hypothesis. Validate it against negative values, duplicates, ordering and the output contract.

## 3. Core formulas and invariants

### 3.1 Prefix sums

For array a of length n:

- P[0] = 0.
- P[i+1] = P[i] + a[i].
- Inclusive range sum [l,r] = P[r+1] - P[l].
- Build O(n) time/space; each range query O(1).

**Count subarrays whose sum equals k:** current prefix s; an earlier prefix p forms a valid subarray when s-p=k, so p=s-k. Seed frequency[0]=1; for each value update s, add frequency[s-k] to the answer, then increment frequency[s].

~~~java
static long countSubarraysWithSum(int[] values, long target) {
    Objects.requireNonNull(values, "values");
    Map<Long, Long> frequency = new HashMap<>();
    frequency.put(0L, 1L);
    long prefix = 0L, count = 0L;
    for (int value : values) {
        prefix = Math.addExact(prefix, value);
        count = Math.addExact(count, frequency.getOrDefault(Math.subtractExact(prefix, target), 0L));
        frequency.merge(prefix, 1L, Math::addExact);
    }
    return count;
}
~~~

Expected O(n) time, O(n) space. This handles negative values; a simple positive-only sliding window generally does not. Checked arithmetic makes overflow visible; define whether overflow is an error or requires BigInteger.

### 3.2 Two-dimensional prefix sums

For a padded prefix matrix P:

P[r+1][c+1] = A[r][c] + P[r][c+1] + P[r+1][c] - P[r][c].

Inclusive rectangle sum [r1..r2][c1..c2]:

P[r2+1][c2+1] - P[r1][c2+1] - P[r2+1][c1] + P[r1][c1].

Build O(rows*cols), query O(1), storage O(rows*cols). Validate rectangular dimensions and coordinates; use long if totals may exceed int.

### 3.3 Difference array

For an inclusive range increment [l,r] by x: diff[l]+=x; if r+1 is in range, diff[r+1]-=x. One prefix scan reconstructs values. Each update O(1), reconstruction O(n). Use widened/checked arithmetic.

### 3.4 Sliding window

**Fixed width k:** initialize the first k sum; then sum += incoming - outgoing. O(n), O(1).

**Variable width:** expand right; while invalid, remove the left value and advance left; record the best valid window. O(n) only if each pointer moves forward at most n times.

**Critical limitation:** the common shrink-while-sum>target method assumes non-negative values. Negative values break monotonicity; use prefix sums + HashMap or a problem-specific structure.

### 3.5 Two pointers

For a sorted array and target T: sum=a[left]+a[right]; if equal, found; if too small, move left; if too large, move right. O(n), O(1). The proof depends on sorted order. Widen before adding: `long sum = (long) values[left] + values[right];`

For sorted 3Sum: sort O(n log n), fix i and run two pointers; O(n²) overall. Skip duplicates if unique triplets are required. For stable in-place compaction, use read/write pointers and define whether the tail must be cleared.

### 3.6 Fast and slow pointers

Move slow one step and fast two. A cycle causes a meeting; the same technique finds a middle node. For kth from end, advance fast k nodes, then move both until fast is null. O(n), O(1). Check null head, k<=0, k>length and first-vs-second middle for even lengths.

### 3.7 Binary search

For half-open [lo,hi), maintain the invariant that the answer is inside the interval. mid = lo + (hi-lo)/2. For lower bound: if predicate(mid) is true, hi=mid; otherwise lo=mid+1. Stop when lo==hi. O(log n) evaluations.

**Binary search on answer:** define monotonic feasible(x), then find the smallest feasible or largest infeasible x. Complexity O(log R * predicateCost). Prove monotonicity first. Handle duplicates, empty input, all-true/all-false predicates and inclusive-vs-exclusive boundaries.

### 3.8 Stack and monotonic stack

- Balanced brackets: push opening symbols; each closing symbol must match the top; stack empty at end. O(n).
- Next greater: keep indices in a decreasing stack; when a larger value arrives, pop and resolve. Each index pushed/popped once: O(n).
- Next smaller: reverse comparison/direction.
- Histogram area: nearest strictly smaller boundaries; area=height*width; use long.
- Sliding-window max/min: monotonic deque; each index enters/exits once, O(n).

Equal values matter: choose > vs >= deliberately because it changes boundary semantics.

### 3.9 Heap / top-K

For k largest, maintain a min-heap capped at k; root is the weakest retained candidate. O(n log k), O(k) heap space. If frequency is required, add O(u) HashMap storage for u distinct values. Full sorting costs O(u log u); prefer it when k is close to u. Quickselect has average O(n) but less predictable worst-case behaviour.

Running median: max-heap lower half, min-heap upper half; maintain size difference <=1 and max(lower)<=min(upper). Median is top of larger heap or average of both tops; widen before averaging.

### 3.10 Intervals / sweep line

Sort by start, then merge overlaps. Closed [a,b] intervals merge when next.start<=current.end. Half-open [a,b) intervals do not overlap at a shared endpoint; use next.start<current.end. Sorting O(n log n), scan O(n). Define endpoint semantics, invalid ranges and mutation.

### 3.11 BFS

For unweighted graph: dist[source]=0; enqueue source and mark visited at enqueue time. For each unseen neighbour v of u: dist[v]=dist[u]+1; parent[v]=u; enqueue v. First discovery gives shortest edge-count distance. Adjacency list O(V+E), O(V) space. Multi-source BFS starts with all sources at distance 0. Grid BFS validates bounds, obstacles and visited state before enqueue.

Use 0-1 BFS for weights {0,1}, Dijkstra for non-negative weights, Bellman-Ford for negative edges. Ordinary BFS is not a general weighted shortest-path algorithm.

### 3.12 DFS

Recursive DFS uses the call stack; iterative DFS uses an explicit stack. O(V+E), O(V). Deep recursive chains can overflow Java's call stack.

- Directed cycle: WHITE (unvisited), GRAY (active), BLACK (finished); edge to GRAY means a cycle.
- Undirected cycle: track parent; a visited neighbour other than parent indicates a cycle under simple-graph assumptions.
- Tree traversals: preorder (node,left,right), inorder (left,node,right), postorder (left,right,node).
- Components: start from each unvisited vertex.

A simple visited set does not distinguish an active ancestor from a finished vertex in directed graphs.

### 3.13 Topological sort (Kahn)

Compute indegree; enqueue all zero-indegree vertices; remove one, append it, decrement outgoing neighbours and enqueue newly-zero vertices. If output size<V, a directed cycle exists. O(V+E), O(V). Only DAGs have topological order; it may not be unique.

### 3.14 Union-Find / DSU

find(x) returns representative; union(a,b) joins roots by size/rank. With path compression + union by size/rank, amortized O(alpha(n)) per operation; O(n) storage. Use for undirected connectivity, components and cycle detection; not shortest paths or directed reachability.

### 3.15 Backtracking

Choose -> recurse -> undo. Record when complete; prune when a partial state cannot lead to a valid solution. Subsets have 2^n outputs; permutations n! outputs. Complexity must include result materialization. Copy the working list when recording; bound input sizes.

### 3.16 Dynamic programming

Use DP when subproblems overlap and a state contains all information needed for future decisions. Define state, recurrence, base cases and evaluation order.

- Fibonacci: dp[i]=dp[i-1]+dp[i-2], O(n) time, O(1) optimized space.
- Climbing stairs: ways[i]=ways[i-1]+ways[i-2].
- 0/1 knapsack: dp[i][w]=max(dp[i-1][w], value[i]+dp[i-1][w-weight[i]]).
- Coin-change minimum: dp[x]=min(dp[x],1+dp[x-coin]); unreachable state needs a safe sentinel.
- LIS: O(n²) DP or O(n log n) tails method.

Complexity = number of states x transitions/state. Watch overflow in counts/costs, unreachable states, zero/negative weights and whether order matters.

### 3.17 Greedy

Choose locally best only when you can prove optimality (exchange argument, cut property or other proof). Activity selection sorted by finish time is a classic example. Greedy is not a substitute for DP when local choices can block a better global result.

### 3.18 Trie

Each node maps a symbol to a child; a terminal marker records a complete word. Insert/search O(L) expected with map-backed children; memory proportional to distinct prefixes. Define UTF-16/code-point/normalization semantics and choose child representation for alphabet size.

### 3.19 Bit manipulation

- Test bit i: (value & (1 << i)) != 0; use 1L for long.
- Set: value | (1 << i); clear: value & ~(1 << i); toggle: value ^ (1 << i).
- Isolate lowest set bit: x & -x.
- Clear lowest set bit: x & (x-1).
- Positive power of two: (x & (x-1)) == 0.
- XOR identities: a^a=0; a^0=a; useful when all other values occur exactly twice.

Java masks shift distances (int: 5 low bits, long: 6 low bits); validate bit indices and signed-input policy.

### 3.20 Numeric formulas and safe arithmetic

| Use case | Formula | Correctness warning |
|---|---|---|
| Sum 1..n | n(n+1)/2 | Divide one factor by 2 before multiplying; widen first |
| Arithmetic progression | n(first+last)/2 | Define number of terms; checked/widened arithmetic |
| Average | sum/count | Avoid integer truncation; money needs BigDecimal and explicit rounding |
| GCD | gcd(a,b)=gcd(b,a mod b) | abs(Long.MIN_VALUE) overflows |
| LCM | abs((a/gcd(a,b))*b) | Divide before multiply; checked multiply |
| Prime test | d <= n/d | Avoid d*d overflow; n<2 is not prime |
| Factorial | n! = n*(n-1)! | Rapid overflow; BigInteger or documented bound |
| Compound growth | A=P(1+r)^t | Floating approximation; money requires decimal rules |
| Permutations | n!/(n-r)! | Overflow grows quickly |
| Combinations | n!/(r!(n-r)!) | Prefer multiplicative recurrence / BigInteger |

Use Math.addExact/subtractExact/multiplyExact or BigInteger when silent overflow is unacceptable. A cast after an int expression overflowed is too late: widen operands first.

### 3.21 Kadane and common array recurrences

- Maximum non-empty subarray: endingHere = max(x, endingHere + x); best = max(best, endingHere). O(n), O(1).
- Maximum product subarray: track maxEnding and minEnding because multiplying by a negative swaps their roles. O(n), O(1).
- Product except self: prefix product before i multiplied by suffix product after i; O(n), O(1) extra excluding output. Define zero/overflow semantics.
- Arithmetic sum 1..n: n(n+1)/2; divide an even factor before multiplying and widen first.
- Binary exponentiation: if exponent bit is set multiply result by base; square base and shift exponent; O(log exponent). Negative exponent and minimum integer exponent need explicit handling.

### 3.22 Weighted shortest paths

- **0-1 BFS:** when relaxing a zero-weight edge, push to deque front; for weight one, push to back. O(V+E) for weights restricted to 0/1.
- **Dijkstra:** relax dist[v] = min(dist[v], dist[u] + weight(u,v)); use a min-priority queue and ignore stale queue entries. With adjacency lists and a binary heap, O((V+E) log V). Requires non-negative edge weights.
- **Bellman-Ford:** relax every edge V-1 times; a further possible relaxation indicates a reachable negative cycle. O(VE), supports negative edges.
- **Floyd-Warshall:** dist[i][j] = min(dist[i][j], dist[i][k] + dist[k][j]); O(V^3) time and O(V^2) space for all-pairs paths.
- In all weighted algorithms, use a safe infinity sentinel and guard addition to avoid overflow; distinguish unreachable nodes from large valid distances.

## 4. Existing repository coding tasks — concept map

Task numbers refer to the master coding bank and audit record. Not every coding task is a DSA problem.

| Task | Exercise | DSA / formula / engineering concept | Priority |
|---:|---|---|---|
| 1 | Employee service with builder | DTO mapping, object construction, service contract | Medium |
| 2 | PathVariable vs RequestParam | HTTP resource identity vs optional query/filter | Medium |
| 3 | Custom query LIKE | SQL predicate, parameter binding, index/selectivity | Medium |
| 4 | Stream filter Predicate + map | Linear scan, Predicate/Function, pure transform | High |
| 5 | HR vs IT salary calculation | Strategy + Factory/registry | High |
| 6 | RestTemplate | HTTP client, timeout/error contract | Medium |
| 7 | Feign Client | Declarative HTTP, resilience and contract | Medium |
| 8–9 | Reverse string / preserve spaces | Two pointers; Unicode code-point array | High |
| 10 | Reverse words | Tokenization, two pointers or stack | Medium |
| 11 | Palindrome | Two pointers; explicit normalization policy | High |
| 12 | First unique character | Frequency map + second pass | High |
| 13 | Character frequency | HashMap counting | High |
| 14 | Anagram check | Frequency array/map or sorted code points | High |
| 15 | Group anagrams | Canonical key + HashMap | Medium |
| 16 | Find duplicates | HashSet / frequency map | High |
| 17 | Second-highest distinct value | One-pass top-two invariant or TreeSet | Medium |
| 18 | Missing number | Arithmetic sum or XOR; validate domain and widen first | High |
| 19 | Two Sum | HashMap complement target-value | Very high |
| 20 | Maximum subarray sum | Kadane: bestEnding=max(x,bestEnding+x) | Very high |
| 21 | Merge sorted arrays | Two pointers; checked output length | Medium |
| 22 | Binary search | Half-open interval / lower-bound invariant | Very high |
| 23 | Longest substring without repeats | Sliding window + last-seen map | Very high |
| 24 | Balanced brackets | Stack / push-pop matching | High |
| 25 | LRU cache | HashMap + doubly linked list | High |
| 26 | Department grouping / average | HashMap grouping + BigDecimal reduction | Medium |
| 27 | Word frequency | Tokenization + HashMap counting | Medium |
| 28 | Array intersection | HashSet membership; distinct vs multiset | Medium |
| 29 | Move zeroes preserving order | Slow/fast pointers; stable compaction | High |
| 30 | Maximum product of two values | Track two largest and two smallest | Medium |
| 31 | Thread-safe counter | AtomicLong/CAS; one-variable invariant | High |
| 32 | Producer-consumer | Bounded BlockingQueue; backpressure/interruption | High |
| 33 | CompletableFuture timeout/fallback | Async composition, deadline/cancellation | High |
| 34 | Top-K frequent values | HashMap + size-k min-heap; deterministic ties | Very high |
| 35 | Merge intervals | Sort + sweep; endpoint semantics | High |
| 36 | Token bucket | tokens=min(capacity,tokens+elapsed*rate); single JVM | High |

Tasks 1–7 are application/API/design exercises; 31–33 are concurrency/async exercises. Do not relabel them as DSA.

## 5. Expected coding questions with model answers

These are **expected/general preparation questions**, not confirmed transcript questions unless explicitly present in the interview master. Priorities are qualitative, based on recurring pattern families in the repository bank and public pattern references; they are not measured probabilities.

Answer structure: **What -> How it works -> Used for -> Correctness/complexity -> Trade-offs/edge cases -> Production considerations.**

### Q1. Two Sum — Very high

**What:** Find two indices whose values sum to a target.  
**How:** Scan once. For each x, look up target-x in a map of earlier values, then store x->index. Lookup before insertion prevents using one element twice.  
**Used for:** Pair lookup, complement detection and streaming decisions.  
**Correctness/complexity:** O(n) expected time, O(n) space. The map contains only earlier elements, so indices differ. Widen subtraction to long before checking key range.  
**Trade-offs/edge cases:** Brute force O(n²), O(1) space is a useful oracle. Clarify duplicates, multiple answers and indices vs values. HashMap O(1) is expected.  
**Production:** Define deterministic selection if multiple pairs exist; bound input and avoid logging sensitive identifiers.

### Q2. Subarray Sum Equals K — Very high

**What:** Count contiguous subarrays whose sum is k.  
**How:** Prefix sum s; each earlier prefix s-k identifies a valid subarray. Seed frequency[0]=1.  
**Used for:** Range-sum counts and cumulative event deltas.  
**Correctness/complexity:** O(n) expected, O(n) space; each subarray ending at current position corresponds to one earlier prefix.  
**Trade-offs/edge cases:** Sliding window is not generally correct with negatives. Use long for sums/counts and checked arithmetic if required.  
**Production:** Static repeated range queries may use a prefix array; mutable data may need Fenwick/segment trees.

### Q3. Longest Substring Without Repeating Characters — Very high

**What:** Longest contiguous substring with no repeated symbol.  
**How:** Sliding window plus last-seen index. If c was seen inside the current window, move left to lastSeen(c)+1.  
**Used for:** Unique windows and sequence analysis.  
**Correctness/complexity:** O(n) expected, O(min(n,alphabet)) state; left only advances and the window remains duplicate-free.  
**Trade-offs/edge cases:** Define UTF-16 code unit vs Unicode code point vs grapheme. Test empty and supplementary characters.  
**Production:** Do not assume ASCII; normalize only if domain rules require it.

### Q4. Maximum Subarray Sum (Kadane) — Very high

**What:** Maximum sum of a non-empty contiguous subarray.  
**How:** At x, endingHere=max(x,endingHere+x); update global best.  
**Used for:** Best contiguous period, profit deltas and signal windows.  
**Correctness/complexity:** O(n), O(1); endingHere is the best subarray ending at the current index.  
**Trade-offs/edge cases:** Initialize from first element for all-negative input; use long. Define empty-subarray and tie policy.  
**Production:** Specify overflow and whether result includes at least one observation.

### Q5. Merge Intervals — High

**What:** Merge overlapping time/range intervals.  
**How:** Sort by start; extend current end on overlap, otherwise emit and start a new interval.  
**Used for:** Booking windows, maintenance and availability.  
**Correctness/complexity:** O(n log n), O(n) output; sorted order means no future interval can overlap an already-emitted disjoint range.  
**Trade-offs/edge cases:** Closed vs half-open endpoints, touching endpoints, invalid ranges and mutation.  
**Production:** Use timezone-aware instants for real event times.

### Q6. Top-K Frequent Elements — Very high

**What:** Return k most frequent distinct values.  
**How:** Count with HashMap; maintain min-heap capped at k with deterministic tie-break.  
**Used for:** Top customers/products/events and log categories.  
**Correctness/complexity:** O(n+u log k) expected, O(u+k) space; heap retains best k seen so far.  
**Trade-offs/edge cases:** Full sort O(u log u) simpler when k≈u; bucket sort can reduce time with more memory. Define k<=0, k>u and ties.  
**Production:** Bound k/input; approximate heavy hitters may be needed for unbounded streams.

### Q7. Binary Search — Very high

**What:** Locate a value or boundary in sorted/monotonic data.  
**How:** Maintain half-open interval; shrink by monotonic comparison. Use lower-bound semantics for first occurrence.  
**Used for:** Search, insertion positions and answer-space optimization.  
**Correctness/complexity:** O(log n) comparisons; answer-space search O(log R * predicateCost).  
**Trade-offs/edge cases:** Duplicates, empty input, overflow-safe midpoint and all-true/all-false predicates. Linked-list random access is not O(log n).  
**Production:** Prefer library search when its semantics fit; keep custom boundary search tested.

### Q8. BFS shortest path in an unweighted graph/grid — High

**What:** Minimum number of edges/moves from source to target.  
**How:** FIFO queue; mark visited on enqueue; record distance and parent.  
**Used for:** Minimum hops, grid moves and equal-cost state transitions.  
**Correctness/complexity:** O(V+E), O(V); FIFO processes distance d before d+1.  
**Trade-offs/edge cases:** Weighted edges require 0-1 BFS, Dijkstra or Bellman-Ford. Handle disconnected graphs and invalid cells.  
**Production:** Bound graph size and queue growth.

### Q9. DFS / components / cycle detection — High

**What:** Explore reachable vertices and classify connectivity/cycles.  
**How:** Recursion or explicit stack. Directed cycle needs active/finished states; undirected cycle tracks parent.  
**Used for:** Dependency validation, components, tree paths and region fill.  
**Correctness/complexity:** O(V+E), O(V).  
**Trade-offs/edge cases:** Recursive DFS can overflow the Java stack on deep graphs; use iterative DFS for unbounded depth.  
**Production:** Bound input depth and validate adjacency.

### Q10. Balanced Brackets — High

**What:** Check properly nested bracket symbols.  
**How:** Push openers; each closer must match the stack top; stack must end empty.  
**Used for:** Parsers and nested-expression validation.  
**Correctness/complexity:** O(n) time, O(n) stack. LIFO matches nesting.  
**Trade-offs/edge cases:** Quotes and escapes need lexical state; bracket-only scan is not a full parser.  
**Production:** Limit input size/depth for untrusted content.

### Q11. LRU Cache — High

**What:** Evict least-recently-used entry at capacity.  
**How:** HashMap key->node plus doubly linked list ordered least-to-most recent.  
**Used for:** Bounded local memoization.  
**Correctness/complexity:** O(1) average get/put, O(capacity) storage; map/list membership must remain consistent.  
**Trade-offs/edge cases:** Access-order LinkedHashMap is not thread-safe; define capacity zero, nulls, expiry and weight.  
**Production:** Prefer Caffeine for local caches; monitor hit rate, evictions, load latency and weight.

### Q12. Rate Limiter — High

**What:** Enforce request rate with burst budget.  
**How:** Token bucket has capacity C, tokens T and refill rate r: T=min(C,T+deltaTime*r); admit if T>=1, then decrement.  
**Used for:** Per-client quotas and downstream admission control.  
**Correctness/complexity:** O(1) update/state per bucket; synchronize transitions in one JVM; distributed enforcement needs atomic shared state or gateway policy.  
**Trade-offs/edge cases:** Use monotonic time; validate finite positive values; define Redis outage fail-open/fail-closed. Fixed windows can burst at boundaries.  
**Production:** Key by authenticated tenant/principal; defend against high-cardinality keys and avoid logging secrets.

## 6. Transcript-derived vs expected questions

- **Transcript-derived:** Only questions captured in the interview master and answered in the transcript-derived companion. Preserve their provenance.
- **Expected/general:** Questions in this guide are preparation additions. They are not evidence that a specific interviewer asked them.
- **Qualitative priority:** Very high / High / Medium indicates revision order, not statistical probability. Missing interview transcripts must not be inferred.

See [Interview Master](../../docs/interview-preparation/interview-master.md), [Transcript-Derived Model Answers](../../docs/interview-preparation/transcript-derived-model-answers.md), [Interview Frequency Priorities](../../docs/interview-preparation/interview-frequency-and-scenarios.md) and [Master Bank Audit](../../docs/interview-preparation/master-bank-audit-2026-12-20.md).

## 7. Java 17 correctness checklist

- Java 17 is the verified baseline. Records, sealed classes and switch expressions are final; virtual threads are not part of Java 17.
- Java 21 virtual threads and Sequenced Collections are comparison topics unless the build is explicitly upgraded.
- Widen operands before arithmetic: `(long)a + b`, not `(long)(a+b)`.
- Use Math.addExact/multiplyExact or BigInteger when silent overflow is unacceptable.
- Use BigDecimal with explicit scale/rounding for money, never double.
- Specify null/empty/duplicate/negative-value contracts.
- Distinguish UTF-16 code units, Unicode code points and grapheme clusters.
- Mark graph vertices visited on enqueue/push when duplicate frontier insertion is unnecessary.
- Use ArrayDeque for stack/queue; it rejects null elements.
- Do not claim concurrency from a non-concurrent collection or a single atomic operation.
- Bound recursion, queue/heap growth and untrusted input.
- Complexity includes sorting and output materialization.

## 8. Suggested practice sequence

1. Arrays/strings: reverse, palindrome, Two Sum, move zeroes.
2. Hashing/prefix sums: frequency, anagram, subarray sum k, longest unique substring.
3. Two pointers/sliding window: sorted pair, 3Sum, fixed and variable windows.
4. Stack/heap/intervals: brackets, next greater, top-K, merge intervals, LRU.
5. Search/numerics: binary search boundaries, answer search, prime factors, overflow-safe formulas.
6. Linked lists/trees: reverse, cycle, middle, traversals, height/path.
7. Graphs: BFS, DFS, components, cycle, topological sort, DSU.
8. Backtracking/DP: subsets, permutations, grid paths, coin change, knapsack, LIS.
9. Concurrency: atomic counter, bounded producer-consumer, CompletableFuture deadlines, token bucket.
10. For each solution: write tests, prove invariant, state complexity and discuss production limits.

## 9. References

Supplementary pattern/algorithm references, not sources for transcript provenance or measured interview frequency:

- [CP-Algorithms](https://cp-algorithms.com/) — algorithm derivations.
- [LeetCode Explore](https://leetcode.com/explore/) — structured practice.
- [Elements of Programming Interviews](https://www.math.uaic.ro/~iuliap/Informatica/Elements%20of%20Programming%20Interviews.pdf) — problem-solving patterns and data-structure trade-offs.
- [Coding interview pattern overview](https://www.techinview.dev/blog/coding-interview-patterns) — secondary pattern catalog; checklist only, not a frequency measurement.
