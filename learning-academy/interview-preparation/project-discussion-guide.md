# Project and Experience Discussion — Preparation Guide

This section intentionally does **not** provide a ready-made project narrative. Project answers must come from the reader's own verified experience. Use these prompts to prepare an accurate, confidential and technically defensible explanation.

## 1. Explain a project you have worked on

Prepare a 2–3 minute overview:
1. **Business problem:** Who used the system, what capability did it provide and what problem did it solve?
2. **Scope:** What was inside and outside the system boundary?
3. **Architecture:** Explain major components and request/data flow.
4. **Your ownership:** Identify components, decisions and deliverables you personally owned.
5. **Constraints:** Scale, latency, availability, consistency, security, regulatory or operational constraints.
6. **Outcome:** State measurable results only when supported by evidence.

Do not name an employer, client, customer or proprietary system in a public learning document. In a live interview, follow confidentiality obligations and sanitize descriptions when necessary.

## 2. Architecture walkthrough prompts

Prepare a diagram and explain entry points and authentication; service boundaries and synchronous/asynchronous calls; database ownership and transaction boundaries; event publication and delivery semantics; cache purpose and invalidation; deployment topology and scaling limits; logs, metrics, traces, alerts, SLOs and operational ownership.

For every component, know why it exists, what it owns, what can fail and how the system recovers.

## 3. Questions to prepare for

### Ownership and contribution
- Which component did you personally design or implement?
- Which decisions did you make independently and which were team decisions?
- What did you delegate, review or mentor?
- How do you distinguish your contribution from the team's overall result?

**Preparation:** List concrete deliverables, decision records, code areas and test evidence. Be precise about shared ownership.

### Technical challenge
- What was the hardest technical problem?
- What alternatives did you evaluate?
- What constraints ruled out alternatives?
- What trade-off did you accept?

**Preparation:** Compare correctness, latency, throughput, complexity, cost, operability and reversibility.

### Performance and scalability
- Where was the bottleneck?
- How did you measure it?
- What changed after optimization?
- What new bottleneck appeared?

**Preparation:** Bring before/after measurements, workload assumptions, query plans, profiling data and capacity constraints. Do not claim improvements without evidence.

### Reliability and incidents
- Describe a production incident and your role.
- How did you detect and mitigate it?
- How did you establish root cause?
- What permanent corrective actions followed?

**Preparation:** Use impact → detection → containment → diagnosis → recovery → prevention. Do not expose customer data or sensitive incident details.

### Security
- How were authentication, authorization and secrets handled?
- How were input validation, encryption and audit requirements addressed?
- How were vulnerabilities prioritized and remediated?
- How did you prevent sensitive data from entering logs?

**Preparation:** Explain controls actually implemented. Separate current controls from proposed improvements.

### Data and transaction design
- What consistency guarantees did the system require?
- How were concurrent updates handled?
- How did you prevent duplicate processing?
- How did you handle timeouts and unknown outcomes?
- How did you reconcile inconsistent state?

**Preparation:** Explain transaction boundaries, unique constraints, locking/versioning, idempotency, outbox/inbox and recovery. State which mechanisms existed in the actual system.

### Cross-team collaboration
- How did you align with product, QA, security, operations or platform teams?
- How did you resolve an API or ownership disagreement?
- How did you communicate a delivery risk?

**Preparation:** Show how you made dependencies visible, documented decisions and communicated impact and options.

## 4. Safe project-answer structure

Use **Context → Architecture → Ownership → Decision → Failure handling → Outcome → Learning**. Keep the story factual. Label proposed improvements as proposals, not implemented features.

## 5. Follow-up drill

Can you draw the flow without notes? Identify the source of truth? Explain a failure at each dependency boundary? Describe concurrency and duplicate-request behaviour? Defend database and messaging choices? State operational signals? Identify exactly what you owned? Explain what you would change today and why?
