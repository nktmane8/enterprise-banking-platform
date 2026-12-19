# DSA Lesson 02 — Depth-First Search (DFS)

## 1. Why learn DFS after BFS?
Breadth-First Search explores a graph level by level. Depth-First Search follows one path as far as possible, then backtracks to explore another path.

BFS is usually preferred for minimum-edge paths in an unweighted graph. DFS is useful for reachability, connected components, cycle detection, topological ordering and state-space exploration.

## 2. Vocabulary
- **Traversal:** systematically visiting vertices.
- **Backtracking:** returning to an earlier vertex when the current path cannot continue.
- **Recursion stack:** method-call frames waiting for deeper calls to finish.
- **Explicit stack:** a data structure that simulates recursive DFS.
- **Discovery / finish time:** when a vertex is first visited and when its exploration completes.
- **White / gray / black:** undiscovered, active and fully processed states.

## 3. Recursive DFS in Java 17

~~~java
import java.util.*;

public final class DepthFirstSearch {
    private DepthFirstSearch() {}

    public static <T> List<T> traversal(
            Map<T, List<T>> graph, T start) {
        Objects.requireNonNull(graph, "graph must not be null");
        Objects.requireNonNull(start, "start must not be null");

        List<T> order = new ArrayList<>();
        Set<T> visited = new HashSet<>();
        visit(graph, start, visited, order);
        return List.copyOf(order);
    }

    private static <T> void visit(
            Map<T, List<T>> graph,
            T current,
            Set<T> visited,
            List<T> order) {
        if (!visited.add(current)) return;

        order.add(current);
        for (T neighbour : graph.getOrDefault(current, List.of())) {
            visit(graph, neighbour, visited, order);
        }
    }
}
~~~

The visited set prevents cycles from causing infinite recursion.

## 4. Iterative DFS

For deep or unbounded graphs, recursion can overflow the Java call stack. An explicit stack avoids one Java frame per vertex.

~~~java
public static <T> List<T> iterativeTraversal(
        Map<T, List<T>> graph, T start) {
    Objects.requireNonNull(graph, "graph must not be null");
    Objects.requireNonNull(start, "start must not be null");

    List<T> order = new ArrayList<>();
    Set<T> discovered = new HashSet<>();
    Deque<T> stack = new ArrayDeque<>();

    discovered.add(start);
    stack.push(start);

    while (!stack.isEmpty()) {
        T current = stack.pop();
        order.add(current);

        List<T> neighbours = graph.getOrDefault(current, List.of());
        for (int i = neighbours.size() - 1; i >= 0; i--) {
            T neighbour = neighbours.get(i);
            if (discovered.add(neighbour)) {
                stack.push(neighbour);
            }
        }
    }
    return List.copyOf(order);
}
~~~

Marking on push ensures a vertex is pushed once. Reverse iteration preserves the same neighbour visitation order as the recursive version for list-backed adjacency.

## 5. Trace

~~~text
A -> B, C
B -> D, E
C -> F
D -> -
E -> -
F -> -
~~~

With neighbour order preserved, recursive DFS visits:

A → B → D → E → C → F

BFS from the same start visits A, B, C, D, E, F. Traversal order depends on neighbour ordering; a graph has no single universal DFS order.

## 6. Complexity
For an adjacency list:
- Time: O(V + E), each vertex is discovered once and each adjacency entry is examined.
- Auxiliary space: O(V) for visited state and recursion/explicit stack.
- Recursive call depth can reach O(V).
- An adjacency matrix generally requires O(V²) scanning.

A traversal from one start visits only its reachable component. To cover a disconnected graph, start a traversal from each still-unvisited vertex.

## 7. DFS applications

### Connected components
For an undirected graph, start DFS from every unvisited vertex. Each traversal discovers one connected component.

### Cycle detection
- Undirected graph: track the parent; a visited neighbour other than the parent indicates a cycle.
- Directed graph: use three states (unvisited, active, complete). An edge to an active vertex indicates a back edge and a directed cycle.

