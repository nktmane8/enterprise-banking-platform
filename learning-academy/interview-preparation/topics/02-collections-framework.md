# Java Collections Framework — Interview Questions and Model Answers

This is a general-purpose technical interview reference. Questions are technology-focused; answers explain mechanisms, design choices, edge cases and operational implications. Examples use neutral domain terminology and synthetic data.

## CIMPACT answer standard

> **Answer standard:** Apply [CIMPACT](../../../../docs/TECHNICAL_ANSWER_FRAMEWORK.md) to substantial answers. Cover all six dimensions where relevant; tailor complexity, correctness, alternatives and operational depth to this topic. Include a Developer and Lead perspective plus senior follow-ups for important questions.

Do not claim a tool, framework feature or production experience unless you can explain and substantiate it.
---

## Compare HashMap, LinkedHashMap and TreeMap.

**Model answer**

HashMap offers average O(1) operations without a defined iteration order and permits one null key. LinkedHashMap maintains insertion or access order with near O(1) operations, making it useful for LRU. TreeMap is a red-black tree with sorted keys and O(log n) operations. Null-key behaviour depends on comparator/natural ordering.

---

## What data structures do TreeMap and ConcurrentHashMap use?

**Model answer**

TreeMap uses a red-black tree. Modern ConcurrentHashMap uses a bucket table, CAS for some insertions, bin-level synchronization under contention, tree bins for heavily collided buckets and cooperative resizing. It is not the old fixed-segment-lock implementation.
