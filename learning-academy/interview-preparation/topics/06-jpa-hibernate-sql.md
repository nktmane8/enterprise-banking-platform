# JPA, Hibernate and SQL — Interview Questions and Model Answers

Examples use Jakarta Persistence concepts and Hibernate as a common provider. SQL syntax and transaction semantics vary by database; verify execution plans and isolation behaviour on the actual engine. **Repository boundary:** the current banking-platform module uses Spring JDBC and does not include a JPA/Hibernate dependency. This guide is general learning material; its ORM examples are not claims about the platform's current implementation.

## JPA versus Hibernate versus JDBC

JPA (Jakarta Persistence) is a specification/API for object-relational mapping and persistence context behaviour. Hibernate is a widely used JPA provider/ORM implementation with additional provider-specific features. JDBC is the lower-level Java API for executing SQL and managing connections, statements and result sets.

Use JPA for domain-oriented persistence where entity lifecycle, relationships and unit-of-work behaviour help. Use JDBC or a SQL-centric tool such as jOOQ for precise SQL, bulk operations, complex reporting or performance-critical queries where explicit SQL control is valuable. Mixing approaches is possible, but keep transaction/connection ownership clear and avoid bypassing pending ORM state unexpectedly.


**Further question: When would you choose JDBC over an ORM?**

Choose JDBC or a SQL-focused library when query shape, bulk operations or predictable SQL control dominate and the object graph adds little value. ORM is useful for managing entity state and relationships, but generated SQL must still be understood and measured.


## What is the persistence context and dirty checking?

A persistence context is an identity map/unit of work associated with an EntityManager. Within one context, a persistent entity identity is represented by one managed Java object. Hibernate tracks managed state; at flush time it compares current state with its snapshot (or uses enhanced tracking where configured) and emits SQL for dirty entities.

Flush synchronizes pending changes to the database but does not itself commit the transaction. Commit normally triggers a flush under the usual flush modes. A persistence context can therefore hold changes that are not yet durable. Large batches can retain many managed entities; use periodic flush/clear or JDBC batching where appropriate.

Do not modify detached entities and assume changes are automatically persisted. Merge copies state into a managed instance and returns that managed instance; the object passed to merge remains detached.


**Further question: Why can a long-lived persistence context cause memory and correctness problems?**

Managed entities remain tracked, consuming memory and participating in dirty checking. Stale state can also accumulate. Keep transaction-scoped persistence contexts, page large work, and flush/clear deliberately for batch processing while respecting relationship and cascade semantics.



## What are the lifecycle states of a JPA entity?

An entity can be new/transient (not yet associated with a persistence context), managed (tracked by an EntityManager), detached (has persistent identity but is no longer managed) or removed (scheduled for deletion when the persistence context flushes). Operations such as persist, detach, clear, close, remove and merge move objects between these states according to the specification and provider behaviour.

Changes to a managed entity are detected by dirty checking and synchronized at flush. Changes to a detached entity are not automatically tracked. Merge copies state into a managed instance and returns that instance; continue working with the returned object rather than assuming the original becomes managed.

**Further question: Does persist() immediately execute an INSERT?**

Not necessarily. It makes the entity managed and schedules insertion; SQL may be issued at flush or earlier when required by identifier generation or provider strategy. A successful persist call is not the same as a committed transaction.

**Further question: What happens after EntityManager.clear()?**

All managed entities in that persistence context become detached. Unflushed changes are no longer tracked by that context, so flush before clear when pending changes must be synchronized. Accessing lazy relationships on detached entities may fail unless they were initialized or otherwise available.

## Explain the N+1 query problem

N+1 occurs when an initial query loads N parent rows and subsequent lazy relationship access triggers one additional query per parent. A page of 100 transfers may cause one query for transfers plus 100 queries for account details.

Detect using SQL logging, Hibernate statistics, datasource metrics and traces. Fix with a fetch join, entity graph, batch fetching or a dedicated projection/DTO query depending on the use case. Avoid changing every relationship to EAGER: it can create large joins, Cartesian multiplication and unpredictable loading.

```java
@Query("""
    select t from Transfer t
    join fetch t.sourceAccount
    where t.status = :status
    """)
List<Transfer> findWithSourceAccount(TransferStatus status);
```

Collection fetch joins combined with pagination are especially tricky because SQL row multiplication can break page semantics or force in-memory pagination. Prefer two-step loading, batch fetching or DTO projections for paged aggregate screens.


**Further question: Why can fetch-join pagination return incorrect results or force in-memory pagination?**

A collection fetch join multiplies root rows, so applying SQL row limits can truncate collections or duplicate roots. Hibernate 6 and earlier Hibernate 7 releases commonly fell back to in-memory pagination for collection fetch joins; Hibernate 7.4 documents improved handling on databases that support limits and offsets inside subqueries. This is version- and database-dependent: verify the exact ORM release, generated SQL and execution plan. A portable strategy is to page root IDs first, then fetch the required graph for those IDs while preserving ordering.