A plain visited set is not enough to distinguish all directed-cycle cases.

### Topological ordering
For a directed acyclic graph (DAG), append a vertex after all outgoing neighbours finish. Reverse the finish order for a topological ordering. A cycle means no valid topological order exists.

### Strongly connected components
Kosaraju's and Tarjan's algorithms use DFS structure to find strongly connected components.

### Backtracking
DFS can explore combinations, paths and decision trees. Add pruning and explicit limits when the search space is large.

## 8. BFS vs DFS

| Requirement | Suitable approach |
|---|---|
| Minimum number of edges in an unweighted graph | BFS |
| Reachability from a start | BFS or DFS |
| Connected components | BFS or DFS |
| Directed-cycle detection | DFS with active/complete states, or Kahn's algorithm |
| Topological ordering | DFS or Kahn's algorithm |
| Very deep graph | Iterative DFS |
| Shortest path with non-negative weights | Dijkstra, not ordinary BFS/DFS |
| Enumerating paths | DFS with path tracking and bounds |

DFS does not guarantee a shortest path.

## 9. Production concerns
- Prefer iterative DFS when graph depth is not bounded.
- Define behaviour for nulls and missing adjacency entries.
- Use a snapshot or explicit consistency model if the graph can change during traversal.
- Bound depth, visited vertices and execution time for user-controlled graphs.
- Make ordering deterministic if tests or APIs depend on it.
- Avoid exposing sensitive customer relationship graphs.
- Do not confuse traversal with a fraud decision; fraud decisions require validated features, policies and governance.

## 10. Unit-test checklist
Test an isolated vertex, chain, branching graph, cycle, self-loop, disconnected components, duplicate edges, missing adjacency entry, deep chain, directed back edge, directed cross edge and cyclic topological-sort input.

## 11. Practice tasks
1. Implement iterative DFS with a discovered set.
2. Count connected components.
3. Detect an undirected cycle.
4. Detect a directed cycle using three-state colouring.
5. Produce a topological order and detect cycles.
6. Implement Kosaraju's algorithm.
7. Compare BFS and DFS on a synthetic service-dependency graph.

## 12. Senior interview follow-ups
1. Why can recursive DFS fail even when heap memory is available?
2. Why does directed-cycle detection need an active recursion state?
3. What is the difference between a back edge and a cross edge?
4. How does topological sorting support dependency scheduling?
5. When is Kahn's algorithm preferable?
6. How would you traverse a graph that changes during processing?
7. How would you cap resource consumption for a user-supplied graph?

**Lesson outcome:** explain and implement recursive and iterative DFS in Java 17, reason about complexity, detect graph structures and select DFS only when its properties match the problem.

### Suggested answers

1. Recursive DFS consumes one call frame per depth on the thread's stack. A sufficiently deep graph can exhaust that stack even when heap memory remains; iterative DFS stores its frontier on the heap.
2. A directed cycle is detected by an edge to a vertex currently active on the DFS path (gray). A visited set alone cannot distinguish that from an edge to an already completed vertex.
3. A back edge points to an ancestor still active in the DFS tree and proves a directed cycle. A cross edge connects vertices where neither is an ancestor of the other; it does not by itself prove a cycle.
4. A topological order places each prerequisite before the work that depends on it, allowing valid build, deployment or task scheduling for a DAG.
5. Kahn's algorithm is convenient when indegrees are available, an iterative queue is preferred, or cycle detection via processed-vertex count is useful. DFS postorder is also valid; choose based on graph representation and needs.
6. Use a snapshot/version or explicit read lock so one traversal observes a defined graph. If eventual/incremental traversal is intended, specify how additions and removals affect visited state and results.
7. Validate input limits and enforce bounds on vertices, edges, depth/frontier, execution time and memory. Apply admission control and return a clear limit error; never expose protected graph data.

**Lesson outcome:** explain and implement recursive and iterative DFS in Java 17, reason about complexity, detect graph structures and select DFS only when its properties match the problem.
