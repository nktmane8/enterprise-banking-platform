# Java Core, OOP and Language Features — Interview Questions and Model Answers

This guide develops the Java language and object-model questions into interview-ready explanations. Code uses Java 17 unless a different release is stated. Examples use synthetic data.

## What are the four pillars of object-oriented programming?

Encapsulation groups state and behaviour behind a controlled API so callers cannot freely violate an object's invariants. Abstraction exposes the essential contract while hiding implementation details. Inheritance allows a subtype to reuse or specialize behaviour from a base type, but it should preserve the base type's contract. Polymorphism lets callers work through a common type while the runtime selects the implementation appropriate to the actual object.

For example, a payment workflow can depend on a PaymentMethod interface (abstraction), hold card details behind validated methods (encapsulation), provide different implementations for card and bank transfer (polymorphism), and use inheritance only where a genuine substitutable relationship exists. Composition is often preferable to inheritance when behaviour is assembled from independent collaborators.

**Further question: Is inheritance required to achieve polymorphism?**

No. Interface implementations and delegation also provide polymorphic behaviour. A caller can depend on an interface and receive different implementations without using a shared concrete superclass.

**Further question: How does encapsulation protect a business invariant?**

Keep mutable fields private and expose operations that validate state transitions. For example, an account should not expose a public balance setter; a debit operation should enforce sufficient funds atomically at the authoritative persistence boundary.

## Abstract class versus interface

**Model answer**

An interface defines a capability or contract that unrelated types can implement, while an abstract class is a partially implemented base type that can own instance state, constructors and protected implementation. A class can implement multiple interfaces but extend only one class.

At runtime, both participate in dynamic dispatch: an invocation of an overridable instance method is resolved against the receiver's actual class. An interface does not mean “100% abstraction”: since Java 8 it can contain default and static methods, and since Java 9 it can contain private helper methods. Interface fields are implicitly `public static final`; they are constants, not per-instance state.

Use an interface when callers need a stable abstraction with multiple implementations. Use an abstract class when subclasses must share state or a protected invariant. Avoid creating an abstract base class solely to reuse a few utility methods; composition is often less coupled.

```java
interface FeePolicy {
    BigDecimal feeFor(BigDecimal amount);
}

abstract class ValidatedFeePolicy implements FeePolicy {
    protected ValidatedFeePolicy() { /* establish shared invariant */ }

    protected final void requirePositive(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("amount must be positive");
        }
    }
}

final class StandardFeePolicy extends ValidatedFeePolicy {
    @Override
    public BigDecimal feeFor(BigDecimal amount) {
        requirePositive(amount);
        return amount.multiply(new BigDecimal("0.002"));
    }
}
```

**Trade-offs and pitfalls**

- Interface default-method conflicts must be resolved when unrelated interfaces provide the same default signature; a class method takes precedence, and an explicit override can select an interface implementation with `InterfaceName.super.method()`.
- Adding an abstract method to a widely implemented interface can break implementors; a carefully designed default method can preserve source compatibility, but its semantics still need review.
- Inheritance exposes a stronger coupling between base and derived types. Prefer composition when behaviour varies independently.

**Further question: How do default-method conflicts resolve?** A class implementation wins over interface defaults; otherwise, the most-specific interface wins. If two unrelated interfaces provide the same default, the class must override and can explicitly invoke one with InterfaceName.super.method().

**Further question: Why are interface fields constants?** Interface fields are implicitly public, static and final, so they represent shared constants rather than per-instance state. Put mutable state in an implementing object or a dedicated service.

**Further question: When do sealed interfaces improve a domain model?** Use them when the set of direct variants is intentionally controlled, such as a closed result hierarchy. This enables exhaustive reasoning while retaining explicit extension points through permitted non-sealed types.


**Further question: When does inheritance violate substitutability, and how can composition improve the design?**

Inheritance violates substitutability when a subtype strengthens preconditions, weakens postconditions or breaks invariants expected by callers. Composition lets a type delegate to collaborators without claiming it is a valid subtype, reducing coupling and making behaviour easier to replace and test.


## Can an abstract class have a constructor?

**Model answer**

Yes. An abstract class cannot be instantiated directly, but its constructor executes as part of constructing a concrete subclass. The constructor chain runs from the superclass portion toward the subclass portion. The superclass constructor establishes the state that its own methods and invariants rely on.

