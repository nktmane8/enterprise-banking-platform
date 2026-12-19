# Coding and Data Structures & Algorithms Interview Guide

> **Answer quality:** Explain the underlying concept and mechanism, demonstrate a practical solution, address correctness/performance and edge cases, compare alternatives, and cover production concerns where relevant. Tailor the depth to the problem and include useful Senior/Staff/Architect-level follow-up questions. Do not expose this editorial guidance as a formula in the answer itself.

For every coding problem, explain the approach before implementation and validate edge cases before optimizing.

## Problem-solving sequence

1. Restate the problem and clarify input constraints.
2. Work through a normal example and an edge case.
3. Start with a correct baseline approach.
4. Choose data structures based on required operations.
5. Explain the algorithm and loop invariants.
6. Implement readable Java with meaningful names.
7. Test empty, null (if permitted), duplicate, boundary and overflow cases.
8. State time and space complexity.
9. Discuss alternatives and production concerns.

## Common topic groups

- Strings: reversal, frequency counting, Unicode and whitespace handling.
- Arrays: two pointers, sliding window, prefix sums and sorting.
- Hashing: frequency maps, deduplication and lookup.
- Linked lists: reversal, cycle detection and LRU cache.
- Trees: traversal, height, validation and lowest common ancestor.
- Graphs: BFS, DFS, cycle detection and shortest paths.
- Heaps: top-K and streaming aggregation.
- Dynamic programming: state definition, transition and space optimization.
- Java Streams: grouping, partitioning, sorting and aggregation.

## Java-specific correctness checks

- Prefer long when intermediate integer arithmetic can overflow.
- Use BigDecimal with explicit scale and rounding for money.
- Avoid == for String content comparison.
- Consider Unicode code points when the requirement is character-based rather than UTF-16 code-unit-based.
- Do not mutate shared state from parallel streams.
- State whether input mutation is allowed.
- For concurrent structures, explain synchronization and visibility, not just the collection name.

## Example prompts

- Find the largest prime factor of a positive integer.
- Reverse a string while preserving whitespace positions.
- Build an LRU cache with O(1) average get and put.
- Group records by a key and calculate counts or averages.
- Traverse a graph using BFS and DFS.
- Find the top K most frequent values.

For each, justify complexity and test negative, empty, repeated and boundary inputs.
