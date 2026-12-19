# Lesson 06 — Conflict Resolution, Decision-Making and Production Incident Leadership

> **Track:** Engineering Leadership & Interview Preparation
> **Status:** Authored for review
> **Prerequisite:** Lessons 02–05 — ownership/confidence, structured communication, voice impact and stakeholder influence

## Learning outcomes

By the end of this lesson, you should be able to:
- Separate technical disagreement from interpersonal conflict and uncover the underlying interests.
- Resolve disagreement using evidence, shared decision criteria and explicit ownership.
- Make and communicate decisions with incomplete information.
- Lead an incident with clear roles, priorities, update cadence and decision records.
- Communicate impact and next actions to engineering, operations, product and executives.
- Run a blameless review that produces owned, verifiable corrective actions.

## 1. Conflict is not automatically a problem

Engineering teams disagree because they optimise different constraints: correctness, latency, security, maintainability, delivery time, operational load or cost. Healthy task disagreement improves decisions when people challenge ideas without attacking identity or intent.

Distinguish:
- **Task conflict:** disagreement about the technical solution or desired outcome.
- **Process conflict:** disagreement about ownership, sequence, responsibilities or decision rights.
- **Relationship conflict:** tension, mistrust or personal attribution that makes problem-solving harder.

Do not treat every disagreement as relationship conflict. First identify whether the team lacks shared facts, decision criteria, ownership or a clear decision-maker.

## 2. A structured conflict-resolution loop

Use this sequence:

1. **Name the shared outcome:** customer safety, financial correctness, resilience or delivery predictability.
2. **Separate facts from interpretations:** state what is observed and label assumptions.
3. **Listen for interests:** ask what risk, constraint or responsibility drives the other position.
4. **Agree decision criteria:** correctness, security, latency, reversibility, operational effort and cost.
5. **Compare options:** include a safe alternative and explain what is sacrificed.
6. **Make the decision:** identify the accountable decision owner and DRI.
7. **Record the decision:** assumptions, trade-offs, action owners and revisit trigger.
8. **Revisit with evidence:** do not reopen the same debate without new information or a changed constraint.

Use FACT:
- Facts — observable evidence.
- Assumptions — what is not yet proven.
- Choice — options and trade-offs.
- Trigger — what would cause the decision to change.

Use HEAR from Lesson 05 before presenting your counterargument. Use PREP for a concise recommendation and BLUF for executive updates.

## 3. Decision-making with incomplete information

Production decisions rarely have perfect data. The goal is not certainty; it is a safe, explicit decision with a bounded downside and a clear revisit condition.

Classify decisions:
- **Reversible / two-way door:** can be changed quickly with low cost (for example, reducing a worker batch size).
- **Hard to reverse / one-way door:** has durable customer, data, security or financial impact (for example, changing ledger semantics or deleting audit history).

For uncertain decisions:
1. State the decision deadline and what must be decided now.
2. Identify known facts, assumptions and missing evidence.
3. Estimate impact, likelihood and blast radius.
4. Prefer a reversible mitigation while gathering evidence.
5. Define a stop condition and rollback.
6. Record the decision owner, DRI and next review time.

Do not use uncertainty as a reason to delay containment. Do not use urgency as a reason to bypass authorization or financial controls.

## 4. Production incident leadership roles

For a significant incident, separate coordination from technical diagnosis:

| Role | Responsibility |
|---|---|
| Incident Commander (IC) | Owns incident coordination, priorities, role assignment and decision cadence |
| Technical Lead | Leads diagnosis, hypotheses, mitigation and technical verification |
| Communications Lead | Publishes stakeholder updates using verified facts and next-update times |
| Scribe / Operations | Maintains timeline, decisions, commands, metrics and action log |

In a small team, one person may hold multiple roles, but name them explicitly. The IC should avoid becoming the only person debugging, writing updates and coordinating every action.

## 5. Incident operating rhythm

Use this sequence:

1. **Detect and declare:** classify severity using customer impact, financial exposure, data integrity, security and service availability.
2. **Stabilise:** stop harmful processing, reduce load or disable the affected path using an approved control.
3. **Establish facts:** identify affected services, transaction states, error rates, queue lag, database health and the start time.
4. **Form hypotheses:** each hypothesis has evidence, owner and a test that can disprove it.
5. **Choose mitigation:** prioritise safety and reversibility over elegance.
6. **Verify recovery:** compare service health, transaction outcomes, backlog and data integrity.
7. **Communicate closure:** state what recovered, what remains uncertain and when the next review occurs.
8. **Review:** preserve evidence and create corrective actions with owners and due dates.

Do not announce "resolved" because one dashboard turned green. Verify the customer/business outcome and any backlog or reconciliation work.

## 6. Synthetic incident scenario — payment API latency and Kafka lag

**Scenario:** Payment API latency rises sharply. Kafka consumer lag is increasing. Database connection acquisition time is high. Some clients report timeouts after submitting transfers, so the payment outcome may be unknown.

### First five minutes

- IC declares the incident, names roles and sets a five-minute update cadence.
- Technical Lead checks API p95/p99 latency, error rate, DB pool wait, active connections, query latency, Kafka consumer lag and oldest-message age.
- Communications Lead sends a BLUF update: customer impact, known facts, mitigation underway and next update time.
- Scribe records the timeline, hypotheses, actions and decision owners.

### Safe mitigation