```java
abstract class Account {
    private final String accountId;

    protected Account(String accountId) {
        this.accountId = Objects.requireNonNull(accountId);
        if (accountId.isBlank()) throw new IllegalArgumentException("blank id");
    }

    public final String accountId() { return accountId; }
}

final class SavingsAccount extends Account {
    SavingsAccount(String id) { super(id); }
}
```

The important hazard is calling an overridable method from a constructor. Dynamic dispatch still applies, so a subclass override can execute before the subclass fields/initializers have completed. That can observe default values or violate invariants. Keep constructors focused on initialization and validation; use factories or an explicit initialization method when polymorphic work is required.

**Further question: In what order do instance field initializers and constructors run?** The superclass construction chain runs first; for each class, instance field initializers and instance initializer blocks execute in textual order before that class's constructor body. The complete order follows superclass to subclass.

**Further question: Why should constructors avoid publishing this to another thread?** Another thread may observe the object before construction has completed, including default or partially initialized fields. Finish construction before publishing through a safely synchronized or otherwise happens-before mechanism.

## Why do Java interfaces have default and static methods?

**Model answer**

Default methods support interface evolution: an interface can add behaviour with a default implementation so existing implementors do not necessarily need an immediate source change. A default method is an instance method and participates in inheritance/dispatch. Static interface methods are utility or factory operations associated with the interface itself and are called using the interface name; they are not inherited as instance methods by implementing classes. Private interface methods (Java 9+) allow default/static methods to share implementation without exposing helpers as API.

When two unrelated interfaces provide the same default method, the implementing class must resolve the conflict. A concrete class implementation wins over an interface default; a more-specific subinterface wins over its parent interface. Otherwise, explicitly override and choose the desired implementation.

Do not use default methods as a substitute for domain-service design. They are best for behaviour that is genuinely part of the abstraction and can be implemented correctly for every implementor.

**Further question: What is the default-method resolution order?** A concrete class method takes precedence; among interface defaults, the most-specific subinterface takes precedence; unrelated conflicting defaults require an explicit override.

**Further question: Can a static interface method be called through an implementing class?** No. It is not inherited as an instance method; invoke it through the interface that declares it.


**Further question: How do you evolve a public interface without breaking implementors?**

Prefer additive default methods only when a correct default exists for every implementation. Avoid adding abstract methods casually, preserve existing method semantics, document nullability and threading contracts, and use capability subinterfaces or adapters when implementations cannot share a safe default.


## Factory versus Strategy pattern

**Model answer**

Strategy encapsulates a family of interchangeable algorithms behind a common contract. Factory centralizes the decision or construction of which implementation to use. They solve different problems and are often used together: a registry/factory selects a strategy, and the strategy performs the behaviour.

```java
interface FeeStrategy {
    String channel();
    BigDecimal calculate(BigDecimal amount);
}

final class UpiFeeStrategy implements FeeStrategy {
    public String channel() { return "UPI"; }
    public BigDecimal calculate(BigDecimal amount) {
        return BigDecimal.ZERO;
    }
}

final class CardFeeStrategy implements FeeStrategy {
    public String channel() { return "CARD"; }
    public BigDecimal calculate(BigDecimal amount) {
        return amount.multiply(new BigDecimal("0.01"));
    }
}

final class FeeStrategyRegistry {
    private final Map<String, FeeStrategy> strategies;

    FeeStrategyRegistry(List<FeeStrategy> strategies) {
        this.strategies = strategies.stream().collect(
            Collectors.toUnmodifiableMap(
                s -> s.channel().toUpperCase(Locale.ROOT), Function.identity()));
    }

    FeeStrategy forChannel(String channel) {
        FeeStrategy strategy = strategies.get(channel.toUpperCase(Locale.ROOT));
        if (strategy == null) throw new IllegalArgumentException("Unsupported channel");
        return strategy;
    }
}
```

**Correctness and production considerations**

- Validate duplicate strategy keys at startup rather than silently choosing one.
- Avoid a large switch statement spread across callers; centralize selection.
- If strategies depend on request-specific state, pass that state as method arguments rather than storing mutable request data in singleton strategy beans.
- Keep monetary calculations in `BigDecimal` with an explicit scale/rounding policy; never use binary floating point for money.

**Trade-offs:** For two trivial branches, a conditional may be clearer. Strategy becomes valuable when algorithms vary independently, need testing in isolation, or are extended by modules.

