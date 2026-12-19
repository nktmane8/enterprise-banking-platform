# DSA Lesson 01 — Breadth-First Search (BFS)

## 1. Why BFS matters

A banking platform contains relationships: customers own accounts, accounts are linked to beneficiaries, payments depend on services, and fraud investigations connect devices, customers and transactions. These relationships can be represented as a graph.

Breadth-First Search visits graph vertices level by level. It explores all immediate neighbours before moving to vertices that are two edges away. BFS is especially useful for finding the shortest path in an unweighted graph.

## 2. Vocabulary before implementation

- Graph: a set of vertices (nodes) connected by edges.
- Vertex: one item, such as a customer or service.
- Edge: a relationship between two vertices.
- Directed edge: a one-way relationship.
- Undirected edge: a two-way relationship.
- Weighted edge: an edge with a cost, distance or time.
- Neighbour: a vertex directly connected to the current vertex.
- Path: a sequence of vertices connected by edges.
- Level / distance: the minimum number of edges from the starting vertex.
- Visited set: records vertices already discovered so cycles do not cause repeated processing.
- Queue: FIFO structure; the earliest discovered vertex is processed first.

## 3. How BFS works

1. Put the starting vertex into a queue.
2. Mark it visited when it is enqueued, not later.
3. Remove the front vertex from the queue.
4. Inspect each neighbour.
5. For every unvisited neighbour, mark it visited, record its parent/distance if needed, and enqueue it.
6. Continue until the queue is empty or the target is found.

Marking on enqueue prevents the same vertex from entering the queue multiple times through different parents.

## 4. Java 17 implementation

This implementation uses an adjacency list, ArrayDeque as the queue, and HashSet for visited vertices. The graph contract is Map of vertices to collections of neighbours.

~~~java
import java.util.*;

public final class BreadthFirstSearch {
    private BreadthFirstSearch() {}

    public static <T> List<T> traversal(
            Map<T, List<T>> graph, T start) {
        Objects.requireNonNull(graph, "graph must not be null");
        Objects.requireNonNull(start, "start must not be null");

        List<T> order = new ArrayList<>();
        Set<T> visited = new HashSet<>();
        Queue<T> queue = new ArrayDeque<>();

        visited.add(start);
        queue.add(start);

        while (!queue.isEmpty()) {
            T current = queue.remove();
            order.add(current);

            for (T neighbour : graph.getOrDefault(current, List.of())) {
                if (visited.add(neighbour)) {
                    queue.add(neighbour);
                }
            }
        }
        return List.copyOf(order);
    }
}
~~~

## 5. BFS trace

For this graph:

~~~text
A -> B, C
B -> D, E
C -> F
D -> -
E -> -
F -> -
~~~

Starting at A, the queue evolves as:

| Step | Removed | Newly enqueued | Queue after step |
|---|---|---|---|
| 1 | A | B, C | B, C |
| 2 | B | D, E | C, D, E |
| 3 | C | F | D, E, F |
| 4 | D | — | E, F |
| 5 | E | — | F |
| 6 | F | — | empty |

Traversal order: A, B, C, D, E, F. If neighbour iteration order is not deterministic, exact traversal order can vary, while level-distance remains valid.

## 6. Shortest path in an unweighted graph

BFS finds a minimum-edge path in an unweighted graph. Store parent[neighbour] = current the first time a vertex is discovered. Once the target is found, walk backwards through parent links and reverse the result.

Do not use ordinary BFS to optimize arbitrary weighted paths. Use:
- BFS for unweighted graphs or equal edge costs.
- 0–1 BFS for edge weights restricted to 0 and 1, using a deque.
- Dijkstra for non-negative general weights.
- Bellman–Ford when negative edge weights are allowed and negative-cycle detection is required.
- Floyd–Warshall for all-pairs shortest paths on smaller/dense graphs.

## 7. Important BFS variants and related techniques

- Multi-source BFS: enqueue all source vertices at distance zero.
- Level-order traversal: process one queue level at a time; common in trees.
- Bidirectional BFS: search from source and target simultaneously; useful when reverse edges are available and branching is high.
- Shortest path reconstruction: retain parent pointers.
- Connected components: run BFS from each unvisited vertex in an undirected graph.
- Bipartite checking: colour alternate BFS levels; an edge joining same-colour vertices proves non-bipartiteness.
- Grid BFS: represent cells as vertices and legal moves as edges; validate bounds and obstacles.
- State-space BFS: vertices are states, edges are allowed transitions; useful for minimum-move puzzles.
- Cycle detection: for undirected graphs track parent; for directed graphs use a colour/state method or topological algorithms rather than assuming a simple visited set is sufficient.

