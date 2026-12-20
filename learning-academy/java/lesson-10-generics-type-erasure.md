# Java 17 Lesson 10 — Generics, Wildcards and Type Erasure

> **Curriculum order:** 6 — Generics and type erasure
> **Status:** Merged in PR #69; exact-head Java 17/21 CI passed; learner practice pending
> **Lab:** java-learning-labs, package com.enterprisebanking.learning.generics
> **Data:** Synthetic batch transfer values only

## 1. Concept and production context

Generics move type errors from runtime to compile time and let one implementation work safely across multiple types.

- A type parameter names a type supplied by the caller, such as T, K, V or R.
- A parameterized type such as List<String> is not a subtype of List<Object>; generic classes are invariant.
- Wildcards express variance at API boundaries: extends for producers, super for consumers.
- Bounds constrain what operations are legal, for example T extends Number or T extends Comparable<T>.
- Generic methods can declare their own type parameters independently of the class.
- Type erasure preserves backward compatibility by removing most generic type arguments from runtime class identity.

In banking software, a batch processor may accept transfer commands of a subtype, return a typed result, map accepted/rejected records to a new representation and combine heterogeneous result batches without raw casts.

## 2. Internal working and Java 17 details

### Type parameters and bounds

- A class can declare one or more parameters: BatchResult<T>, Map<K,V>.
- An upper bound permits operations guaranteed by the bound: T extends Number.
- Multiple bounds use the class first, followed by interfaces: T extends Number & Comparable<T>.
- A generic method declares its own parameter: static <T> List<T> copy(Collection<? extends T> source).
- Static members cannot use the class's T because a static member belongs to the class, not one parameterized instance.

### Invariance and wildcards

- List<Integer> is not assignable to List<Number>; otherwise a Double could be inserted into a List<Integer>.
- Collection<? extends Number> is a producer of Number values. Read values as Number; do not add a concrete Number because the actual subtype is unknown.
- Collection<? super Integer> is a consumer of Integer values. Add Integer values safely; reads are only guaranteed as Object.
- PECS: Producer Extends, Consumer Super.
- Prefer a type parameter when the same type relationship appears in multiple places; use a wildcard when a method only needs variance at one boundary.
- Avoid returning wildcard-heavy types unless callers genuinely benefit from the flexibility.

### Generic methods and type inference

- The compiler infers type arguments from method arguments, target type and constraints.
- Explicit type arguments are useful when inference is ambiguous or improves readability.
- A helper such as copy(Collection<? extends T>, Collection<? super T>) expresses a safe transfer from producer to consumer.
- Wildcard capture can preserve a relationship inside a helper method when a wildcard needs to be read and written through the same captured type.
- Do not add redundant type parameters that do not improve a relationship or constraint.

### Type erasure

- The Java compiler erases type parameters to their first bound, or Object when unbounded.
- A bounded T extends Number erases to Number.
- Runtime class identity does not distinguish List<String> from List<Integer>; both are List.
- The compiler inserts casts at call sites where needed and may generate bridge methods to preserve polymorphism after erasure.
- Overloads that differ only by generic type arguments have the same erasure and cannot coexist, for example process(List<String>) and process(List<Integer>).
- You cannot instantiate T directly, create a generic array such as new T[10], or test value instanceof List<String>.
- You can test value instanceof List<?> because the wildcard type is reifiable.
- Declaration metadata can retain generic signatures for reflection, but an ordinary object does not carry its concrete generic argument at runtime.

### Bridge methods

When a class implements a generic interface with a narrower type, the compiler may emit a synthetic bridge method so callers using the erased interface signature still dispatch correctly. Inspect with javap -c -v. Bridge methods are compiler machinery, not handwritten business methods.

### Raw types and heap pollution

- Raw List bypasses compile-time checks and can insert a value of the wrong type.
- An unchecked cast may fail later with ClassCastException at a distant call site.
- Heap pollution occurs when a parameterized variable refers to a value that violates its declared type, often through raw types or unsafe generic varargs.
- Avoid raw types; use List<?> when the element type is unknown.
- Generic varargs can be unsafe because arrays are reified while generic arguments are erased. Use @SafeVarargs only when the implementation is genuinely safe and the method is final, static or a constructor as required by the language.
- Do not suppress unchecked warnings broadly. Isolate and document any unavoidable boundary conversion.

### Runtime type tokens

A Class<T> token allows runtime validation for a concrete class, for example Class<T>.cast(value). It cannot represent all nested parameterized types such as Map<String,List<Long>>. Frameworks use richer Type or ParameterizedType tokens when they need generic metadata.

## 3. Synthetic banking lab — typed batch results

The lab implements BatchResult<T> with:
- immutable accepted and rejected collections;
- a generic factory accepting a collection of a subtype;
- map(Function<? super T, ? extends R>) to transform values without raw casts;
- copyAcceptedTo(Collection<? super T>) to write into a supertype destination;
- combine(Collection<? extends BatchResult<? extends T>>) to combine heterogeneous batches into a common supertype;
- typed rejection records that preserve a stable reason code.

This is an in-memory educational data structure. It does not persist transfer outcomes or provide distributed batch guarantees.

## 4. Java 17 implementation

