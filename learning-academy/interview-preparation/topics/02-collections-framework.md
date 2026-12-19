# Java Collections Framework — Interview Questions and Model Answers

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

## Compare HashMap, LinkedHashMap and TreeMap.

**Model answer**

HashMap offers average O(1) operations without a defined iteration order and permits one null key. LinkedHashMap maintains insertion or access order with near O(1) operations, making it useful for LRU. TreeMap is a red-black tree with sorted keys and O(log n) operations. Null-key behaviour depends on comparator/natural ordering.

---

## What data structures do TreeMap and ConcurrentHashMap use?

**Model answer**

TreeMap uses a red-black tree. Modern ConcurrentHashMap uses a bucket table, CAS for some insertions, bin-level synchronization under contention, tree bins for heavily collided buckets and cooperative resizing. It is not the old fixed-segment-lock implementation.