- Do not blindly add application pods if database connection capacity is already saturated.
- Apply a bounded concurrency or admission-control limit to protect the database.
- Pause non-critical consumers or expensive background jobs only if the business impact and ordering consequences are understood.
- Preserve transfer idempotency keys and query the durable transfer outcome before retrying a client request.
- Do not manually replay Kafka records or mark outbox events published without checking stable event IDs and inbox state.

### Decision example

> "We have confirmed API latency and database connection wait are elevated. Kafka lag is increasing, but we have not yet confirmed message loss. Increasing pods would raise potential database connections, so I recommend holding scale-out and applying a bounded concurrency cap while the database owner checks connection headroom. The transfer team will verify unknown outcomes by idempotency key. We will review latency, pool wait and lag again in five minutes. If DB wait falls but API latency remains high, we will move to query-level diagnosis."

This update gives a decision, evidence, owners, mitigation and revisit trigger without assigning blame.

## 7. Communicating during an incident

Use SBAR for operational updates:
- Situation — what is happening now?
- Background — what changed and what is affected?
- Assessment — what is confirmed, what is suspected and what is unknown?
- Recommendation — what action is being taken, by whom and when is the next update?

A useful update includes:
- severity and customer/business impact;
- affected services and time window;
- known facts and explicitly labelled unknowns;
- mitigation and risk of the mitigation;
- action owner and next update time;
- whether payment/transfer outcomes are known, pending or require reconciliation.

Never speculate about financial impact or claim that transactions are safe until the relevant state has been verified. Do not expose customer data in incident channels or logs.

## 8. Blameless review and corrective action

A blameless review is not a no-accountability review. It examines how system design, incentives, controls, dependencies and operational conditions combined to produce the incident.

Include:
1. Customer/business impact and duration.
2. Timeline of detection, decisions, mitigation and recovery.
3. What worked and what delayed diagnosis.
4. Contributing technical and organisational conditions.
5. Detection and prevention gaps.
6. Corrective actions with one DRI, due date, priority and verification evidence.
7. Follow-up review to confirm actions reduced risk.

Avoid actions such as "be more careful" or "improve monitoring." Prefer verifiable work such as "alert when oldest outbox event age exceeds the agreed threshold for five minutes; test alert delivery in a failure drill."

## 9. Practical exercise — lead a simulated incident

Work through this synthetic event:

A transfer API has rising timeouts, the Kafka consumer is unavailable, the outbox backlog is growing, and a database failover has just completed.

Prepare:
1. Incident severity and customer/business impact statement.
2. Named IC, Technical Lead, Communications Lead and Scribe.
3. Three hypotheses with evidence and a falsifying test for each.
4. One immediate reversible mitigation and its risk.
5. A 60-second SBAR update for engineering and a BLUF update for executives.
6. A decision log with owner, deadline and revisit trigger.
7. Recovery verification criteria for API health, outbox age, consumer lag, transfer outcomes and reconciliation.
8. Three corrective actions with DRI, due date and measurable verification.

### Evaluation rubric

Score each item from 1 (needs work) to 5 (consistently clear):

| Dimension | Observable evidence |
|---|---|
| Conflict handling | Challenges ideas without blame or personal attribution |
| Decision quality | Facts, assumptions, options and revisit triggers are explicit |
| Incident leadership | Roles, priorities and update cadence are clear |
| Financial safety | Unknown transfer outcomes are handled by stable idempotency identity |
| Communication | Stakeholder updates are concise, accurate and audience-appropriate |
| Recovery verification | Customer outcome, backlog and data integrity are checked |
| Accountability | Corrective actions have one DRI and measurable evidence |

## 10. Senior interview answer

**Question: How do you lead a production incident when the root cause is unknown and several teams disagree on the mitigation?**

"I first establish incident roles and the shared goal: protect customers and financial correctness while restoring service. I separate confirmed facts from hypotheses, assign owners to test each hypothesis and set a clear update cadence. I listen to the teams' constraints, compare mitigations by blast radius and reversibility, and choose the safest action that can be verified quickly. I record the decision, owner and trigger for revisiting it. I communicate impact and unknowns without speculation. After recovery, I verify transaction outcomes and backlog, then run a blameless review with measurable corrective actions."

## 11. Follow-up questions

1. What do you do when the incident commander and technical lead disagree on a mitigation?
2. When should you disable a feature versus roll back the entire release?
3. How do you communicate an unknown payment outcome to executives and customers?
4. How do you decide whether to scale application pods when the database is saturated?
5. What makes a post-incident action measurable and verifiable?
6. How do you prevent an incident review from becoming a blame exercise?
7. When is escalation necessary, and what evidence should accompany it?

## 12. Daily practice — 10 minutes

- 2 minutes: state the incident impact and known/unknown facts.
- 2 minutes: identify roles and decision owner.
- 2 minutes: compare two mitigations by blast radius and reversibility.
- 2 minutes: deliver a concise SBAR update.
- 2 minutes: record a decision, owner and revisit trigger.

## 13. Completion checklist

- [ ] I can separate task, process and relationship conflict.
- [ ] I use HEAR and FACT before escalating disagreement.
- [ ] I can make a reversible decision with incomplete information.
- [ ] I can assign incident roles and establish a communication cadence.
- [ ] I can communicate financial uncertainty without speculation.
- [ ] I verify service recovery, transaction outcomes and backlog.
- [ ] I can run a blameless review with measurable corrective actions.
