# Java 17 Lesson 06 — Object Equality, hashCode and Immutability

## Learning outcome

Implement a correct immutable value type, explain the equals/hashCode contract, and predict how HashSet and HashMap use it.

## 1. Why this matters

Banking applications use identifiers as keys in maps, sets, caches and deduplication structures. If two logically identical identifiers compare incorrectly, duplicate detection and lookups can fail. If a key changes after insertion into a hash-based collection, it can become unreachable through normal lookup.

## 2. Equality is a domain decision

The lab models a synthetic customer reference whose identity is the pair:
- Issuer, such as CORE or CARDS.
- Reference value, such as CUST-1001.

The value alone is not unique across issuers. Equality must compare both fields. The constructor trims both fields and canonicalizes the issuer with Locale.ROOT; it deliberately preserves the case of the reference value because case sensitivity is a domain rule, not a universal Java rule.

## 3. The equals contract

For non-null references, equals must be:
1. Reflexive: x.equals(x) is true.
2. Symmetric: if x.equals(y), then y.equals(x).
3. Transitive: if x.equals(y) and y.equals(z), then x.equals(z).
4. Consistent while equality-relevant state is unchanged.
5. False when compared with null.

The hash contract adds: equal objects must have equal hash codes. Unequal objects may share a hash code; collisions are permitted.

## 4. Internal working of HashSet and HashMap

A HashSet is backed by a HashMap. A hash-based lookup computes a hash, selects a bucket, and then checks candidate keys using hash/equality semantics. Modern JDK implementations may treeify heavily-collided bins under specific conditions; do not assume every collision chain is always a linked list.

Expected lookup is approximately O(1) with a well-distributed hash function. Severe collisions can degrade lookup; exact behaviour depends on table capacity, collision distribution and JDK implementation.

## 5. Implementation

The executable example is:
- java-learning-labs/src/main/java/com/enterprisebanking/learning/core/CustomerReference.java
- java-learning-labs/src/test/java/com/enterprisebanking/learning/core/CustomerReferenceTest.java

The class is final, fields are private and final, and no mutator is exposed. Both identity fields participate in equals and hashCode. The test suite checks the equality contract, issuer scoping, normalization, invalid inputs and duplicate elimination in a HashSet.

Run the isolated learning lab:

~~~bash
mvn -f java-learning-labs/pom.xml clean verify
~~~

Run both the learning lab and the simulated banking application:

~~~bash
mvn -f java-learning-labs/pom.xml clean verify
mvn -f banking-platform/pom.xml clean verify
~~~

## 6. Failure scenarios and design trade-offs

- Mutable key: changing an equality field after insertion can make lookup fail. Prefer immutable keys.
- Incomplete equality: comparing only the reference value creates false equality across issuers.
- Inconsistent hash: equal values with different hash codes can occupy different buckets and violate collection expectations.
- Over-normalization: lowercasing every identifier may merge values that the external system considers distinct.
- Sensitive logging: never log real customer identifiers. This lab uses synthetic values only.

## 7. Complexity

- equals: O(k), where k is the length of the compared identifier strings.
- hashCode: O(k) for the strings on first calculation in the general model; String may cache its hash in current JDK implementations.
- HashSet.add/contains: expected O(1) under a healthy hash distribution; worst-case behaviour depends on collisions and implementation details.

## 8. Exercises

1. Add a test proving that the same value from two different issuers is not equal.
2. Change the value normalization policy and explain how it changes domain identity.
3. Implement a deliberately broken mutable key in a separate test-only example and demonstrate why lookup can fail after mutation.
4. Compare a normal class implementation with a Java 17 record. Explain when generated equality is appropriate and when domain-specific equality requires a class.

## Senior interview follow-ups

1. Why must equal objects have equal hash codes, but unequal objects do not need different hash codes?
2. What happens when a mutable object is used as a HashMap key and a field used by hashCode changes?
3. How do hash collisions affect lookup, and what changed in modern HashMap implementations?
4. When would you choose a record over a final class for a value object?
5. Why is canonicalization part of domain design rather than a generic utility concern?

## Completion checklist

- [ ] Explain all five equals contract properties.
- [ ] Explain the equal-object hash-code requirement.
- [ ] Trace a HashSet.add and contains operation.
- [ ] Run the JUnit tests.
- [ ] Complete the mutable-key exercise and explain the failure.