**Further question: How would Spring inject all strategy implementations?** Inject a List or Map of strategy beans and build an immutable registry keyed by a stable strategy identifier. Validate duplicate keys at startup.

**Further question: How would tenant-specific strategy configuration and fallback work?** Resolve a validated tenant policy at the application boundary, select only an allow-listed strategy, and define an explicit safe default or reject unsupported configuration. Do not let request data instantiate arbitrary classes.

## How do you design an immutable class containing Date or List?

**Model answer**

An immutable object cannot have its observable state changed after construction. The class must control both references and the mutability of referenced objects. `final` fields alone are not sufficient: a final reference can still point to a mutable Date, List or array.

Use a final class (or carefully designed sealed hierarchy), private final fields, constructor validation, defensive copies on input and output, and no mutators. Prefer immutable types such as `Instant`, `LocalDate`, `BigDecimal` and immutable collection snapshots.

```java
public final class TransferSnapshot {
    private final String reference;
    private final Instant createdAt;
    private final List<String> tags;

    public TransferSnapshot(String reference, Instant createdAt, List<String> tags) {
        this.reference = Objects.requireNonNull(reference);
        this.createdAt = Objects.requireNonNull(createdAt);
        this.tags = List.copyOf(Objects.requireNonNull(tags));
    }

    public String reference() { return reference; }
    public Instant createdAt() { return createdAt; }
    public List<String> tags() { return tags; }
}
```

`List.copyOf` creates an unmodifiable snapshot and rejects null elements; it is shallow, so mutable elements inside the list would still need copying or replacement with immutable value types. For legacy `Date`, copy in the constructor and return a new `Date(date.getTime())` from the getter.

Immutability simplifies sharing across threads, caching and reasoning about equality. It does not automatically make an object graph deeply immutable, nor does it make external side effects transactional.

**Further question: Are records immutable?** Their component fields are final, but referenced objects may be mutable. A record containing a mutable list is only shallowly immutable; copy or replace mutable components when deep immutability is required.

**Further question: How does immutability help concurrency?** Stable state removes races over mutation and makes sharing easier. Final-field semantics help initialization safety, but the object must still be constructed correctly and safely published.


**Further question: How would you design a value object that is safe as a cache key and across threads?**

Use immutable components, validate constructor inputs, make defensive copies of mutable inputs, and implement equality/hash code from stable value state. Avoid exposing mutable references. This makes the key stable in hash-based caches and reduces synchronization needs when shared across threads.


## Why use char[] instead of String for passwords?

**Model answer**

A Java String is immutable, so application code cannot overwrite its character contents. A mutable `char[]` can be cleared after use, which may reduce the time a plaintext secret remains reachable in that particular buffer.

```java
char[] password = obtainPassword();
try {
    authenticate(password);
} finally {
    Arrays.fill(password, '\\0');
}
```

This is risk reduction, not a guarantee of secure erasure. Copies may exist in framework buffers, encoders, native code, heap dumps or temporary objects; the garbage collector does not promise immediate memory clearing. Avoid converting the array to a String, logging it, or retaining it. Prefer APIs that accept `char[]` or dedicated secret/credential abstractions, and use TLS and a proper password hashing/KDF strategy on the server side. Passwords should never be stored using reversible encryption or plain hashing.

**Further question: Why can a String not be cleared through supported APIs?** String is immutable and exposes no supported operation to overwrite its backing storage. A char array can be overwritten, though copies may still exist elsewhere.

**Further question: Where else can secrets leak?** Logs, exception messages, tracing attributes, serialization buffers, crash dumps, heap dumps and diagnostic tooling can retain copies. Redact at boundaries and tightly control diagnostic artifacts.


**Further question: How would you prevent sensitive values leaking through logs, exceptions, heap dumps and toString()?**

Never log credential objects or raw request bodies. Redact fields at serialization and logging boundaries, keep exception messages free of secrets, restrict and encrypt diagnostic dumps, limit access and retention, and use secret-aware types whose toString() is redacted. Clearing a char array is only one partial mitigation.


## Explain records and sealed classes in Java 17

**Model answer**

A record is a restricted class form for transparent data carriers. The compiler derives component fields, accessors, canonical construction, `equals`, `hashCode` and `toString`. Record component fields are final, but immutability is shallow: a record containing a mutable list can still expose changing contents. Use compact/canonical constructors to validate and defensively copy components.

