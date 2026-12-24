# Java Learning Track — Java 17

This track is a sequential, hands-on Java curriculum. The primary goal is to understand language behaviour and JVM internals deeply enough to implement, test, debug and explain enterprise Java systems. All exercises use synthetic banking examples and isolated learning code.

## Lesson sequence

| Order | Topic | Status | Main outcome |
|---:|---|---|---|
| 1 | Classes, objects, encapsulation, abstraction, inheritance, polymorphism and composition | Integrated in PR #33; learner practice pending | Model behaviour with clear invariants and small contracts |
| 2 | Object equality, hashCode and immutability | Lab merged in PR #32; learner practice pending | Build correct immutable value types and use hash-based collections safely |
| 3 | Strings, String Pool and Unicode text handling | Merged in PR #34; learner practice pending | Understand immutability, interning, concatenation and Unicode concerns |
| 4 | Exceptions and error design | Merged in PR #41; learner practice pending | Design exception hierarchies and preserve failure semantics |
| 5 | Collections internals | Merged in PR #55; learner practice pending | Understand ArrayList, LinkedList, HashMap, HashSet and ConcurrentHashMap |
| 6 | Generics and type erasure | Merged in PR #69; learner practice pending | Design type-safe APIs and understand runtime limitations |
| 7 | Lambdas, functional interfaces and method references | Merged in PR #82; learner practice pending | Pass behaviour as a value and compose small, testable policies |
| 8 | Stream API and collectors | Merged in PR #84; exact-head Java 17/21 CI passed | Understand pipelines, laziness, parallelism and collector contracts |
| 9 | Optional and null-safety | Present on main; learner practice pending | Model expected absence clearly and keep failure semantics explicit |
| 10 | Records, sealed classes and `instanceof` pattern matching | Merged in PR #115; exact-head Java 17/21 CI passed | Model immutable values and finite outcome hierarchies using final Java 17 features |
| 11 | JVM runtime, memory, class loading and JIT | Reviewed and expanded; heap/retention lab authored; CI pending | Explain reachability, class-loader lifecycle, JIT behaviour and evidence-driven memory diagnosis |
| 12 | Concurrency and Java Memory Model | Planned | Reason about visibility, ordering, atomicity and happens-before |
| 13 | Executors, CompletableFuture and virtual threads | Planned | Choose concurrency models using workload and resource constraints |
| 14 | Class loading, reflection and annotations | Planned | Understand dynamic loading and framework behaviour |
| 15 | I/O, NIO, serialization and large-file processing | Planned | Process data safely with bounded memory |
| 16 | Performance, profiling and garbage collection | Planned | Diagnose allocation, latency and throughput issues |

## Lesson format

Every topic should contain:
1. Concept and practical motivation.
2. Internal working and relevant JDK behaviour.
3. Synthetic banking or enterprise example.
4. Java 17 implementation in java-learning-labs.
5. JUnit 5 tests, including edge and failure cases.
6. Complexity and performance implications where applicable.
7. Trade-offs and production engineering caveats.
8. Senior-level interview answer and follow-up questions.
9. Exercises with explicit completion criteria.

## Run the labs

~~~bash
mvn -f java-learning-labs/pom.xml clean verify
~~~

The labs are intentionally separate from the simulated Spring Boot application. They do not require PostgreSQL, Kafka, external services or real data.

### Lesson 11 — [JVM runtime, memory, class loading and JIT](lesson-03-jvm-runtime-memory.md)\n\nReviewed and expanded for Java 17/HotSpot boundaries, memory-failure classification, safe diagnostics and an executable heap/retention lab.\n\n### Lesson 14 — [Records, sealed classes and pattern matching](lesson-14-records-sealed-classes-pattern-matching.md)

Java 17 records, sealed interfaces and final `instanceof` pattern matching. Pattern matching for `switch` is not used because it was preview-only in Java 17.

## Existing domain-oriented Java lessons

The money/currency and account-lifecycle lessons are useful domain examples, but they do not replace the sequential Core Java curriculum. See the links in the Learning Academy index.

## Registry and traceability

See the [149-row skills-matrix crosswalk](../SKILLS_MATRIX_CROSSWALK.csv), [canonical lesson registry](../LESSON_REGISTRY.md) and [authoritative references/version baseline](../REFERENCES_AND_VERSION_BASELINE.md). This index is navigation only; consult the matrix's independent Learning, Application and Operations statuses before treating a topic as complete.