## 8. Complexity

With an adjacency-list graph, every vertex is enqueued at most once and every edge is examined at most once (twice for an undirected adjacency representation).

- Time: O(V + E).
- Auxiliary space: O(V) for visited, queue and optional parent/distance maps.
- Adjacency matrix traversal: typically O(V²) because each vertex scans an entire row.

V is the number of vertices and E is the number of edges.

## 9. Production concerns and common mistakes

- Mark visited when enqueuing; otherwise duplicates can inflate the queue.
- Use ArrayDeque, not LinkedList, as the usual in-memory FIFO queue.
- Define behaviour for missing start vertices and null neighbours.
- Avoid recursive BFS; queue-based traversal avoids call-stack growth.
- Large graphs need memory limits, pagination/streaming strategies or external graph processing.
- A graph can change while traversal runs; decide whether to use a snapshot, version or consistent read.
- Do not confuse shortest number of hops with shortest latency/cost.
- Avoid exposing sensitive customer relationship graphs to unauthorized callers; apply authorization before returning paths or neighbourhoods.

## 10. Banking examples

- Service dependency analysis: BFS from a failing service to discover dependencies by hop count.
- Fraud investigation: explore a bounded number of relationship hops from a synthetic suspicious account.
- Beneficiary network analysis: discover connected accounts in a test graph; production use requires strict access controls and specialist fraud modelling.
- Customer support routing: find minimum-hop routing through a small unweighted workflow graph.

## 11. Unit-test checklist

Test empty graph, isolated start vertex, linear chain, branching graph, cycle, disconnected component, self-loop, duplicate edges, missing start vertex, deterministic neighbour ordering, shortest path reconstruction, and a large graph.

## 12. Senior interview follow-ups

1. Why must a vertex be marked visited at enqueue time?
2. Why is BFS O(V + E) with adjacency lists but O(V²) with an adjacency matrix?
3. When does bidirectional BFS help, and what assumptions does it need?
4. Why is BFS incorrect for arbitrary positive edge weights?
5. How would you make graph traversal safe when the graph is being updated concurrently?
6. How would you bound memory for a graph with hundreds of millions of vertices?
7. Explain the difference between BFS, DFS, Dijkstra and 0–1 BFS.

### Suggested answers

1. Marking at enqueue time ensures each vertex enters the queue once and records its first (therefore minimum-hop) discovery. Marking only at dequeue permits duplicates and can greatly inflate work and memory.
2. An adjacency list visits each vertex and examines each edge a bounded number of times, giving O(V + E). An adjacency matrix scans up to V possible neighbours for each vertex, giving O(V²).
3. It can reduce explored nodes for a single source/target query in a graph with broad branching, especially when searches can meet near the middle. It needs compatible bidirectional traversal (including reverse edges for directed graphs), equal edge costs and correct meeting/path-reconstruction logic; it is not always faster.
4. BFS minimizes edge count, not total weight. Use Dijkstra for non-negative arbitrary weights, or 0–1 BFS when every weight is exactly zero or one.
5. Traverse a stable snapshot/version or hold a read-consistency boundary for the traversal. Thread-safe collections alone do not guarantee a consistent graph view.
6. Bound admitted graph size, visited state, frontier, time and memory; use compact representations/bit sets or a purpose-built external/distributed algorithm when appropriate. Stop or reject work predictably instead of allowing an unbounded queue.
7. BFS explores by distance in an unweighted graph; DFS explores depth and is useful for components, cycles and ordering. Dijkstra handles non-negative weighted shortest paths. 0–1 BFS handles weights restricted to 0/1 using a deque.

## 13. Practice tasks

1. Implement BFS traversal using Map<Integer, List<Integer>>.
2. Return shortest distance from a source to every reachable vertex.
3. Reconstruct the shortest path between two vertices.
4. Implement multi-source BFS.
5. Check whether an undirected graph is bipartite.
6. Find connected components.
7. Solve shortest path in a binary matrix using grid BFS.

**Lesson outcome:** explain BFS without jargon, trace the queue, implement it in Java 17, calculate complexity, identify when it is the wrong algorithm, and connect it to a controlled banking use case.
