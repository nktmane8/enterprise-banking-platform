# Lesson 05 — Stakeholder Communication, Active Listening and Influencing Without Authority

> **Track:** Engineering Leadership & Interview Preparation
> **Status:** Authored for review
> **Prerequisite:** Lessons 02–04 — ownership/confidence, speech clarity, voice impact and presentation delivery

## Learning outcomes

By the end of this lesson, you should be able to:
- Identify stakeholders, their goals, decision rights, concerns and information needs.
- Listen for the underlying constraint instead of preparing a reply while someone is speaking.
- Influence a decision using evidence, options, risk and a clear ask rather than title or pressure.
- Resolve cross-team dependencies with explicit ownership, dates and escalation triggers.
- Communicate disagreement respectfully and document the decision.
- Build alignment without assuming that agreement means everyone has identical preferences.

## 1. Stakeholder communication is an engineering skill

A stakeholder is anyone who can affect, is affected by, or must approve a technical or delivery outcome. In a banking platform, stakeholders can include:
- Product: customer outcome, scope, priority and release timing.
- Operations/SRE: supportability, alerting, rollback and on-call impact.
- Security/risk/compliance: authorization, data handling, audit and control evidence.
- Database/platform teams: capacity, schema ownership, connection limits and change windows.
- Engineering teams: API contracts, ownership, dependencies and implementation effort.
- Business/finance: settlement, reconciliation, reporting and financial correctness.

Do not send every stakeholder the same technical detail. Share the same facts, but tailor the depth and requested decision to their responsibility.

## 2. Active listening — the HEAR loop

Use HEAR during design reviews, incident calls and delivery discussions:

- **H — Hold the response:** do not interrupt or draft a rebuttal while the other person is speaking.
- **E — Explore the concern:** ask one open question to uncover the real constraint.
- **A — Acknowledge and paraphrase:** repeat the concern in neutral language and ask whether you understood correctly.
- **R — Respond with evidence:** provide the relevant facts, options, trade-offs and next action.

Useful questions:
- "What is the operational risk you are most concerned about?"
- "Which constraint makes this date important?"
- "What evidence would change your recommendation?"
- "Is the concern about correctness, capacity, supportability or delivery risk?"
- "What decision do you need from engineering today?"

Listening does not mean agreeing. It means accurately understanding the concern before deciding.

## 3. Stakeholder map and decision rights

Before a cross-team change, identify:
1. Decision owner — who makes the final decision?
2. Accountable owner — who is responsible for the outcome?
3. Contributors — who supplies expertise or implements part of the change?
4. Informed stakeholders — who needs updates but does not approve the design?
5. Escalation owner — who resolves a blocked decision or priority conflict?

Use RACI as a discussion aid, not as a substitute for named ownership:
- Responsible: performs the work.
- Accountable: owns the result and decision.
- Consulted: provides input before the decision.
- Informed: receives the decision and status.

Avoid assigning multiple Accountable owners to one deliverable. Name one directly responsible individual (DRI) for each action.

## 4. Influence without authority

Influence is the ability to help a group make a better decision when you do not control every team or priority. Use this sequence:

1. **Start with the shared outcome:** customer impact, financial correctness, risk reduction or delivery predictability.
2. **Make the evidence visible:** metrics, logs, test results, capacity assumptions, incident history or documented constraints.
3. **Offer options:** include a lower-cost or lower-risk alternative, not only your preferred design.
4. **Explain trade-offs:** latency vs consistency, delivery speed vs control, local simplicity vs operational cost.
5. **Make a specific ask:** decision, owner, deadline and information needed.
6. **Close the loop:** record the decision, assumptions, follow-up actions and revisit trigger.

Do not use hierarchy, repeated escalation or selective evidence to force agreement. Escalate a risk when the decision owner cannot resolve it within the agreed time or when a safety/control boundary is at risk.

## 5. Engineering scenario — database capacity versus application scale

**Scenario:** A payments API is slow during a load exercise. The application team wants to increase pod count. The database team warns that connection capacity is already saturated. Product wants a recovery estimate.

A poor message says: "The database team is blocking scaling. We need more pods."

A stronger cross-team update:

> "The API latency increase is confirmed in the synthetic load run. The application pool is waiting for database connections, and adding pods would increase the number of potential database connections. I propose we hold scale-out, cap non-critical concurrency and compare connection acquisition time with query execution time. The database owner will confirm safe connection headroom; the application owner will test a bounded concurrency setting. We will review the evidence together in 20 minutes and then decide whether to scale, tune the query or reduce load."

