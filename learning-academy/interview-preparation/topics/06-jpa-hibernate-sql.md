# JPA, Hibernate and SQL — Interview Questions and Model Answers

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

## How do you map composite primary keys in JPA?

**Model answer**

Use @EmbeddedId with @Embeddable or @IdClass. The key class must implement equals/hashCode consistently and be serializable. @MapsId can map relationships sharing key components. Align database uniqueness and index design with the composite key.

---

## How do you optimize a slow SQL query?

**Model answer**

Inspect actual execution plans, row estimates, scans, joins, sorts, waits and index selectivity. Avoid SELECT *, N+1 queries and unbounded result sets. Check connection-pool saturation and lock contention. Measure with representative data before/after; indexes improve reads but add write and storage costs.
