# Java Core, OOP and Language Features — Interview Questions and Model Answers

This is a general-purpose technical interview reference. Questions are technology-focused; answers explain mechanisms, design choices, edge cases and operational implications. Examples use neutral domain terminology and synthetic data.

## How to answer technical questions

1. State the core concept precisely.
2. Explain the internal mechanism, not just the definition.
3. Give a small implementation or production example.
4. Cover complexity, correctness and important edge cases.
5. Explain trade-offs and when another approach is preferable.
6. Close with operational considerations where relevant.

Do not claim a tool, framework feature or production experience unless you can explain and substantiate it.

---

## Abstract class versus interface?

**Model answer**

An abstract class can hold instance state, constructors and protected implementation; a class can extend only one class. An interface defines a contract and supports multiple inheritance of type; Java 8 added default/static methods and Java 9 added private helper methods. Use interfaces for capabilities and replaceable contracts; use abstract classes for shared state or invariants.

---

## Can an abstract class have a constructor?

**Model answer**

Yes. Its constructor participates in subclass construction and initializes base state before the subclass constructor finishes. Avoid invoking overridable methods from constructors because subclass state may not yet be initialized.

---

## Why do Java interfaces have default and static methods?

**Model answer**

Default methods allow an interface to evolve without forcing every existing implementation to add a method immediately. They are inherited instance methods and can be overridden. Static methods belong to the interface and are called through its name; they are not instance methods inherited by implementors.

---

## Factory versus Strategy pattern?

**Model answer**

Strategy encapsulates interchangeable behaviour behind a common contract; Factory centralizes selection/creation of an implementation. For department-specific salary calculation, Strategy models the algorithms and a factory/registry can select the correct strategy.

---

## How do you design an immutable class containing Date or List?

**Model answer**

Prevent unsafe subclassing, keep fields private/final, initialize them in the constructor and expose no mutators. Defensively copy mutable inputs and outputs. Prefer immutable java.time types and List.copyOf where appropriate. Remember that records are only shallowly immutable.

---

## Why use char[] instead of String for passwords?

**Model answer**

String contents cannot be explicitly overwritten, while a char[] can be cleared after use. This reduces the exposure window but is not a complete security guarantee because copies, buffers and heap dumps may still contain data. Never log credentials; use dedicated credential-handling APIs.

---

## Explain records and sealed classes in Java 17.

**Model answer**

Records are concise data carriers with generated accessors, equals, hashCode and toString; component references are final but mutable components still require defensive copying. Sealed classes/interfaces restrict permitted direct subtypes. A permitted subtype must be final, sealed or non-sealed. Records suit value-like data; sealed hierarchies suit closed domain variants.