See:
- java-learning-labs/src/main/java/com/enterprisebanking/learning/generics/BatchResult.java
- java-learning-labs/src/test/java/com/enterprisebanking/learning/generics/BatchResultTest.java

The implementation uses immutable copies, explicit null validation, a generic mapping function and bounded wildcard variance. It contains no raw types or unchecked casts.

## 5. JUnit 5 test coverage

BatchResultTest verifies:
- accepting subtype collections through an extends producer;
- copying values into a supertype consumer;
- mapping accepted and rejected items with a generic function;
- combining Integer and Double batches into BatchResult<Number>;
- preserving rejection values and codes;
- defensive copies and unmodifiable accessors;
- null and blank input rejection;
- empty heterogeneous batches.

Run the isolated lab:

~~~bash
mvn -f java-learning-labs/pom.xml clean verify
~~~

## 6. Production failure scenarios

| Failure | Root cause | Prevention or response |
|---|---|---|
| ClassCastException appears far from the source | Raw type or unchecked cast introduced heap pollution | Keep APIs parameterized; isolate unavoidable conversion and validate at the boundary |
| List<Integer> cannot be passed as List<Number> | Generic invariance | Use Collection<? extends Number> when only reading, or a generic method that preserves the relationship |
| Method accepts too broad a type | Missing upper bound | Add the smallest useful bound and avoid unnecessary constraints |
| Runtime check for List<String> fails to compile | Parameterized type is not reifiable | Check List<?> then validate elements explicitly |
| Generic overloads have a name clash | Both signatures erase to the same raw parameter type | Use distinct method names or a different parameter structure |
| Generic array creation fails | Arrays are reified while generic type arguments are erased | Use List<T>, a Class<T> token or a carefully bounded array factory |
| Unchecked warning is suppressed globally | Unsafe raw or varargs boundary is hidden | Narrow the suppression and document the invariant that makes it safe |
| API becomes difficult to call | Excessive wildcard nesting and unnecessary type parameters | Simplify the public signature; use private capture helpers internally |

## 7. Complexity and architecture trade-offs

For BatchResult with A accepted and R rejected values:
- Construction is O(A + R) time and memory because immutable defensive copies are created.
- map is O(A + R) time and allocates a new result.
- copyAcceptedTo is O(A) time and adds references to the destination.
- combine across N batches is O(total accepted + total rejected) time and memory.

Trade-offs:
1. Generics improve compile-time safety but do not validate untrusted JSON or database data; runtime boundary validation is still required.
2. Wildcards make APIs flexible but can reduce readability. Use PECS where it describes a real producer/consumer boundary.
3. Type erasure preserves Java compatibility but limits runtime type inspection, generic arrays and overload design.

## 8. Production best practices

- Prefer parameterized types over raw types everywhere.
- Use immutable value types for collection contents and explicit defensive copies at boundaries.
- Use extends for read-only producers and super for write-only consumers.
- Use bounded type parameters only when the implementation relies on the bound.
- Keep public APIs simple; hide wildcard capture complexity in private helpers.
- Never assume a generic type parameter is available at runtime.
- Use Class<T> or a Type token only when runtime type information is genuinely required.
- Validate deserialized values independently of generic compile-time declarations.
- Keep unchecked casts local, validated and documented.
- Treat compiler warnings as defects to investigate, not noise to suppress.
- Use javap to inspect erasure and bridge methods when diagnosing framework dispatch or binary compatibility.
- Do not use generic abstractions solely to avoid a few duplicated lines; abstraction should clarify a stable contract.

## 9. Senior interview answer

**Question: Explain Java type erasure and its production impact.**

"Generics provide compile-time type safety, but the compiler erases most type arguments from runtime class identity for backward compatibility. Unbounded parameters erase to Object and bounded parameters erase to their first bound. The compiler inserts casts at call sites and may generate bridge methods so overridden generic methods still dispatch correctly. That means List<String> and List<Integer> share the same runtime class, generic overloads can clash after erasure, generic arrays cannot be created directly, and instanceof must use a reifiable type such as List<?>. In production I avoid raw types and unchecked casts, use Class<T> or a Type token only when runtime inspection is needed, and validate all external data at the boundary."

## 10. Senior follow-up questions

1. Why is List<Integer> not a subtype of List<Number>?
2. Explain PECS with a method that copies from a source collection to a destination collection.
3. What is wildcard capture and when would you use a private helper?
4. How does type erasure affect overload resolution and bridge methods?
5. Why can generic arrays not be created directly?
6. What is heap pollution and how can raw types or varargs cause it?
7. When is @SafeVarargs appropriate and what must the implementation guarantee?
8. How do Jackson and Spring resolve generic types when Java erasure removes them from ordinary object instances?

## 11. Completion checklist

- [ ] Explain invariance, upper bounds and generic methods.
- [ ] Apply PECS correctly to producer and consumer APIs.
- [ ] Explain type erasure, bridge methods and overload name clashes.
- [ ] Explain reifiable types, generic arrays and runtime type tokens.
- [ ] Identify raw-type heap pollution and unsafe generic varargs.
- [ ] Complete the BatchResult lab and all JUnit tests.
- [ ] Explain why generics do not replace runtime validation at external boundaries.
