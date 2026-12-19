# Java Core, OOP and Language Features — Interview Questions and Model Answers

This guide develops the Java language and object-model questions into interview-ready explanations. Code uses Java 17 unless a different release is stated. Examples use synthetic data.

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

**Senior follow-ups:** How do default-method conflicts resolve? Why are interface fields constants? When would sealed interfaces improve a domain model?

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

**Senior follow-ups:** In what order do instance field initializers and constructors run? Why should constructors avoid publishing `this` to another thread?

## Why do Java interfaces have default and static methods?

**Model answer**

Default methods support interface evolution: an interface can add behaviour with a default implementation so existing implementors do not necessarily need an immediate source change. A default method is an instance method and participates in inheritance/dispatch. Static interface methods are utility or factory operations associated with the interface itself and are called using the interface name; they are not inherited as instance methods by implementing classes. Private interface methods (Java 9+) allow default/static methods to share implementation without exposing helpers as API.

When two unrelated interfaces provide the same default method, the implementing class must resolve the conflict. A concrete class implementation wins over an interface default; a more-specific subinterface wins over its parent interface. Otherwise, explicitly override and choose the desired implementation.

Do not use default methods as a substitute for domain-service design. They are best for behaviour that is genuinely part of the abstraction and can be implemented correctly for every implementor.

**Senior follow-ups:** Explain the “class wins, then most-specific interface” rule. Can a static interface method be called through an implementing class? No—call it through the declaring interface.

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

**Senior follow-ups:** How would Spring inject all implementations? How would you handle tenant-specific strategy configuration and safe fallback?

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

**Senior follow-ups:** Are records immutable? No: component references are final, but referenced objects may be mutable. How does immutability help safe publication and concurrency?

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

**Senior follow-ups:** Why is clearing a String impossible through supported APIs? What other secret copies can be created by serialization, logging or heap dumps?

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

**Senior follow-ups:** How do records differ from Lombok `@Data`? Why can ORM entities be a poor fit for records? How can a sealed hierarchy support exhaustive switch logic?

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

**Senior follow-ups:** Why is `static` method hiding different from dynamic dispatch? What is bridge-method generation with generic/covariant overrides?

## Explain equals() and hashCode() contract

**Model answer**

`equals` defines logical equality; `hashCode` provides a hash bucket hint for hash-based collections. If two objects are equal, they must have the same hash code. The reverse is not required: collisions are valid. `equals` must be reflexive, symmetric, transitive, consistent while equality-relevant state is unchanged, and false for null.

HashMap first uses the hash to locate a bucket and then uses identity/equality checks to identify a matching key. If a key's equality/hash fields mutate after insertion, lookup can search a different bucket and fail to find the stored entry. Therefore, use immutable key state.

```java
record AccountKey(String tenantId, String accountNumber) {}
Map<AccountKey, BigDecimal> balances = new HashMap<>();
```

Records generate value-based equality for their components, which is often appropriate for keys. For mutable entities, choose equality semantics deliberately—database identity, natural key or object identity—and avoid changing hash-relevant fields while the object is a map/set key.

**Senior follow-ups:** Why can a HashMap hold two keys with the same hash? What happens if equals is overridden without hashCode? Why should mutable JPA entities be treated carefully as Set members?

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

**Senior follow-ups:** Can a method swap two caller variables? No, not by reassigning its local parameters. Can it mutate objects referenced by those parameters? Yes, if the objects are mutable and accessible.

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

**Senior follow-ups:** What does `intern()` return? Why can substring behaviour and memory characteristics differ by JDK version? How do code points differ from char indexes?

## Checked versus unchecked exceptions and exception design

**Model answer**

Checked exceptions are subclasses of `Exception` excluding `RuntimeException`; callers must catch or declare them. Unchecked exceptions are `RuntimeException` subclasses and do not impose compile-time handling. The choice should communicate recovery responsibility, not merely personal preference.

Use checked exceptions when a caller can reasonably recover and the API wants to make that obligation explicit. Use unchecked exceptions for violated preconditions, programming errors and failures that are normally handled at a higher application boundary. Preserve the cause when translating exceptions, avoid catching and ignoring, and do not expose internal database/stack details through an HTTP response.

In Spring REST applications, translate known domain/application failures into stable error responses at a boundary such as `@RestControllerAdvice`. Keep error codes and messages safe for clients; log diagnostic context once at the appropriate layer and avoid duplicate stack traces at every layer.

**Senior follow-ups:** When would you wrap a checked exception? How do you preserve causes? Why should retries be based on failure semantics rather than exception class alone?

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

**Senior follow-ups:** Why can't you write `new T()` or `new List<String>[10]`? What are bridge methods? How do wildcards differ from type parameters?

## Common Java correctness and design checks

- Use `BigDecimal` with explicit scale/rounding for money; construct from decimal strings rather than a double.
- Use `Objects.requireNonNull` and validate invariants at boundaries.
- Prefer `java.time` types over mutable `Date`/Calendar APIs.
- Do not rely on object finalization for resource cleanup; use try-with-resources and `AutoCloseable`.
- Avoid exposing mutable collections or arrays from domain objects.
- Treat records as shallowly immutable value carriers, not automatically safe entities.
- Keep `equals`/ `hashCode` consistent and based on stable state.
- Explain Java version and preview/final status when discussing language/runtime features.

## Senior/Staff/Architect discussion prompts

1. How would you design a value object that is safe as a cache key and across threads?
2. When does inheritance violate substitutability, and how would composition improve the design?
3. How do you evolve a public interface without breaking implementors?
4. What risks arise when mutable objects are used as keys in HashMap or members of HashSet?
5. How would you model a closed set of payment outcomes using sealed types and records?
6. How would you prevent sensitive values from leaking through logs, exceptions, heap dumps and object `toString()` methods?
