# Java 17 Topic 4 — Exceptions and Error Design

## Learning objectives

Design exception types around recoverability and abstraction boundaries; preserve causal context; use try-with-resources correctly; distinguish programming defects from expected business/input failures; and avoid leaking sensitive data through exception messages.

All examples use synthetic statement lines and local test-only code. They do not post transactions, access external systems or define a production banking contract.

## 1. Concept and practical motivation

- An exception represents an abnormal condition that interrupts the normal control flow.
- Checked exceptions force callers to acknowledge a declared failure contract; unchecked exceptions generally represent programming errors or failures callers may not reasonably recover from locally.
- Catch an exception only when you can recover, add useful context, translate the abstraction, or perform a meaningful boundary action.
- Preserve the original cause when translating exceptions; do not replace diagnostic context with a generic new exception.
- Never expose raw input, secrets, customer data or stack traces in user-facing responses.

Example:

~~~java
try {
    return parser.parse(line, lineNumber);
} catch (StatementFormatException exception) {
    throw new StatementImportException(
            "Unable to parse statement record at line " + exception.lineNumber(),
            exception);
}
~~~

The outer exception adds context while retaining the lower-level cause.

## 2. Internal working and Java 17 details

### Throwable hierarchy

~~~text
Throwable
├── Error
│   └── VirtualMachineError, LinkageError, AssertionError, ...
└── Exception
    ├── IOException, SQLException, ...
    └── RuntimeException
        ├── NullPointerException
        ├── IllegalArgumentException
        └── IllegalStateException
~~~

- `Error` generally signals serious JVM or linkage conditions; application code should not casually catch it.
- Checked exceptions are `Throwable` subclasses excluding `RuntimeException` and its subclasses and `Error`.
- Unchecked exceptions include `RuntimeException` subclasses and `Error` subclasses.
- A method declares checked failures in its `throws` clause; callers must catch or declare them.
- Exception messages are for diagnostics, not stable machine-readable contracts. Use typed exceptions and explicit error codes/contracts at API boundaries.

### What happens when an exception is thrown

1. The JVM creates or receives a `Throwable` object.
2. The runtime searches the current method's exception table for a compatible handler covering the throwing bytecode offset.
3. If no handler matches, the current frame is unwound and the search continues in the caller.
4. Unwinding continues until a handler is found or the thread's uncaught-exception handling path is reached.
5. Stack-trace information is captured/exposed by `Throwable`; constructing and throwing exceptions is materially more expensive than ordinary branching.

The exact VM implementation is not an application contract. Avoid using exceptions for expected high-volume control flow.

### Cause chain and translation

- `getCause()` preserves the lower-level reason.
- Translate exceptions when crossing an abstraction boundary: for example, parser/IO exceptions into an import-domain failure.
- Add useful context once; repeated wrapping with identical messages creates noisy cause chains.
- Do not discard the cause with `throw new DomainException("failed")` when the original exception explains why.

### Suppressed exceptions and try-with-resources

- A resource implementing `AutoCloseable` is closed automatically at the end of a try-with-resources block.
- If the body throws and `close()` also throws, the body exception remains primary and close failures are attached through `getSuppressed()`.
- If the body succeeds and close fails, the close exception propagates.
- Multiple resources are closed in reverse declaration order.
- Prefer try-with-resources over manual `finally` close logic for files, streams, sockets and other closeable resources.

### Exception performance

- Creating a throwable normally captures stack information; that can be expensive on hot paths.
- Do not create exceptions to signal routine conditions such as "not found" when a normal result type or branch is clearer.
- Do not suppress stack-trace generation for ordinary domain exceptions without measured evidence and a compelling use case.

## 3. Synthetic banking example

A learning lab parses a synthetic statement line:

~~~text
SIM-REF-1001|125.50
~~~

The parser:
- rejects malformed field counts and blank fields with a checked `StatementFormatException`;
- preserves the source line number as structured diagnostic context;
- wraps `NumberFormatException` as the cause when the amount cannot be parsed;
- rejects non-positive amounts as a domain-format failure;
- avoids echoing the original input in its exception message.

A batch import boundary could translate this into a higher-level `StatementImportException`, log a safe correlation reference, and report a sanitized line-level error. This lab stops at parsing: it does not persist or post a transaction.

## 4. Executable Java 17 lab

Source:
- `StatementRecordParser.java`
- `StatementFormatException.java`
- `StatementRecord.java`

Tests:
- `StatementRecordParserTest.java`
- `TryWithResourcesSemanticsTest.java`

Run:

~~~bash
mvn -f java-learning-labs/pom.xml -Dtest='StatementRecordParserTest,TryWithResourcesSemanticsTest' test
mvn -f java-learning-labs/pom.xml clean verify
~~~

### Complexity

Let `n` be the input line length.

| Operation | Time | Additional space | Notes |
|---|---:|---:|---|
| Null/line-number validation | O(1) | O(1) | Constant-time checks |
| Blank check | O(n) worst case | O(1) | May stop at first non-whitespace code point |
| Split into two fields | O(n) | O(n) | Creates field array and substrings/strings as required by JDK |
| BigDecimal parse | Input-length dependent | Input-length dependent | Cost depends on numeric representation and scale |
| Exception construction | Stack-depth dependent | Stack-trace dependent | Throwing is not equivalent to a cheap branch |

Do not interpret these as exact allocation guarantees for every JDK implementation.

## 5. JUnit 5 coverage and edge cases

Parser tests verify:
1. A valid synthetic line produces an immutable record.
2. Blank input produces a checked exception with line context and no artificial cause.
3. Extra or missing fields are rejected.
4. Invalid numeric input preserves `NumberFormatException` as the cause.
5. Zero/negative amounts are rejected.
6. Raw input is not copied into the exception message.
7. Null input and invalid line numbers are treated as caller/programming errors.

