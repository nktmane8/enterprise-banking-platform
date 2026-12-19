# Java 17 Topic 3 — Strings, String Pool and Unicode

## Learning objectives

After this lesson, you should be able to explain Java string immutability, distinguish references from content equality, reason about the String Pool, choose StringBuilder appropriately, and avoid corrupting Unicode text when measuring or truncating it.

All examples use synthetic banking reference text. These exercises do not define real customer identifiers or authorization rules.

## 1. Concept and practical motivation

- `String` is immutable: operations that appear to modify text return another string; the original value does not change.
- `==` compares object references; `equals()` compares string content.
- The String Pool allows equal string literals to share a canonical instance.
- Java `char` is a UTF-16 code unit, not necessarily a complete Unicode character.
- User-visible characters, Unicode code points and UTF-16 code units are different measures.

Example:

~~~java
String first = "TRANSFER";
String second = new String("TRANSFER");

System.out.println(first == second);      // false: different references
System.out.println(first.equals(second)); // true: same content
System.out.println(second.intern() == first); // true: canonical pooled reference
~~~

Never use reference identity (`==`) to compare business text.

## 2. Internal working and JDK 17 details

### String representation

- A Java 17 `String` stores text in a private byte array plus a coder flag (Compact Strings, JEP 254).
- Latin-1-compatible content can use one byte per code unit; other UTF-16 content uses two bytes per code unit.
- The representation is an implementation detail, not an API contract. Do not depend on the backing array or coder.
- The public `length()` method reports UTF-16 code units.
- `codePointCount()` counts Unicode code points; a supplementary character usually occupies two UTF-16 code units.

### String Pool and `intern()`

- String literals and compile-time constant string expressions are interned.
- `intern()` returns the canonical pooled string equal to the receiver.
- The pool is managed by the JVM; interned strings live on the Java heap in modern JDKs (not the old PermGen model).
- Pooling can reduce duplicate retained strings, but explicit interning of high-cardinality untrusted input can create memory and CPU pressure.
- Do not use `intern()` as a general-purpose cache or synchronization mechanism.

### Concatenation

- The Java compiler/runtime optimizes string concatenation; since Java 9, common concatenation expressions use `invokedynamic` and `StringConcatFactory`.
- This does not make repeated concatenation in a loop free: repeatedly copying an ever-growing prefix can approach quadratic total copying.
- Use `StringBuilder` for repeated appends in one thread or a local operation. It is mutable and not thread-safe.
- Use `StringJoiner` or `String.join` for delimiter-oriented assembly.

### Unicode boundaries

- A supplementary code point (for example, many emoji) uses a surrogate pair in UTF-16.
- Truncating with `substring(0, n)` where `n` is a UTF-16 index can split a surrogate pair.
- Combining marks may form one displayed grapheme with a preceding letter while remaining separate code points.
- Grapheme-cluster segmentation is more complex than code-point counting; use `BreakIterator` or a Unicode-aware library when a user-interface requirement is about displayed characters.
- Unicode normalization (NFC/NFD/NFKC/NFKD) addresses canonical/compatibility equivalence, not visual confusables or every security issue.

## 3. Synthetic banking example

A simulated operations screen receives a reference description such as `Cafe\u0301-TRANSFER-😀`. A search index may want NFC-normalized, locale-independent matching. A UI preview may need a maximum number of Unicode code points without cutting a surrogate pair.

These are separate concerns:

1. Search canonicalization is for matching display/search text.
2. Truncation is for presentation.
3. Business identity must follow an explicit domain contract and must not silently inherit search normalization.
4. Authorization must use trusted identifiers and access-control rules, never a lowercased or normalized display string.

## 4. Executable Java 17 lab

Location: `java-learning-labs/src/main/java/com/enterprisebanking/learning/text/TextUtilities.java`

The lab implements:

- `codePointCount`: counts code points, not UTF-16 code units.
- `truncateByCodePoints`: truncates at a code-point boundary.
- `canonicalizeForSearch`: NFC normalization and `Locale.ROOT` lowercasing for search-only matching.
- `isBlank`: exposes the JDK's `String.isBlank()` semantics.

Run:

~~~bash
mvn -f java-learning-labs/pom.xml -Dtest=TextUtilitiesTest test
mvn -f java-learning-labs/pom.xml clean verify
~~~

### Complexity

Let `n` be the number of UTF-16 code units in the input.

| Operation | Time | Additional space | Notes |
|---|---:|---:|---|
| `length()` | O(1) | O(1) | UTF-16 code-unit count |
| `codePointCount(0, length)` | O(n) | O(1) | Scans surrogate pairs |
| `isBlank()` | O(n) worst case | O(1) | May stop at first non-whitespace code point |
| `truncateByCodePoints()` | O(n) worst case | O(k) for returned prefix | Offset scan plus substring copy; `k` is retained UTF-16 length |
| `canonicalizeForSearch()` | O(n) typical linear pass per stage | O(n) | Normalization and case mapping allocate intermediate/result strings |

