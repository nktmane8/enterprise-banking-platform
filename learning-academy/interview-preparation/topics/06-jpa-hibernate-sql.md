# JPA, Hibernate and SQL — Interview Questions and Model Answers

This is a general-purpose technical interview reference. Questions are technology-focused; answers explain mechanisms, design choices, edge cases and operational implications. Examples use neutral domain terminology and synthetic data.

## Answer quality

Substantial answers should naturally explain the concept, internal mechanism, practical implementation, correctness/performance and edge cases, alternatives, and relevant production operations. Tailor depth to the topic and include useful Senior/Staff/Architect-level follow-up questions. Do not expose this editorial guidance as a formula in the answer itself.

Do not claim a tool, framework feature or production experience unless you can explain and substantiate it.
---

## How do you map composite primary keys in JPA?

**Model answer**

Use @EmbeddedId with @Embeddable or @IdClass. The key class must implement equals/hashCode consistently and be serializable. @MapsId can map relationships sharing key components. Align database uniqueness and index design with the composite key.

---

## How do you optimize a slow SQL query?

**Model answer**

Inspect actual execution plans, row estimates, scans, joins, sorts, waits and index selectivity. Avoid SELECT *, N+1 queries and unbounded result sets. Check connection-pool saturation and lock contention. Measure with representative data before/after; indexes improve reads but add write and storage costs.
