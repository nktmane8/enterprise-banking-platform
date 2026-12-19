# Spring Framework and Spring Boot — Interview Questions and Model Answers

This is a general-purpose technical interview reference. Questions are technology-focused; answers explain mechanisms, design choices, edge cases and operational implications. Examples use neutral domain terminology and synthetic data.

## Answer quality

Substantial answers should naturally explain the concept, internal mechanism, practical implementation, correctness/performance and edge cases, alternatives, and relevant production operations. Tailor depth to the topic and include useful Senior/Staff/Architect-level follow-up questions. Do not expose this editorial guidance as a formula in the answer itself.

Do not claim a tool, framework feature or production experience unless you can explain and substantiate it.
---

## How do you handle exceptions globally in Spring Boot?

**Model answer**

Use @RestControllerAdvice and focused @ExceptionHandler methods. Return a stable error contract with safe code, message, correlation ID and validation details. Map client errors to 4xx and unexpected failures to 5xx; do not expose SQL, stack traces or internal identifiers.

---

## What causes circular dependencies in Spring?

**Model answer**

Two or more beans require each other, often because responsibilities are coupled. Prefer extracting a collaborator or moving orchestration to a third component. @Lazy/ObjectProvider can defer resolution but should not hide a design problem.

---

## Explain the Spring bean lifecycle and @PostConstruct.

**Model answer**

Spring instantiates the bean, injects dependencies, runs aware callbacks and before-initialization post-processors, invokes @PostConstruct and other initialization callbacks, then after-initialization post-processors (which may create proxies). Destruction callbacks run when the context closes for managed singleton beans.

---

## How does @Transactional work internally?

**Model answer**

Spring usually applies transaction advice through an AOP proxy. Calls entering the proxy start or join a transaction, invoke the target and commit/rollback according to rollback rules. Self-invocation bypasses the proxy; method visibility/finality and proxy type can also affect interception.

---

## REQUIRED versus REQUIRES_NEW? Explain isolation.

**Model answer**

REQUIRED joins an existing transaction or creates one. REQUIRES_NEW suspends the current transaction and starts an independent one, often requiring another connection. Isolation controls visibility of concurrent changes and varies by database. Use REQUIRES_NEW carefully because it can commit even if the outer transaction rolls back.

---

## Servlet Filter versus Spring MVC Interceptor?

**Model answer**

A Filter runs in the Servlet container chain, including before DispatcherServlet; it is suitable for security and request/response wrapping. A HandlerInterceptor runs inside Spring MVC around handler execution and has handler metadata. Authentication/authorization belongs in the security filter chain.

---

## How do you create a custom validation annotation?

**Model answer**

Define an annotation with runtime retention, target and @Constraint(validatedBy=...). Implement ConstraintValidator and apply it with @Valid. Keep validation deterministic and side-effect free; return structured errors through ControllerAdvice.