Complexity describes the algorithmic work, not a promise about exact JDK implementation details or allocation sizes.

## 5. JUnit 5 test coverage

Location: `java-learning-labs/src/test/java/com/enterprisebanking/learning/text/TextUtilitiesTest.java`

The tests cover:

1. Supplementary characters where `length()` differs from code-point count.
2. Combining marks versus precomposed characters.
3. Truncation without splitting a surrogate pair.
4. Zero and oversized truncation limits.
5. Negative limits and null input.
6. Canonically equivalent composed/decomposed search text.
7. Locale-independent case mapping.
8. JDK whitespace behaviour, including non-breaking space.
9. Null handling for every public utility.

## 6. Failure cases and production engineering caveats

- **Using `==`:** a value that happens to be pooled may pass a test while dynamically created equal text fails. Always use `equals()` for content.
- **Using `length()` for visible characters:** supplementary characters occupy two UTF-16 code units; combining sequences may occupy multiple code points.
- **Naive substring truncation:** can leave an unpaired surrogate. Decide whether the requirement is code points or grapheme clusters.
- **Blind normalization:** can change identifiers and can collapse distinctions that the domain considers meaningful. Normalize only under a documented domain contract.
- **Locale-sensitive lowercasing:** default-locale transformations can behave differently across machines. Use `Locale.ROOT` for locale-neutral technical keys, while remembering that it is not full Unicode case folding.
- **Treating normalization as spoof protection:** NFC does not prevent homoglyph/confusable attacks. Apply appropriate identifier allow-lists and security controls separately.
- **Unbounded `intern()`:** high-cardinality user input can pressure the JVM's shared string table. Measure before using it.
- **String concatenation in loops:** repeated immutable copies can create allocation and GC pressure. Use a builder for repeated local appends.

## 7. Trade-offs

- `String` immutability simplifies sharing, hashing and thread safety, but repeated transformations allocate new objects.
- `StringBuilder` reduces intermediate allocations for repeated appends, but exposes mutable state and is not thread-safe.
- `intern()` can reduce duplicate retained literals, but introduces shared-pool lookup and retention considerations; it is not a substitute for a bounded cache.
- Code-point truncation protects surrogate pairs, but does not guarantee a whole displayed grapheme. UI requirements may need grapheme segmentation.
- NFC is useful for canonical-equivalence matching, but normalization policy must be specific to the field and business domain.

## 8. Senior interview perspective

**Two-minute answer:** Java `String` is immutable and represents text using UTF-16 semantics at the API boundary. Its `length()` is the number of UTF-16 code units, not Unicode code points or user-perceived characters. Java 17 uses Compact Strings internally, storing Latin-1-compatible content more compactly and using UTF-16 when needed; that is an implementation detail. String literals and compile-time constants are interned, and `intern()` returns a canonical pooled reference, but I would not intern arbitrary high-cardinality input. Content comparison uses `equals()`, never `==`. For concatenation, the runtime optimizes expressions, while repeated loop concatenation can still create avoidable copying; I use a local `StringBuilder` for repeated appends. For text boundaries, I distinguish UTF-16 indexes, code points and grapheme clusters. Search normalization such as NFC plus `Locale.ROOT` lowercasing is appropriate only for a documented search field, never as a generic identity or authorization rule.

### Senior follow-up questions

1. **Why can `"A😀B".length()` be 4 while the code-point count is 3?**  
   The emoji is a supplementary code point encoded as a UTF-16 surrogate pair, so it consumes two `char` code units.

2. **Does `intern()` make string comparison faster and should we use it for every ID?**  
   It can make reference equality possible for canonical pooled instances, but lookup has cost and high-cardinality input can pressure the pool. Use `equals()` and a bounded domain-appropriate cache instead.

3. **Why can NFC normalization still be insufficient for security?**  
   Canonical normalization does not detect visual confusables or enforce an allowed identifier alphabet. Security validation is a separate policy.

4. **When is `StringBuilder` preferable to `+`?**  
   For repeated appends in a loop or a sequence of incremental operations. For a small fixed expression, the compiler/runtime already optimizes concatenation.

5. **What is the difference between code-point truncation and grapheme truncation?**  
   Code-point truncation avoids splitting surrogate pairs. Grapheme truncation also keeps combining sequences and joined emoji sequences intact as perceived characters.

## 9. Exercises

1. Add a method that truncates by grapheme cluster using `BreakIterator`; test combining marks and supplementary characters.
2. Compare NFC and NFKC using synthetic full-width and compatibility characters. Explain why NFKC may be unsafe for identifiers.
3. Benchmark repeated `+` concatenation against `StringBuilder` with JMH in a separate optional exercise; do not add benchmark dependencies to the base lab without a separate decision.
4. Inspect compiler output for a concatenation expression on Java 17 and explain the role of `invokedynamic`.

Completion criteria: all unit tests pass; you can explain the three text-length models, String Pool trade-offs, Java 17 Compact Strings, normalization boundaries and concatenation costs without relying on implementation folklore.