The update:
- avoids blame;
- separates observed facts from assumptions;
- offers a reversible mitigation;
- assigns owners;
- gives a decision time.

## 6. Handling disagreement and negotiation

Use the **FACT** framework from the leadership track:
- Facts — what is known and observable?
- Assumptions — what is being inferred?
- Choice — what options and trade-offs exist?
- Trigger — what evidence or condition would make us revisit the choice?

When you disagree:
1. State the shared goal.
2. Describe the concern without attributing motive.
3. Present evidence and uncertainty.
4. Ask the other person to explain the constraint.
5. Compare options against agreed criteria.
6. Record the decision and conditions for review.

Example:

> "I agree that we need to protect the release date. My concern is that the current retry policy can amplify load during a database incident. We can either keep the date and reduce scope to the tested path, or keep the scope and move the release until retry and idempotency tests pass. I recommend the first option. If the failure-injection test passes by Thursday, we can reconsider the full scope."

## 7. Communication artifacts that create alignment

For decisions with cross-team impact, use a short written record:
- Context and desired outcome.
- Decision owner and DRI.
- Facts, assumptions and constraints.
- Options considered and why one was selected.
- Risks, controls and rollback.
- Action, owner and due date.
- Revisit trigger and next review.

For a meeting:
- send the decision question and required pre-reading in advance;
- time-box discussion;
- capture unresolved questions separately from decisions;
- repeat the decision and owner before closing;
- publish notes promptly.

A decision log or ADR is useful for durable technical choices. A task tracker is better for actions. Do not use a meeting transcript as the only record of ownership.

## 8. Practical exercise — align three teams

Use this synthetic case:

A transfer service requires a new ledger index. The database team is concerned about lock contention, operations wants a rollback plan, and product wants the change in the next release.

Prepare:
1. A stakeholder map with decision owner, DRI, contributors and informed groups.
2. Three questions you would ask before proposing a solution.
3. Two implementation options and their correctness, performance and operational trade-offs.
4. A 90-second verbal recommendation.
5. A written decision summary with owner, due date and revisit trigger.

Then role-play a challenge: the database owner rejects your first proposal. Use HEAR before responding with evidence.

### Evaluation rubric

Score each item from 1 (needs work) to 5 (consistently clear):

| Dimension | Observable evidence |
|---|---|
| Stakeholder awareness | Decision rights and information needs are explicit |
| Listening | Concern is paraphrased accurately before responding |
| Evidence | Facts, assumptions and hypotheses are separated |
| Influence | Options and trade-offs are compared against shared goals |
| Ownership | Every action has one DRI and a due date |
| Disagreement | Challenge is direct, respectful and non-personal |
| Closure | Decision, open questions and revisit trigger are recorded |

## 9. Senior interview answer

**Question: How do you influence another team when you do not have authority over them?**

"I begin by aligning on the shared outcome and understanding the other team's constraints. I listen first, paraphrase the concern and validate the facts. Then I present a small number of options with evidence, trade-offs, risks and reversibility. I make a specific ask and identify the decision owner and DRI. If we disagree, I document the assumptions and the trigger that would cause us to revisit the decision. I escalate only when a time-bound dependency remains blocked or a correctness/security boundary is at risk. This approach preserves trust while keeping delivery accountable."

## 10. Follow-up questions

1. What would you do if a stakeholder repeatedly changes requirements after an agreement?
2. How do you influence a platform team that has a different priority?
3. How do you communicate a technical risk to a non-technical executive?
4. When should you escalate a disagreement, and what evidence should accompany it?
5. How do you distinguish consensus from a decision that simply has an accountable owner?
6. How would you rebuild trust after your team misses a cross-team commitment?

## 11. Daily practice — 10 minutes

- 2 minutes: identify the decision owner and DRI for one current task.
- 2 minutes: write the other stakeholder's likely concern in neutral language.
- 2 minutes: prepare one open question and one paraphrase.
- 2 minutes: state two options and their trade-offs.
- 2 minutes: write the ask, owner, due date and revisit trigger.

## 12. Completion checklist

- [ ] I can map stakeholders and decision rights for a cross-team change.
- [ ] I use HEAR before defending my proposal.
- [ ] I can influence with evidence and options rather than authority.
- [ ] I can disagree without assigning blame or motive.
- [ ] I assign one DRI to each action and record a revisit trigger.
- [ ] I can deliver a concise engineering recommendation and a written decision summary.

**Reflection:** Which stakeholder concern did you initially underestimate? What question would have revealed it earlier?