## Lazy versus eager loading

Lazy loading defers relationship retrieval until access; eager loading requests associated state as part of entity loading, though the provider may use joins or secondary selects. Lazy loading can reduce unnecessary data but risks N+1 and LazyInitializationException when accessed outside an open persistence context. Eager loading can over-fetch and create large object graphs.

Choose fetch plans per use case rather than globally changing mappings. Service methods should fetch what they need within a transaction and map to DTOs before leaving the persistence boundary. Avoid serializing entities directly from controllers because it can trigger lazy loads, recursion and data exposure.


**Further question: Why is globally eager loading usually a poor default?**

It can load large object graphs even when a use case needs only a small projection, increasing query count, row duplication and memory. Prefer lazy mappings with explicit fetch plans, projections or entity graphs per use case, while preventing accidental lazy access outside the transaction.



## What is the difference between cascade and orphanRemoval?

Cascade controls whether an entity operation such as persist, merge or remove propagates from a parent association to related entities. orphanRemoval means that removing a privately owned child from the relationship causes that child to be deleted at flush. They solve different lifecycle questions: propagation of an operation versus deletion when an owned relationship is severed.

Use cascade only when the child lifecycle is genuinely controlled by the parent. orphanRemoval is appropriate for privately owned child records, not shared reference data. Be explicit about aggregate boundaries and test generated SQL; cascade remove on shared entities can delete data still needed elsewhere.

**Further question: Does CascadeType.REMOVE imply orphanRemoval?**

No. Cascade remove propagates a remove operation on the parent to associated children. orphanRemoval deletes a child when it is removed from the relationship, even if the parent itself is not deleted.

**Further question: Should many-to-many associations normally use orphanRemoval?**

Usually not, because the associated entity is shared by multiple parents. Removing a relationship should generally delete the join-table association, not the shared target entity. Model an explicit association entity when the relationship has its own attributes or lifecycle.

## How do you map composite primary keys?

Use `@EmbeddedId` with an `@Embeddable` key class or `@IdClass`. The key must implement stable equals/hashCode based on all key components and satisfy persistence requirements. `@MapsId` can map a relationship that shares one or more key components.

```java
@Embeddable
public class LedgerEntryId implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @Column(name = "journal_id", nullable = false)
    private UUID journalId;

    @Column(name = "line_number", nullable = false)
    private int lineNumber;

    protected LedgerEntryId() { } // required by the persistence provider

    public LedgerEntryId(UUID journalId, int lineNumber) {
        this.journalId = Objects.requireNonNull(journalId);
        if (lineNumber < 1) throw new IllegalArgumentException("lineNumber must be positive");
        this.lineNumber = lineNumber;
    }

    public UUID getJournalId() { return journalId; }
    public int getLineNumber() { return lineNumber; }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof LedgerEntryId that)) return false;
        return lineNumber == that.lineNumber && Objects.equals(journalId, that.journalId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(journalId, lineNumber);
    }
}

@Entity
class LedgerEntry {
    protected LedgerEntry() { }

    @EmbeddedId
    private LedgerEntryId id;
}
```

Ensure the database primary-key/unique constraint exactly matches the domain identity. Composite keys can make foreign keys and indexes wider; use them when the natural identity is genuinely composite, not merely to avoid designing a surrogate key.


**Further question: What makes a composite key class valid?**

It must be serializable and implement equals() and hashCode() consistently over all key components. Use @EmbeddedId or @IdClass correctly, keep key components stable, and ensure database uniqueness matches the domain identity.


## Optimistic versus pessimistic locking

Optimistic locking uses a version column. At update, the ORM includes the version in the WHERE clause and increments it; if no row matches, a concurrent modification is detected and an optimistic-lock exception is raised. It suits low-to-moderate conflict workloads and avoids holding database locks during the business read/think time.

Pessimistic locking requests database locks (for example, SELECT FOR UPDATE) so competing writers wait or fail according to lock timeout/deadlock rules. It can be appropriate for highly contended critical rows but increases blocking and deadlock risk. Keep the transaction short and acquire locks in a consistent order.

For financial invariants, database constraints and atomic conditional updates can be stronger than application-level read-then-write logic. For example, a conditional debit update can enforce available balance in one SQL statement and verify affected row count.


**Further question: How would you enforce no-overdraft semantics under concurrent debits?**

Make the debit conditional and atomic in the database—for example, update the balance only where it is at least the requested amount and verify exactly one row changed—or lock the account row in a transaction. Keep the journal posting in the same transaction and test competing requests; an application-side read-then-write check is insufficient.


## How do you optimize a slow SQL query?

1. Capture the exact SQL, bind values (safely), latency, row count and call frequency.
2. Inspect the actual execution plan, not only the estimated plan: access paths, row estimates, join algorithms, sorts, spills, filters and waits.
3. Check index selectivity and column order against predicates/order/grouping. Avoid redundant indexes.
4. Reduce rows and columns early; avoid SELECT *, unbounded scans and unnecessary ORM hydration.
5. Eliminate N+1 and excessive round trips; batch where appropriate.
6. Check connection-pool wait, lock contention, network latency and database CPU/I/O. The SQL text may not be the bottleneck.
7. Compare before/after using representative data and concurrent load.