A sealed class or interface restricts which types may directly extend or implement it. Every permitted direct subtype must declare one of `final`, `sealed` or `non-sealed`. The permitted types must satisfy Java's module/package constraints. Sealing makes a hierarchy intentionally closed or selectively extensible; it is useful for domain variants and exhaustive reasoning.

```java
sealed interface PaymentResult permits Accepted, Rejected {}

record Accepted(String reference) implements PaymentResult {}
record Rejected(String reason) implements PaymentResult {}
```

A record is implicitly final unless declared otherwise through the permitted record rules; it cannot extend an arbitrary class, though it can implement interfaces. Records are not a replacement for every entity: persistence entities often need identity, lifecycle and proxy behaviour that differ from value carriers.

**Version note:** Records and sealed classes are final features in Java 17. Pattern matching for `instanceof` is also final in Java 16 and available in Java 17. Do not describe preview features from later releases as stable Java 17 APIs.

**Further question: How do records differ from Lombok @Data?** Records are a language feature with a fixed data-carrier model, final component fields and generated canonical members. Lombok generates methods on an ordinary class and may generate setters or equality semantics that are inappropriate for an entity.

**Further question: Why can ORM entities be a poor fit for records?** ORM entities often require mutable lifecycle state, identity semantics, proxying and a no-argument construction strategy. Records are better suited to immutable projections and value objects.

**Further question: How can sealed types support exhaustive switch logic?** A compiler can reason about the permitted subtype set, allowing exhaustive handling of known variants. Adding a permitted subtype then prompts callers to reconsider their handling.


**Further question: How would you model a closed set of payment outcomes using sealed types and records?**

Define a sealed interface such as PaymentOutcome permitting immutable record variants like Accepted(reference), Rejected(reason) and Pending(reference). Validate each record's components and use exhaustive handling of the permitted variants. Keep mutable workflow state outside the value result.


## What is the difference between overloading and overriding?

**Model answer**

Overloading uses the same method name with different parameter lists. The compiler chooses the overload using compile-time types and overload-resolution rules. Return type alone cannot distinguish overloads.

Overriding replaces an inherited instance method implementation with a compatible implementation in a subtype. At runtime, dynamic dispatch selects the implementation based on the receiver's actual class. Static methods are hidden rather than overridden; private methods are not inherited for overriding; constructors cannot be overridden.

```java
class Notifier {
    void send(Object value) { }
    void send(String value) { } // overload
}
class EmailNotifier extends Notifier {
    @Override void send(Object value) { } // override
}
```

Overriding cannot reduce visibility or widen checked exceptions beyond the parent declaration. Covariant return types are allowed. Be careful with overloads involving `null`, boxing, varargs and generics: the call may be ambiguous or resolve to a less obvious overload.

**Further question: Why is static method hiding different from dynamic dispatch?** Static method selection is based on the compile-time type used to qualify the call; overridden instance methods are dispatched using the receiver's runtime class.

**Further question: What are bridge methods?** The compiler may generate synthetic bridge methods to preserve polymorphism after type erasure or covariant-return overrides. They adapt erased signatures so calls through a parent-typed reference reach the correct implementation.

## Explain equals() and hashCode() contract

**Model answer**

`equals` defines logical equality; `hashCode` provides a hash bucket hint for hash-based collections. If two objects are equal, they must have the same hash code. The reverse is not required: collisions are valid. `equals` must be reflexive, symmetric, transitive, consistent while equality-relevant state is unchanged, and false for null.

HashMap first uses the hash to locate a bucket and then uses identity/equality checks to identify a matching key. If a key's equality/hash fields mutate after insertion, lookup can search a different bucket and fail to find the stored entry. Therefore, use immutable key state.

```java
record AccountKey(String tenantId, String accountNumber) {}
Map<AccountKey, BigDecimal> balances = new HashMap<>();
```

Records generate value-based equality for their components, which is often appropriate for keys. For mutable entities, choose equality semantics deliberately—database identity, natural key or object identity—and avoid changing hash-relevant fields while the object is a map/set key.

**Further question: Why can HashMap hold two keys with the same hash?** A hash only selects a bucket; equals() distinguishes keys within that bucket. Unequal keys with colliding hashes are valid.

**Further question: What happens if equals() is overridden without hashCode()?** Equal objects may have different hashes, violating the contract and causing hash-based lookup failures. Override both consistently.

