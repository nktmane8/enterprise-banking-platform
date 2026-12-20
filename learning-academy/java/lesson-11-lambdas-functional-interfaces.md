# Java 17 Lesson 11 — Lambdas and Functional Interfaces

> **Curriculum order:** 7 — Lambdas, functional interfaces and method references  
> **Status:** Authored — executable lab added; review and CI pending  
> **Lab:** `java-learning-labs`, package `com.enterprisebanking.learning.functional`  
> **Data:** Synthetic transfer commands and policy decisions only

## What you will be able to do

After this lesson, you should be able to explain why Java introduced lambdas, identify a functional interface, read and write lambda expressions, choose standard functional interfaces, compose predicates and functions, understand variable capture, and decide when a lambda improves an API rather than hiding important control flow.

You will implement a small in-memory transfer policy evaluator. It demonstrates reusable business rules; it does not authorize balances, persist transfers, or execute payments.

## 1. Start with the problem: behaviour as a parameter

Imagine a batch contains many transfer commands. One caller wants to approve only commands below a configured limit. Another wants to apply an additional reference rule. A third wants to map an eligible command into a decision.

Without passing behaviour, a processor tends to grow methods such as `processBelowLimit`, `processCorporateTransfers` and `processManualTransfers`. Those methods duplicate iteration and make every new rule a change to the processor.

Java lets a caller pass behaviour as a value. Before lambdas, an anonymous class could implement a one-method interface:

~~~java
Predicate<TransferCommand> underLimit = new Predicate<>() {
    @Override
    public boolean test(TransferCommand command) {
        return command.amount().compareTo(limit) <= 0;
    }
};
~~~

A lambda expresses the same behaviour more concisely:

~~~java
Predicate<TransferCommand> underLimit =
        command -> command.amount().compareTo(limit) <= 0;
~~~

The processor depends on the contract `Predicate<TransferCommand>`, not on the caller's concrete rule. This is useful when behaviour varies but the surrounding algorithm remains stable.

## 2. What makes an interface functional?

A functional interface has exactly one abstract method that must be implemented. It can still contain default methods, static methods and methods matching public methods on `Object`. The `@FunctionalInterface` annotation is optional, but recommended for custom interfaces because the compiler rejects accidental additions of another abstract method.

~~~java
@FunctionalInterface
public interface TransferEligibility {
    boolean isEligible(TransferCommand command);

    default TransferEligibility and(TransferEligibility other) {
        return command -> isEligible(command) && other.isEligible(command);
    }
}
~~~

The compiler uses the target type to determine the lambda's parameter and return types. This is called *target typing*. A lambda is not a standalone function declaration that can be assigned to any compatible variable; it is converted to a specific functional-interface type based on its context.

A lambda must match the abstract method's parameter types, return type and checked-exception contract. A void-compatible lambda can be used for a void-returning functional method; a value-returning lambda must produce a compatible result.

## 3. Standard functional interfaces you should recognize

The JDK provides common contracts in `java.util.function`.

| Interface | Abstract method | Meaning | Typical use |
|---|---|---|---|
| `Predicate<T>` | `boolean test(T)` | Test a condition | Eligibility, validation, filtering |
| `Function<T,R>` | `R apply(T)` | Transform a value | DTO mapping, normalization |
| `Consumer<T>` | `void accept(T)` | Perform an action | Logging, notification handoff |
| `Supplier<T>` | `T get()` | Produce a value | Lazy creation, factories |
| `UnaryOperator<T>` | `T apply(T)` | Transform T into T | Normalization |
| `BinaryOperator<T>` | `T apply(T,T)` | Combine two T values | Reduction, merge |
| `BiFunction<T,U,R>` | `R apply(T,U)` | Combine two inputs | Mapping with context |
| `BiPredicate<T,U>` | `boolean test(T,U)` | Test two inputs | Compare an entity with context |
| `Runnable` | `void run()` | Execute without input/result | Task submitted to an executor |
| `Callable<V>` | `V call()` | Execute and return a result; may throw checked exceptions | Task submitted to an executor |

For primitive-heavy code, inspect specializations such as `IntPredicate`, `IntFunction<R>`, `ToLongFunction<T>` and `LongUnaryOperator`. They can avoid boxing and unboxing in hot paths. Do not choose them automatically; measure the workload and keep the API understandable.

## 4. Lambda syntax and method references

A lambda has parameters, an arrow and a body:

~~~java
// No parameters
Runnable refresh = () -> refreshCache();

// One inferred parameter
Predicate<String> nonBlank = value -> !value.isBlank();

// Multiple parameters
Comparator<TransferCommand> byAmount =
        (left, right) -> left.amount().compareTo(right.amount());

// Block body with an explicit return
Function<String, String> normalize = value -> {
    String trimmed = value.trim();
    return trimmed.toUpperCase(java.util.Locale.ROOT);
};
~~~

When the compiler can infer a single parameter type, parentheses and the type can be omitted. Use explicit types when they improve readability or resolve ambiguity.

A method reference is shorthand for a lambda that delegates to an existing method. The four common forms are:

~~~java
// Static method
Function<String, BigDecimal> parse = new BigDecimal()::new; // Do not use: constructor references are shown below.

// Constructor
Function<String, BigDecimal> amountFactory = BigDecimal::new;

// Bound instance method
Consumer<String> printer = System.out::println;

// Unbound instance method
Function<String, String> trimmed = String::trim;
~~~

A static method reference uses `TypeName::staticMethod`, for example `Integer::parseInt`. A constructor reference uses `TypeName::new`. The first example above is intentionally invalid as a method-reference form; use the valid examples below:

~~~java
Function<String, Integer> parser = Integer::parseInt;
Function<String, BigDecimal> amountFactory = BigDecimal::new;
Consumer<String> printer = System.out::println;
Function<String, String> trimmed = String::trim;
~~~

Use a method reference when it makes the intent clearer. A lambda is preferable when it needs adaptation, additional validation, multiple operations or meaningful naming.

## 5. Composition: build policies from smaller rules

Functional interfaces expose composition methods:

- `Predicate.and`, `or` and `negate` combine boolean conditions. `and` and `or` short-circuit.
- `Function.compose` runs the supplied function first; `andThen` runs the current function first.
- `Consumer.andThen` runs consumers in sequence. If the first throws, the second is not invoked.

~~~java
Predicate<TransferCommand> underLimit =
        command -> command.amount().compareTo(limit) <= 0;
Predicate<TransferCommand> knownChannel =
        command -> allowedChannels.contains(command.channel());

Predicate<TransferCommand> eligible = underLimit.and(knownChannel);
~~~

Composition makes policy reuse possible, but it is not a substitute for naming a complex business rule. If the chain becomes difficult to review, extract a named method or policy class and test it independently.

## 6. Variable capture and effectively final variables

A lambda can access local variables from its enclosing scope only when those variables are final or effectively final. *Effectively final* means the variable is assigned once and is not reassigned.

~~~java
BigDecimal limit = new BigDecimal("5000.00");
Predicate<TransferCommand> underLimit =
        command -> command.amount().compareTo(limit) <= 0;
~~~

The lambda captures the local variable's value/reference, not a mutable local-variable slot that can be reassigned later. If the captured object itself is mutable, its state can still change. That does not make the object thread-safe.

Avoid using mutable shared state inside lambdas, especially when the same behaviour may later run concurrently or in a parallel stream. Prefer immutable configuration and explicit state ownership.

## 7. How the JVM implements lambdas

A lambda is not specified to be implemented as an anonymous inner class. In modern Java compilers, lambda expressions are commonly represented using an `invokedynamic` call site and a runtime linkage mechanism associated with `LambdaMetafactory`. The JVM can link the call site to an implementation method and create or reuse an instance as appropriate.

Important consequences:

- Do not depend on lambda object identity; two evaluations are not required to return the same object.
- Do not synchronize on a lambda instance.
- Do not assume a lambda always allocates a new object or is always allocation-free. Runtime optimization is an implementation concern.
- Capturing lambdas may need to carry captured values; non-capturing lambdas may be optimized differently.
- The functional interface remains the source-level contract. The exact generated form is not a portable application guarantee.

Use `javap -c -v` to inspect compiled bytecode and observe `invokedynamic` entries. Treat the output as a learning aid, not as a contract to code against.

## 8. Checked exceptions, side effects and API design

The standard `Function`, `Predicate` and `Consumer` contracts do not declare checked exceptions. If a lambda calls an API that throws a checked exception, handle or translate it inside the lambda, or define a custom functional interface with an appropriate `throws` clause. Do not create a generic "sneaky throw" utility merely to bypass the type system.

Prefer functions and predicates that are deterministic and side-effect-light. Side effects make composition harder to reason about, retries harder to make safe and parallel execution more dangerous. If an action must occur, make the side-effect boundary explicit and handle failures there.

Do not turn every one-line operation into a lambda. A named method is often better when it communicates domain meaning, has non-trivial control flow, needs independent tests, or is reused. Keep validation and security checks visible; a compact lambda must not hide an important authorization decision.

## 9. Executable lab: compose a synthetic transfer policy

The lab implements `TransferBatchProcessor.evaluate` with three responsibilities:

1. Take a stable snapshot of the input commands and reject null collection elements at the boundary.
2. Apply a caller-supplied `Predicate<? super TransferCommand>`.
3. For eligible commands, invoke a `Function<? super TransferCommand, ? extends TransferDecision>`; otherwise create a policy-rejection decision.

The processor preserves encounter order, validates the mapper's result against the command reference and returns an immutable list. Predicate and mapper failures propagate to the caller. Because results are built locally and returned only on success, a thrown exception does not expose a partially completed result.

Source files:

- `java-learning-labs/src/main/java/com/enterprisebanking/learning/functional/TransferCommand.java`
- `java-learning-labs/src/main/java/com/enterprisebanking/learning/functional/TransferDecision.java`
- `java-learning-labs/src/main/java/com/enterprisebanking/learning/functional/TransferBatchProcessor.java`
- `java-learning-labs/src/test/java/com/enterprisebanking/learning/functional/TransferBatchProcessorTest.java`