Try-with-resources tests verify:
1. A body exception remains primary when close also fails.
2. The close failure is visible in `getSuppressed()`.
3. A close failure propagates when the body succeeds.

## 6. Production failure scenarios and engineering caveats

- **Catch-and-ignore:** swallowing an exception can make an import appear successful while silently losing records. Either handle it explicitly or propagate it.
- **Catch `Exception` everywhere:** broad catches hide programming defects and make retry decisions ambiguous. Catch the narrowest meaningful type at a boundary.
- **Catch `Throwable`:** this can intercept serious VM errors. Avoid it except in narrowly justified infrastructure code that must perform cleanup and rethrow.
- **Lose the cause:** wrapping without the original cause destroys the diagnostic chain and complicates incident analysis.
- **Leak input in messages:** malformed lines may contain confidential or attacker-controlled content. Include safe metadata such as line number and correlation ID, not the raw payload.
- **Retry every exception:** validation failures are deterministic and normally not retryable; transient network/timeouts may be. Retry classification belongs at the operation boundary and must be explicit.
- **Use exceptions for normal absence:** repeated exception-driven "not found" paths can waste CPU and obscure expected control flow. Prefer an explicit result or `Optional` when absence is a normal outcome.
- **Close failure masks primary failure:** manual `finally` logic can accidentally replace the original exception. Try-with-resources preserves the primary failure and suppresses close failures.
- **Async exception boundary:** `CompletableFuture` failures are often wrapped in `CompletionException`; unwrap/translate at a deliberate boundary and preserve the root cause.
- **Transaction semantics:** throwing a runtime exception commonly triggers rollback under Spring's default transaction rules; checked exceptions do not by default. Configure rollback rules deliberately and test them. This lab itself has no Spring dependency or transaction.

## 7. Trade-offs and best practices

- **Checked vs unchecked:** checked types make recoverable external failures visible in signatures but can create propagation boilerplate; unchecked types keep signatures concise but require clear documentation and boundary handling.
- **Domain exception vs generic exception:** domain types improve classification and caller intent; too many tiny exception classes create maintenance noise. Model meaningful recovery distinctions.
- **Translate vs propagate:** translation protects abstraction boundaries; propagation preserves original semantics. Translate only when the new layer can add meaningful context.
- Prefer immutable exception metadata and stable error identifiers over parsing exception messages.
- Keep exception messages concise, safe and operationally useful.
- Preserve causes and suppressed exceptions.
- Log once at the boundary that has enough context; avoid logging the same exception at every layer.
- Do not return stack traces or internal exception messages to API consumers.
- Distinguish validation, business rejection, programming defects and transient infrastructure failures before deciding whether to retry.

## 8. Senior interview perspective

**Two-minute answer:** Java exceptions are objects in the `Throwable` hierarchy. `Error` generally represents serious JVM/linkage conditions; `Exception` represents application-level exceptional conditions, with `RuntimeException` and its subclasses being unchecked. Checked exceptions force callers to catch or declare them, which can make external recoverable failures explicit but may add propagation boilerplate. I use domain-specific exceptions when callers need to distinguish recovery actions, and I translate exceptions only at abstraction boundaries while preserving the original cause. The JVM searches exception tables and unwinds stack frames until a matching handler is found. Throwing exceptions is relatively expensive because stack-trace information is captured, so exceptions should not represent routine control flow. For resources I use try-with-resources: if both the body and close fail, the body failure remains primary and close failures are suppressed. At service/API boundaries I classify failures, log safe context once, avoid exposing stack traces or raw input, and make retry/rollback policy explicit.

### Senior follow-up questions

1. **When would you choose checked versus unchecked exceptions?**  
   Checked for a caller-actionable failure that is part of the method contract, such as a parsing/IO boundary; unchecked for violated preconditions, invalid state or domain failures that callers generally cannot recover from locally. Consistency within a codebase matters.

2. **What is the difference between `throw` and `throws`?**  
   `throw` transfers control by throwing a specific throwable instance; `throws` declares checked exception types a method may propagate.

3. **How does try-with-resources handle two failures?**  
   The body exception is primary. A close exception is attached as suppressed and is available through `getSuppressed()`. If the body succeeds, close failure propagates.

4. **Why should you preserve the cause when translating an exception?**  
   It retains the low-level diagnostic and stack context while the outer exception communicates the higher-level operation that failed.

5. **Why not catch `Throwable`?**  
   It also catches serious `Error` conditions such as VM failures. Most application code cannot safely recover from them.

6. **How do Spring transaction rollback rules interact with checked exceptions?**  
   By default Spring rolls back for unchecked exceptions and `Error`, not checked exceptions. Use explicit rollback rules when checked failures must roll back and test the boundary.

7. **How would you decide whether a failure is retryable?**  
   Classify by semantics, not by broad exception superclass: validation/business rejection is not retryable; a transient timeout may be. Bound retries, use backoff/jitter, preserve idempotency and avoid retry storms.

## 9. Exercises

1. Add a `StatementImportException` and a facade that translates `StatementFormatException` while preserving its cause.
2. Add an explicit error code to `StatementFormatException`; do not parse messages to determine error categories.
3. Add tests for multiple resources closing in reverse declaration order.
4. Demonstrate `CompletableFuture` exception wrapping and safe root-cause handling in a separate lesson.
5. Add a test that distinguishes a malformed user line from a null programming input.

Completion criteria: all tests pass; you can explain checked/unchecked design, JVM handler lookup and stack unwinding, cause chains, suppressed exceptions, safe error messages, retry classification and Spring rollback defaults.