**Further question: Why are mutable JPA entities risky in a Set?** If equality or hash fields change after insertion, contains/remove may fail. Choose stable identity semantics and avoid mutable hash-relevant fields.


**Further question: What risks arise when mutable objects are used as HashMap keys or HashSet members?**

Changing fields used by equality or hashing after insertion can make lookup, contains and remove fail because the object is stored according to its earlier hash. Use immutable key/value objects or stable identity fields, and do not mutate hash-relevant state while the object is in a hash-based collection.


## Is Java pass-by-value or pass-by-reference?

**Model answer**

Java is always pass-by-value. For primitives, the copied value is the primitive value. For objects, the copied value is the reference. A method can use that copied reference to mutate the referenced object, but reassigning the parameter does not reassign the caller's variable.

```java
static void update(List<String> items) {
    items.add("processed");       // mutates the shared object
    items = new ArrayList<>();    // only reassigns the local copy
}
```

This distinction matters when designing APIs: mutation can be visible to callers even though the reference itself is passed by value. Prefer clear ownership, immutable inputs/outputs, or return a new value when mutation would be surprising.

**Further question: Can a method swap two caller variables?** No. Java passes the reference value by value, so reassigning local parameters cannot change the caller's variables.

**Further question: Can a method mutate an object passed to it?** Yes. The copied reference points to the same object, so mutations to that object are visible to the caller unless the object is immutable or otherwise isolated.

## String immutability, String pool and concatenation

**Model answer**

String is immutable: operations that appear to modify it create or return another String. Immutability enables safe sharing, stable hash codes, use as map keys, and string-pool reuse. String literals and compile-time constant expressions are interned; runtime-created strings are not necessarily pooled unless `intern()` is used. The pool is managed by the JVM and should not be treated as an application cache with unlimited capacity.

For repeated concatenation in a loop, use `StringBuilder` to avoid creating many intermediate strings. The compiler may optimize simple concatenation expressions using `invokedynamic`-based concatenation strategies in modern JDKs, but this does not make repeated loop concatenation the preferred pattern.

```java
StringBuilder builder = new StringBuilder();
for (String part : parts) builder.append(part);
String result = builder.toString();
```

Do not use `==` for content equality; it compares references. Use `equals` or appropriate null-safe comparison. Be mindful of Unicode: Java String indexes UTF-16 code units, not necessarily user-perceived characters. A supplementary Unicode code point occupies a surrogate pair; grapheme clusters can contain multiple code points.

**Further question: What does intern() return?** It returns the canonical pooled String for equal contents, adding the string to the pool when required by the runtime's implementation contract.

**Further question: Why can substring memory behaviour differ by JDK version?** Older JDK implementations could share the original character storage, retaining a large backing array; modern implementations copy the relevant content. Avoid relying on undocumented implementation details.

**Further question: How do code points differ from char indexes?** A char is a UTF-16 code unit. A Unicode code point may require one or two chars, and a grapheme perceived as one character may contain multiple code points.



## What is the difference between stack and heap memory?

The JVM stack stores per-thread frames for method invocations, including local variables, operand stacks and return information. Each thread has its own stack, so local primitive values and references are not automatically shared between threads. Objects referenced by those local variables are generally allocated in the heap, which is shared by threads and managed by the garbage collector. The JIT may optimize allocations through escape analysis, so source-level object creation does not guarantee a physical heap allocation.

A StackOverflowError commonly indicates excessive call depth or large stack-frame use. OutOfMemoryError: Java heap space indicates heap allocation could not be satisfied, while native-memory exhaustion can occur outside the Java heap. Diagnose using heap dumps, GC logs, thread dumps and native-memory metrics rather than assuming every memory problem is a heap leak.

**Further question: Are local variables always stored on the stack?**

That is a useful conceptual model, not a strict physical guarantee. The JVM/JIT may keep values in registers, eliminate objects or optimize storage while preserving observable Java semantics. References in a stack frame can point to heap objects.

**Further question: Can two threads access the same heap object?**

Yes. The heap is shared, and references can be published between threads. Shared mutable state requires a correct synchronization/visibility strategy; merely placing an object on the heap does not make it thread-safe.

## What are the JVM, JRE and JDK?

