# Streams and Functional Programming — Interview Questions and Model Answers

This is a general-purpose technical interview reference. Questions are technology-focused; answers explain mechanisms, design choices, edge cases and operational implications. Examples use neutral domain terminology and synthetic data.

## CIMPACT answer standard

> **Answer standard:** Apply [CIMPACT](../../../../docs/TECHNICAL_ANSWER_FRAMEWORK.md) to substantial answers. Cover all six dimensions where relevant; tailor complexity, correctness, alternatives and operational depth to this topic. Include a Developer and Lead perspective plus senior follow-ups for important questions.

Do not claim a tool, framework feature or production experience unless you can explain and substantiate it.
---

## Intermediate versus terminal stream operations?

**Model answer**

Intermediate operations such as map/filter are lazy and return another stream. Terminal operations such as collect/count trigger traversal. A stream is single-use. Stateful operations such as sorted may buffer or require global knowledge; stateless operations process elements independently.

---

## Group employees by department, sort salary descending and calculate averages.

**Model answer**

Use groupingBy(Employee::department). For a sorted result, collect each group and sort with Comparator.comparing(Employee::salary).reversed(). For averages, use averagingDouble or an explicit BigDecimal aggregation when salary precision matters. Avoid mutating shared state inside a stream.

---

## Count frequency of each item using Streams.

**Model answer**

Use groupingBy(Function.identity(), counting()) to produce Map<T,Long>. Complexity is O(n) expected time and O(k) additional space for k distinct values. Choose a map supplier if ordering is required.

---

## groupingBy versus partitioningBy?

**Model answer**

groupingBy supports arbitrary keys and any number of groups. partitioningBy uses a Predicate and produces two Boolean buckets. Both support downstream collectors such as counting, mapping and averaging.
