# Java Collections Framework — Interview Questions and Model Answers

This is a general-purpose technical interview reference. Questions are technology-focused; answers explain mechanisms, design choices, edge cases and operational implications. Examples use neutral domain terminology and synthetic data.

## Answer quality

Substantial answers should naturally explain the concept, internal mechanism, practical implementation, correctness/performance and edge cases, alternatives, and relevant production operations. Tailor depth to the topic and include useful Senior/Staff/Architect-level follow-up questions. Do not expose this editorial guidance as a formula in the answer itself.

Do not claim a tool, framework feature or production experience unless you can explain and substantiate it.
---

## Compare HashMap, LinkedHashMap and TreeMap.

**Model answer**

HashMap offers average O(1) operations without a defined iteration order and permits one null key. LinkedHashMap maintains insertion or access order with near O(1) operations, making it useful for LRU. TreeMap is a red-black tree with sorted keys and O(log n) operations. Null-key behaviour depends on comparator/natural ordering.

---

## What data structures do TreeMap and ConcurrentHashMap use?

**Model answer**

TreeMap uses a red-black tree. Modern ConcurrentHashMap uses a bucket table, CAS for some insertions, bin-level synchronization under contention, tree bins for heavily collided buckets and cooperative resizing. It is not the old fixed-segment-lock implementation.
