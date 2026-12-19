# BFS 02 — Customer Onboarding and KYC

## Learning outcomes
Explain the onboarding journey, distinguish identity verification from customer due diligence, identify participants and controls, model lifecycle states, and handle failures without treating KYC as a one-time checkbox.

## 1. Why onboarding exists
A person requests a savings account. The bank must establish the customer's identity, understand the nature and purpose of the relationship, perform applicable checks, assess risk, record evidence and decisions, and activate only products for which required controls have passed.

Onboarding is broader than a form submission. An application may be drafted, submitted, under review, awaiting information, approved, rejected or cancelled.

**Regulatory caution:** requirements depend on jurisdiction, institution type, customer category, product, risk and current regulation. This lesson teaches the domain model, not legal advice. Do not hard-code universal document lists, thresholds or review periods.

## 2. Who participates?

| Participant | Responsibility |
|---|---|
| Applicant / customer | Supplies information, evidence and required consent |
| Branch or digital channel | Captures the application |
| Onboarding workflow | Coordinates steps and durable state |
| KYC operations | Reviews evidence and exceptions |
| Compliance | Owns controls, escalations and oversight |
| Risk / screening systems | Provide screening and risk outcomes |
| Customer master / CIF | Maintains the customer identity record |
| Account / product service | Opens products after approval |
| Audit | Retains evidence of actions and decisions |

A customer may own multiple products. Avoid creating a new customer identity for every account application. Use a customer/party master and explicit relationships.

## 3. Identity verification and due diligence

- **Identity verification:** checks whether the claimed identity is supported by permitted, reliable evidence.
- **Customer due diligence (CDD):** understands the customer and the nature and purpose of the relationship, and applies required checks.
- **Enhanced due diligence (EDD):** additional scrutiny where applicable rules or risk assessment require it.
- **Ongoing monitoring:** reviews activity and customer information over the relationship lifecycle.
- **Periodic review:** refreshes due-diligence information according to applicable rules and risk.
- **Beneficial ownership:** identifies natural persons who ultimately own or control a legal-entity customer, where required.
- **PEP and sanctions screening:** checks relevant lists and risk categories under applicable policy and law.

Keep policy rules versioned and configurable, with compliance ownership. A software engineer should not invent regulatory thresholds.

## 4. Customer and relationship model

Examples of customer types include an individual, joint account holders, a minor represented by a guardian, sole proprietor, partnership, company and trust.

Separate these concepts:
- **Party:** a person or legal entity.
- **Customer relationship:** the relationship between a party and the institution.
- **Application:** a request to establish or change a relationship or product.
- **Evidence reference:** metadata and a reference to evidence; avoid storing sensitive sample documents.
- **Due-diligence case:** checks, findings, risk assessment and decision.
- **Account ownership / mandate:** parties and roles on an account.
- **Beneficial owner:** a natural person linked to a legal entity through ownership or control.

A joint account is not two names in a text field. It is an account relationship with multiple parties and explicit operating instructions.

## 5. Example workflow

~~~text
DRAFT -> SUBMITTED -> VALIDATION_PENDING -> SCREENING_PENDING
                                      |
                                      v
                                MANUAL_REVIEW
                                      |
                         +------------+-----------+
                         v            v           v
                      APPROVED   INFORMATION_REQUIRED  REJECTED
                         |
                         v
                  CUSTOMER_CREATED
                         |
                         v
                    PRODUCT_OPENED
~~~

This is an educational state machine, not a universal regulatory workflow. Centralize allowed transitions. Record actor, reason, policy version, correlation ID and timestamp.

A provider timeout is not a negative identity result. Represent it as unavailable or unknown, then retry or route for review according to policy.

## 6. Synthetic example

- Application reference: APP-10042
- Customer type: individual
- Requested product: savings account
- Evidence references: DOC-1 and DOC-2 (synthetic identifiers)
- Identity verification: passed in simulator
- Screening: pending
- Application state: SCREENING_PENDING

The account must not be activated merely because one identity check passed.

## 7. Technology mapping

| Business concept | Platform responsibility |
|---|---|
| Application capture | Customer onboarding API |
| Party and customer master | Customer domain |
| Evidence metadata | KYC evidence domain |
| Verification provider | Isolated integration adapter |
| Screening and risk outcome | Compliance / risk domain |
| Workflow state | Durable state machine |
| Approval | Authorized maker-checker workflow |
| Account opening | Account domain, after approval |
| Evidence trail | Controlled audit records |