The JVM is the runtime engine that loads and executes Java bytecode, manages memory and performs runtime services such as garbage collection and JIT compilation. The JRE is the conceptual runtime distribution: the JVM plus the libraries and supporting files needed to run applications. The JDK includes the runtime plus development tools such as the compiler, debugger and packaging utilities. Modern JDK distributions commonly provide the runtime directly rather than a separately installed JRE.

A developer compiles source with javac into class files; the JVM loads and verifies those classes, links them and executes bytecode, interpreting or compiling hot code to native machine code. The JVM specification allows different implementations, so do not assume every JVM uses the same garbage collector or JIT strategy.

**Further question: Can bytecode compiled on one operating system run on another?**

Usually, if the target has a compatible JVM and the program uses portable Java APIs. Native libraries, filesystem assumptions, environment configuration and platform-specific behaviour can still make an application non-portable.

**Further question: Is the JVM the same thing as HotSpot?**

No. The JVM is a specification; HotSpot is one JVM implementation. Other implementations can satisfy the same specification with different runtime strategies.

## Checked versus unchecked exceptions and exception design

**Model answer**

Checked exceptions are subclasses of `Exception` excluding `RuntimeException`; callers must catch or declare them. Unchecked exceptions are `RuntimeException` subclasses and do not impose compile-time handling. The choice should communicate recovery responsibility, not merely personal preference.

Use checked exceptions when a caller can reasonably recover and the API wants to make that obligation explicit. Use unchecked exceptions for violated preconditions, programming errors and failures that are normally handled at a higher application boundary. Preserve the cause when translating exceptions, avoid catching and ignoring, and do not expose internal database/stack details through an HTTP response.

In Spring REST applications, translate known domain/application failures into stable error responses at a boundary such as `@RestControllerAdvice`. Keep error codes and messages safe for clients; log diagnostic context once at the appropriate layer and avoid duplicate stack traces at every layer.

**Further question: When would you wrap a checked exception?** Wrap it when translating a lower-level failure into a meaningful abstraction at a boundary, while preserving the original cause.

**Further question: How do you preserve the cause?** Pass the caught exception to the cause parameter of the new exception and retain safe context without leaking secrets.

**Further question: Why should retries depend on failure semantics?** Some failures are permanent business rejections; others are transient or have unknown outcomes. Retry only when the operation is safe to repeat, usually through idempotency and bounded backoff.

## Generics, type erasure and PECS

**Model answer**

Java generics provide compile-time type safety and are implemented primarily through type erasure. The compiler checks generic types, inserts casts where required and emits bridge methods when needed to preserve polymorphism. At runtime, most parameterized types such as `List<String>` and `List<Integer>` share the same raw class `List`; generic type arguments are not generally available for ordinary runtime type checks.

Use `? extends T` when a structure produces T values (you can safely read T, but cannot add arbitrary T values), and `? super T` when it consumes T values (you can safely add T and read as Object). This is the PECS guideline: Producer Extends, Consumer Super.

```java
static <T> void copy(List<? extends T> source,
                     List<? super T> destination) {
    for (T item : source) destination.add(item);
}
```

Generic arrays are restricted because arrays are reified and covariant while generics are erased and invariant. Avoid raw types and unchecked casts; isolate unavoidable unchecked operations and validate their assumptions.

**Further question: Why can't you write new T() or new List<String>[10]?** Type erasure means the runtime generally lacks the concrete type argument needed to construct T or create a reified generic array safely. Use a supplied factory/class token or a typed collection instead.

**Further question: What are bridge methods?** They are compiler-generated methods that preserve overriding and dispatch across erased generic signatures or covariant return types.

**Further question: How do wildcards differ from type parameters?** A wildcard describes an unknown type at a use site; a type parameter names a type so multiple arguments/returns can be related consistently. Use extends for producers and super for consumers.

## Common Java correctness and design checks

- Use `BigDecimal` with explicit scale/rounding for money; construct from decimal strings rather than a double.
- Use `Objects.requireNonNull` and validate invariants at boundaries.
- Prefer `java.time` types over mutable `Date`/Calendar APIs.
- Do not rely on object finalization for resource cleanup; use try-with-resources and `AutoCloseable`.
- Avoid exposing mutable collections or arrays from domain objects.
- Treat records as shallowly immutable value carriers, not automatically safe entities.
- Keep `equals`/ `hashCode` consistent and based on stable state.
- Explain Java version and preview/final status when discussing language/runtime features.