Run the focused test and complete lab:

~~~bash
mvn -f java-learning-labs/pom.xml -Dtest=TransferBatchProcessorTest test
mvn -f java-learning-labs/pom.xml clean verify
~~~

## 10. Correctness, complexity and failure cases

For `n` commands, assuming each predicate and mapper invocation is O(1):

- Time: O(n), because each command is evaluated once and each eligible command is mapped once.
- Additional space: O(n), for the defensive input snapshot and result list.
- The actual cost of a predicate or mapper is workload-specific; if either performs I/O or database calls, that cost dominates and the function is no longer a cheap in-memory policy.
- The method is not thread-safe against callers mutating the source collection concurrently during the snapshot operation. Callers must provide a collection with safe iteration semantics.
- A predicate or mapper may have side effects. The processor cannot roll them back if a later item fails; keep supplied functions pure or make side effects idempotent and explicit.
- A thrown predicate/mapper exception aborts evaluation and propagates. No partial result is returned, but external side effects already performed remain.
- A mapper returning null, a rejected decision or a decision for another reference violates the contract and is rejected immediately.
- Empty input returns an empty immutable list; null input, null elements and null callbacks are rejected.

## 11. Production scenarios and trade-offs

| Situation | Better design |
|---|---|
| Several simple eligibility checks | Compose small predicates with `and` / `or` |
| A complex regulatory or risk rule | Use a named policy class with explicit dependencies, versioning and tests |
| Mapping one object to another | Use `Function` or a named mapper |
| An operation can fail with checked I/O errors | Use a custom throwing functional interface or handle the exception at a clear boundary |
| A hot numeric loop | Consider primitive specializations after profiling |
| Side-effecting notification or persistence | Keep the effect explicit; define retry, idempotency and failure semantics |
| A long chain of opaque lambdas | Extract named methods and log safe decision metadata |

The lab is not a production authorization engine. Real payment authorization needs authoritative balance checks, transaction isolation/concurrency controls, idempotency, auditability, policy versioning, security review and operational controls. A predicate alone cannot provide those guarantees.

## 12. Senior interview answer

**Question: What are lambda expressions and functional interfaces in Java, and how do you use them in enterprise applications?**

A lambda is a concise way to provide an implementation of a functional interface, which is an interface with one abstract method. The compiler uses the target functional-interface type to infer the lambda's parameter and return types. In enterprise code I commonly use `Predicate` for rules, `Function` for transformations, `Consumer` for explicit actions and `Supplier` for deferred creation. These contracts let an algorithm remain stable while callers supply different behaviour. For example, a batch processor can accept an eligibility predicate and a mapping function instead of growing a separate method for every policy variation. The JDK supports composition through methods such as `Predicate.and`, `Function.compose` and `Function.andThen`. Local variables captured by a lambda must be final or effectively final. At runtime, modern Java commonly links lambdas through `invokedynamic`; I do not rely on lambda identity or allocation details because those are not language guarantees. I keep lambdas small and side-effect-light, extract complex rules into named components, and define exception, retry and concurrency semantics at the boundary. In payment systems, lambdas improve policy composition, but they do not replace transactional authorization, idempotency, audit or persistence guarantees.

### Senior follow-up questions

1. **Can a functional interface contain default and static methods?** Yes. It must have one abstract method; default and static methods do not add another abstract obligation.
2. **What is target typing?** The compiler determines the lambda's functional-interface contract from the assignment, method argument or return context.
3. **What does effectively final mean?** A captured local variable is assigned once and is not reassigned after initialization.
4. **How do `compose` and `andThen` differ?** For `f` and `g`, `f.compose(g)` computes `f(g(x))`; `f.andThen(g)` computes `g(f(x))`.
5. **Are lambdas anonymous inner classes?** Not as a language guarantee. Modern Java commonly uses `invokedynamic` linkage; code must depend on the functional interface, not a presumed generated class.
6. **Can a lambda throw a checked exception?** Only if the target functional method declares it. Standard `Function` and `Predicate` do not; handle the exception or define a purpose-built interface.
7. **Are lambdas thread-safe?** A lambda object is not automatically a thread-safety guarantee. Captured mutable state and invoked side effects determine the concurrency risk.
8. **When would you prefer a strategy class over a lambda?** When behaviour has meaningful identity, dependencies, configuration, lifecycle, observability or enough complexity to deserve a named abstraction.

## 13. Exercises and completion criteria

1. Add a second independent policy predicate and compose it with the amount limit.
2. Add a custom `TransferEligibility` functional interface and compare its readability with `Predicate`.
3. Write a method-reference version of the approval mapper.
4. Add a test proving `Predicate.and` short-circuits the second predicate when the first is false.
5. Inspect the compiled class with `javap -c -v` and identify the lambda's `invokedynamic` call site.
6. Explain why side effects in a mapper cannot be rolled back when a later mapper invocation fails.

Completion requires all lab tests to pass on Java 17, an explanation of target typing and effectively-final capture, correct use of at least three standard functional interfaces, and a clear distinction between in-memory policy composition and real payment authorization.
