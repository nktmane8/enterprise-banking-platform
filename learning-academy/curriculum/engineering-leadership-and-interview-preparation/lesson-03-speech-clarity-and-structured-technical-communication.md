# Lesson 03 — Speech Clarity and Structured Technical Communication

> **Track:** Engineering Leadership & Communication  
> **Focus:** Explain technical information so the listener can understand the point, reasoning, impact and requested action.  
> **Practice time:** 20 minutes.  
> **Status:** Lesson content authored; practice completion is learner-owned.

## 1. Learning outcomes

By the end of this lesson, you should be able to:

- State the main message before adding implementation detail.
- Explain a technical issue in a logical sequence without jumping between unrelated facts.
- Adjust depth for engineers, product partners, managers and executives.
- Separate facts, assumptions, impact, options and recommendations.
- Give a concise spoken update and then expand only when the audience needs it.
- Handle a follow-up question without losing the original message.

Speech clarity is not about speaking quickly or using impressive vocabulary. It is about making the listener's next decision easier.

## 2. The clarity model

Use this sequence when explaining a technical topic:

1. **Point:** What is the most important message?
2. **Context:** What happened or what problem are we solving?
3. **Reasoning:** What evidence and constraints support the conclusion?
4. **Action:** What should happen next, who owns it and when?

A listener should be able to repeat your main point after the first 20–30 seconds.

### Example: unclear versus clear

**Unclear**

> We have some issues with the transfer API. There are a few things around the database and Kafka, and the team is checking the retries. We also need to look at the logs because sometimes the request takes more time.

Problems:
- The impact is not stated.
- Facts and hypotheses are mixed.
- The listener does not know what decision is required.
- The explanation jumps between components.

**Clear**

> Transfer API p99 latency has increased from 300 ms to 2.4 seconds, and the database connection pool is near saturation. The current evidence points to database wait time, not Kafka publishing. I recommend temporarily limiting concurrent transfer processing while we inspect slow queries and lock waits. We will review the impact in 15 minutes and remove the limit only after the pool and latency recover.

The clear version gives the impact, evidence, recommendation and next checkpoint.

## 3. Communication frameworks

Choose a framework based on the purpose. Do not force every conversation into the same template.

### PREP — explain an opinion or recommendation

- **P — Point:** State your position.
- **R — Reason:** Explain why.
- **E — Example/Evidence:** Give one concrete example or measurement.
- **P — Point:** Restate the recommendation or conclusion.

Example:

> I recommend keeping the transfer workflow in the modular monolith for this phase. Extracting a service now would add network failure and operational complexity without a proven scaling boundary. The transfer, idempotency and ledger changes currently share one database transaction. We should first measure contention and define ownership boundaries; extract only when independent scaling or ownership justifies it.

### BLUF — give an executive or stakeholder update

- **Bottom line:** The conclusion first.
- **Supporting facts:** Two or three important facts.
- **Decision/ask:** What approval, action or awareness is required.

Example:

> Bottom line: the release is at risk because the database migration has not passed PostgreSQL integration tests. Unit tests pass, but they do not validate the migration against PostgreSQL. I recommend holding the release candidate until the migration test passes; the platform team owns the rerun and will report by 16:00.

### SBAR — communicate an incident

- **Situation:** What is happening now?
- **Background:** What changed or matters?
- **Assessment:** What is the impact and what does the evidence suggest?
- **Recommendation:** What action is required now?

Example:

> Situation: transfer requests are timing out for a subset of synthetic test traffic. Background: the issue started after the database connection limit was reduced. Assessment: request queues are growing while active database sessions are saturated; we have not established whether any timed-out operation committed. Recommendation: stop blind retries, preserve idempotency keys, inspect durable transfer states, and restore capacity only within the database's safe connection budget.

### FACT — communicate a decision with uncertainty

- **Facts:** What is verified?
- **Assumptions:** What is not yet verified?
- **Choice:** What action are you recommending?
- **Trigger:** What evidence would change the decision?

Example:

> Facts: the consumer lag is increasing and the database is healthy. Assumptions: the consumer handler is blocked on an external dependency; traces are still being collected. Choice: reduce intake and scale consumers only within the downstream concurrency limit. Trigger: if traces show the handler is CPU-bound instead, we will profile the code path before changing concurrency.

## 4. Explain at the right level

Keep the conclusion stable; change the depth.

| Audience | Lead with | Add only when useful |
|---|---|---|
| Engineer | Failure mechanism, code path, evidence | Thread dump, query plan, retry policy, transaction boundary |
| Tech lead | Customer/business impact, options, risk | Dependencies, ownership, delivery sequence |
| Product partner | User impact, current behaviour, next update | Product constraints and safe alternatives |
| Executive | Outcome, risk, recommendation, decision needed | Cost, timeline, residual risk and trigger |
| Operations/SRE | Symptoms, scope, mitigation, recovery signal | Dashboards, runbook, saturation and rollback details |

Avoid unexplained acronyms. If you use a term such as idempotency, define it once in plain language: repeating the same logical request must not create a second financial effect.

## 5. Common clarity failures