Keep external providers behind adapters. The core domain should not depend on a vendor SDK or raw provider response format.

## 8. Failure scenarios and controls

| Scenario | Safe handling |
|---|---|
| Duplicate submission | Idempotency key and business duplicate detection |
| Possible duplicate person | Human review; do not auto-merge solely on fuzzy similarity |
| Provider timeout | Unknown/pending outcome, bounded retry and reconciliation |
| Conflicting evidence | Manual review with reason |
| Screening false positive | Authorized resolution with evidence and audit |
| Unauthorized approval | Role/attribute authorization and maker-checker separation |
| Customer data correction | Versioned change with provenance |
| Policy changes mid-application | Record policy version and controlled re-evaluation rules |
| Account creation failure | Durable workflow state, retry and reconciliation |

Use data minimization, encryption, strict access controls, log masking and retention controls. Never commit real identity documents, PAN, Aadhaar numbers, biometrics, passwords or customer records.

## 9. Practical implementation lab

Do not integrate a real identity provider. Implement a local simulation:

1. Define CustomerType and an OnboardingApplication aggregate.
2. Define explicit states and allowed transitions.
3. Add an EvidenceReference value object using synthetic identifiers.
4. Model outcomes: PASS, FAIL, PENDING, UNAVAILABLE and MANUAL_REVIEW.
5. Implement submission and validation transitions.
6. Write unit tests for valid/invalid transitions, duplicate submission and provider timeout.
7. Prove that an unknown check cannot activate an account.
8. Record audit metadata for every transition.

**Unit tests first.** Do not add persistence, HTTP-provider or messaging integration tests until the domain unit tests pass.

## 10. Interview questions
1. How is KYC different from identity verification?
2. Why should onboarding be a durable workflow?
3. How do you handle a verification timeout?
4. How do you prevent duplicate customer creation without incorrectly merging two people?
5. How would you model joint accounts and beneficial ownership?
6. How do you make policy changes auditable?
7. How do you protect sensitive evidence in logs and test environments?
8. Why should customer creation and account opening be separate responsibilities?

### Suggested answers

1. Identity verification checks evidence for a claimed identity; KYC/CDD also establishes the purpose and nature of the relationship and applies relevant customer, risk and ongoing controls.
2. A durable workflow records state, evidence references, decisions and retries so work survives process restarts, can be audited and does not activate a product after an incomplete check.
3. Treat timeout as unavailable/unknown, not as pass or fail. Retry or enquire with bounded policy, preserve the case state and route unresolved cases for authorized review.
4. Enforce idempotency and unique business identifiers for exact duplicates. Treat similarity as a review signal; never auto-merge people solely because names or attributes look alike.
5. Model parties and explicit, time-aware relationships: account holders/mandates and beneficial owners with roles, provenance and effective dates. Do not encode joint ownership in a free-text field.
6. Record the policy version, evidence references, decision, reason, actor and timestamp. Define controlled re-evaluation when policy changes rather than silently rewriting prior decisions.
7. Minimize collected data, encrypt and restrict evidence access, mask logs, use synthetic fixtures and prevent sensitive payloads from entering diagnostics or shared test systems.
8. A customer can hold multiple products and has a lifecycle distinct from each account. Keep identity/customer master ownership separate from product opening, and open an account only after required approvals.

## 11. Authoritative learning references
Consult the current official versions before translating concepts into controls:
- [RBI — Master Direction: Know Your Customer (KYC) Direction, 2016](https://www.rbi.org.in/Scripts/BS_ViewMasDirections.aspx?id=11566)
- [RBI — Notifications and circulars](https://www.rbi.org.in/Scripts/NotificationUser.aspx)
- [Central KYC Records Registry, CERSAI](https://www.ckycindia.in/)
- [UIDAI — Official website](https://uidai.gov.in/)
- [FIU-IND](https://fiuindia.gov.in/)

These are reference entry points. Confirm latest amendments, applicability and institutional policy before implementation.

## Completion checklist
- [ ] Explain the end-to-end onboarding journey.
- [ ] Distinguish identity verification, CDD, EDD and ongoing monitoring.
- [ ] Model individual, joint and legal-entity relationships.
- [ ] Explain why provider timeout is not a failed check.
- [ ] Draw the state machine and identify sensitive-data controls.
- [ ] Complete unit-test design before persistence or provider integration.