Indexes improve some reads but consume storage and increase insert/update/delete work. A composite index helps only when its leading columns and sort order align with query predicates and engine rules. Functions/casts on indexed columns can prevent ordinary index use unless a matching expression/functional index exists.


**Further question: Why should you inspect the actual execution plan rather than add indexes blindly?**

The plan shows scans, joins, row estimates, sort/hash operations and whether indexes are used. An index can slow writes and consume storage, and may not help if selectivity is poor or predicates prevent index use. Compare estimated and actual rows with representative data.


## Isolation levels and anomalies

- READ UNCOMMITTED may permit dirty reads where supported.
- READ COMMITTED prevents dirty reads, but repeated reads can see newer committed values.
- REPEATABLE READ typically stabilizes rows already read, but phantom/write-skew behaviour depends on database implementation.
- SERIALIZABLE aims to provide serializable outcomes, often using blocking or abort/retry mechanisms.

Do not infer exact behaviour from the isolation-level label alone. PostgreSQL uses MVCC and Serializable Snapshot Isolation for SERIALIZABLE; other databases may implement different locking/MVCC strategies. Design retry handling for serialization failures/deadlocks and ensure retried operations are safe.


**Further question: Explain MVCC and how PostgreSQL SERIALIZABLE differs from a repeatable-read snapshot.**

MVCC lets transactions read consistent row versions while writes create new versions. PostgreSQL REPEATABLE READ provides a stable snapshot and prevents several anomalies, but SERIALIZABLE adds conflict detection to ensure committed transactions are equivalent to some serial order; it can abort a transaction with a serialization failure, which the application must retry safely.


## Pagination: offset versus keyset

Offset pagination (`LIMIT/OFFSET`) is simple and supports page-number navigation, but large offsets can be expensive and concurrent inserts/deletes can cause duplicates or skips between pages. Keyset/seek pagination uses the last seen sort key as a cursor, for example `WHERE (created_at, id) < (?, ?)` with a matching index. It is efficient for deep sequential traversal and more stable under inserts, but does not naturally jump to arbitrary page numbers.

Always use deterministic ordering with a unique tie-breaker. For multi-column cursors, handle null ordering and direction explicitly.


**Further question: When is keyset pagination preferable to offset pagination?**

Use keyset pagination for deep, sequential traversal over a stable indexed ordering: the next page starts after the last seen sort key, avoiding large offset scans and reducing page drift. It requires a deterministic unique tie-breaker and is less suitable for arbitrary page-number jumps.


## JDBC batching and bulk updates

Batching reduces network round trips by grouping compatible statements. Hibernate batching can be configured, but identifier generation strategy and SQL shape can affect whether inserts batch. For large imports, flush and clear periodically to bound persistence-context memory. Bulk JPQL/SQL updates bypass normal entity dirty checking and can leave already-managed entities stale; clear/refresh the context or isolate the operation.

Do not batch across unbounded transactions. Choose chunk size based on lock duration, rollback cost, memory and database capacity.


**Further question: When should a bulk update bypass entity dirty checking?**

Use bulk SQL for large set-based changes when loading each entity is unnecessary. Bulk updates bypass the persistence context, callbacks and often optimistic-version handling, so clear or refresh affected managed entities and explicitly maintain audit/version semantics. Test transaction boundaries and affected-row counts.


## Connection pool sizing and transaction boundaries

A connection pool limits concurrent database sessions and reuses connections. More connections do not always mean more throughput: beyond the database's useful concurrency, contention and context switching can increase latency. Size using measured query duration, arrival rate, database capacity and pool wait metrics. Keep transactions short; never hold a connection while waiting on an external HTTP call or user interaction.

Monitor active/idle/pending connections, acquisition timeout, transaction duration, slow query count, lock waits and database saturation. A pool timeout is often a symptom of slow queries, long transactions or unbounded concurrency.


**Further question: How do you identify whether latency comes from SQL, pool wait or lock contention?**

Correlate request traces with pool active/idle/pending metrics, connection acquisition time, database query plans and execution times, lock-wait views, slow-query logs and transaction duration. A slow endpoint may be waiting for a connection rather than executing a slow query.


## SQL correctness and schema practices

- Put uniqueness, foreign-key, check and not-null constraints in the database as the final integrity boundary.
- Use parameterized queries; never concatenate untrusted values into SQL.
- Store money in fixed-precision DECIMAL/NUMERIC and define currency/scale/rounding rules.
- Use explicit UTC/time-zone policy for timestamps.
- Add indexes from measured query patterns, not every column.
- Use backward-compatible expand/migrate/contract schema changes for zero-downtime deployments.
- Test database-specific behaviour with the target engine, for example Testcontainers; H2 is not a substitute for PostgreSQL/Oracle semantics.