- **Starting with implementation:** explain why the listener should care before describing classes and methods.
- **Too many details:** group evidence into two or three points; keep the rest for follow-up.
- **Unsupported certainty:** distinguish verified facts from hypotheses.
- **Passive ownership:** say who will do what and by when.
- **Long sentences:** one sentence should usually carry one main idea.
- **Jargon stacking:** use a plain-language explanation before the technical term.
- **No conclusion:** finish with the decision, next action or explicit open question.
- **Over-explaining under pressure:** pause, state the point, then add only the evidence needed.

## 6. A repeatable 60-second explanation

Use this structure for a design review or incident update:

- First 10 seconds: state the point and impact.
- Next 20 seconds: give the strongest evidence and one important constraint.
- Next 20 seconds: explain the recommendation and its trade-off.
- Final 10 seconds: state the owner, next action and checkpoint.

If the listener asks for more detail, expand the relevant part. Do not restart the explanation from the beginning.

## 7. Practice scenario — slow transfer API

You are the technical lead for a simulated banking platform. During a peak test:

- transfer API p99 latency rises from 300 ms to 2.4 seconds;
- database connection pool usage reaches 95%;
- Kafka consumer lag is increasing;
- no evidence yet proves whether the consumer lag caused the API slowdown;
- some clients retry after timeouts.

Your task is to deliver a 60-second update to an engineering manager.

### First attempt

Record or write your own 60-second response. Do not read the model answer first. Include:
- verified facts;
- what remains unknown;
- immediate safe action;
- owner and next checkpoint.

### Improved example response

> The transfer API is degraded: p99 latency is 2.4 seconds compared with a 300 ms baseline, and database connection usage is at 95%. We have not yet proved that Kafka lag is the cause, so I will not treat it as the primary failure without trace evidence. I recommend reducing incoming concurrency to protect the database, keeping retries on the same idempotency key, and checking connection-pool waits, slow queries and consumer dependency latency in parallel. The API and database owners will report findings in 15 minutes. We will restore traffic gradually when database saturation and p99 return to the agreed thresholds.

Why this is stronger:
- It leads with impact.
- It separates facts from an unproven cause.
- It protects financial correctness by retaining the same idempotency identity.
- It assigns work and a checkpoint.
- It avoids claiming recovery before evidence exists.

## 8. Evaluation rubric

Score each dimension from 1 to 5.

| Dimension | 1 — Needs work | 3 — Effective | 5 — Leadership-ready |
|---|---|---|---|
| Main point | Hidden or unclear | Clear after context | Clear in the opening sentence |
| Structure | Jumps between topics | Mostly logical | Point, evidence, choice and action are easy to follow |
| Evidence | Opinions presented as facts | Some evidence | Facts and assumptions are explicitly separated |
| Audience fit | Too much or too little detail | Mostly appropriate | Depth is precisely adapted |
| Language | Long, vague or jargon-heavy | Understandable | Concise, plain and technically accurate |
| Ownership | No next step | Action identified | Owner, timing and success signal are explicit |

**Target:** at least 4 in every dimension. If a score is below 4, repeat the explanation with one specific improvement.

## 9. Senior interview perspective

**Question: How do you explain a complex production issue to senior stakeholders?**

**Developer answer:** I start with the observed symptom and scope, then use traces, metrics and logs to identify the slow boundary. I separate confirmed evidence from hypotheses and avoid naming a root cause before the data supports it. I explain the immediate mitigation, the technical investigation and the test that will validate recovery.

**Lead answer:** I use BLUF for the stakeholder update and SBAR for incident coordination. I state business impact, current risk, recommendation, owner and next checkpoint. I keep detailed implementation evidence available for engineering teams, but I do not overload executives with low-level detail. I communicate uncertainty explicitly, preserve safe financial behaviour and update the recommendation when new evidence changes the assessment.

### Follow-up questions

1. **What if an executive interrupts and asks for the answer immediately?**  
   Give the bottom line and the decision needed in one or two sentences, then offer the evidence if they want it.

2. **How do you communicate when the root cause is unknown?**  
   State what is verified, what is still a hypothesis, what is being done to reduce risk and when the next update will arrive.

3. **How do you avoid sounding uncertain when you do not know the answer?**  
   Be confident about the evidence and the next investigation step, not about an unverified conclusion.

4. **How do you handle disagreement in a design review?**  
   Restate the shared outcome, compare options against explicit constraints, make trade-offs visible and record the decision and revisit trigger.

## 10. Daily 20-minute practice

- **5 minutes — simplify:** explain one technical concept in plain English without losing correctness.
- **5 minutes — structure:** answer using PREP, BLUF, SBAR or FACT.
- **5 minutes — speak:** deliver the answer aloud, record it if appropriate, and remove repeated phrases.
- **5 minutes — review:** score yourself with the rubric and rewrite the weakest sentence.

Use one scenario per practice session. Do not try to improve every communication dimension at once.

## 11. Reflection and completion checklist

- [ ] I can state the main point in one sentence.
- [ ] I can explain the same issue to an engineer and an executive without changing the facts.
- [ ] I can separate verified facts from assumptions.
- [ ] I can choose PREP, BLUF, SBAR or FACT based on the communication goal.
- [ ] I can state an owner, next action and checkpoint.
- [ ] I completed one 60-second practice response and scored it.

**Reflection:** Which sentence in your first attempt was hardest to understand? Rewrite it using fewer words and stronger evidence.

**Completion criteria:** demonstrate one clear 60-second technical update, score at least 4/5 in every rubric dimension, and explain why the chosen communication framework fits the audience and situation.
