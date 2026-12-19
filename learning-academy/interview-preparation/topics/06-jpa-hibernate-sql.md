# JPA, Hibernate and SQL — Interview Questions and Model Answers

This is a general-purpose technical interview reference. Questions are technology-focused; answers explain mechanisms, design choices, edge cases and operational implications. Examples use neutral domain terminology and synthetic data.

## CIMPACT answer standard

> **Answer standard:** Apply [CIMPACT](../../../../docs/TECHNICAL_ANSWER_FRAMEWORK.md) to substantial answers. Cover all six dimensions where relevant; tailor complexity, correctness, alternatives and operational depth to this topic. Include a Developer and Lead perspective plus senior follow-ups for important questions.

Do not claim a tool, framework feature or production experience unless you can explain and substantiate it.
---

## How do you map composite primary keys in JPA?

**Model answer**

Use @EmbeddedId with @Embeddable or @IdClass. The key class must implement equals/hashCode consistently and be serializable. @MapsId can map relationships sharing key components. Align database uniqueness and index design with the composite key.

---

## How do you optimize a slow SQL query?

**Model answer**

Inspect actual execution plans, row estimates, scans, joins, sorts, waits and index selectivity. Avoid SELECT *, N+1 queries and unbounded result sets. Check connection-pool saturation and lock contention. Measure with representative data before/after; indexes improve reads but add write and storage costs.
