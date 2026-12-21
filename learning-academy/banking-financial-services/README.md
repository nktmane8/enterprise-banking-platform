# Banking and Financial Services (BFS) Academy

This track teaches the **business and domain of Banking and Financial Services**. Here, BFS never means Breadth-First Search. Data Structures and Algorithms is a separate track under `learning-academy/dsa/`.

## How to study each concept

For every module, learn in this order:

1. **What it is** — plain-language meaning and business purpose.
2. **Why it exists** — customer, bank, regulator and ecosystem problem.
3. **Who uses it** — customer, branch, operations, risk, finance, treasury, merchant, partner or regulator.
4. **How it works** — lifecycle, actors, business rules, money movement and information flow.
5. **Real banking example** — an end-to-end scenario with sample values and journal impact.
6. **Technology mapping** — domain model, APIs, events, database, ledger, security and integration.
7. **Failure and controls** — fraud, duplicate requests, timeout, reversal, reconciliation, audit and operational handling.
8. **Implementation lab** — implement a safe simulation in the platform with unit tests first.
9. **Interview preparation** — explain the business process, design choices, trade-offs and production incidents.

Each concept page must link to authoritative source material. Regulatory requirements and scheme rules are version-sensitive; verify the current official circular/specification before implementing them. External links are learning references, not legal advice.

## Curriculum map

### A. Financial system and banking foundations
- [01. Introduction to banking and the financial system](01-banking-foundations.md)
- [02. Customer onboarding and KYC](02-customer-onboarding-and-kyc.md)
- [03. Transfer requests and idempotency foundations](03-transfer-idempotency-foundations.md)
- [04. Transfer lifecycle and payment outcomes](04-transfer-lifecycle-and-payment-outcomes.md)
- [05. Chart of accounts and double-entry ledger posting](05-chart-of-accounts-and-ledger-posting.md)
- [06. Durable transfer lifecycle persistence](06-durable-transfer-lifecycle.md)
- [07. Append-only ledger journal persistence](07-append-only-ledger-persistence.md)
- [08. Atomic internal transfer orchestration](08-atomic-transfer-orchestration.md)
- [09. Outbox, inbox and ledger reconciliation](09-outbox-inbox-reconciliation.md)
- [10. Internal transfer REST API and authenticated command boundary](10-internal-transfer-rest-api.md)
- [11A. Transactional, append-only ledger posting](11-transactional-ledger-posting.md)
- [11B. Webhook subscriptions and event contracts](11-webhook-subscriptions-and-event-contracts.md)

> The two legacy filenames retain the `11-` prefix, but their learner-facing sequence labels are 11A and 11B. Stable registry IDs and paths are unchanged.
- Banking history, evolution, purpose and economic role
- Financial system: institutions, markets, instruments, infrastructure and regulators
- Commercial banks, small finance banks, payments banks, cooperative banks, RRBs, NBFCs and fintechs
- Central banking, monetary policy, liquidity and financial stability
- RBI roles: regulation, supervision, currency, payment systems and lender-of-last-resort concepts
- Banking business models: retail, corporate, wholesale, investment and transaction banking
- Bank stakeholders, operating model, branches, digital channels and banking operations

### B. Customers, onboarding and compliance
- Customer types: individual, joint, minor, sole proprietor, partnership, company, trust and institutional
- CIF/customer master, party model, relationships, householding and duplicate detection
- Customer onboarding, account opening and lifecycle
- KYC, CDD, EDD, beneficial ownership, PEP and sanctions screening
- AML/CFT, suspicious transaction monitoring, reporting and record retention
- CKYC, PAN, Aadhaar use constraints, V-CIP and consent/privacy
- FATCA/CRS, tax residency and regulatory declarations
- Risk rating, periodic review, customer due diligence refresh and account restrictions

### C. Deposit and account products
- Savings, current, salary, basic savings, minor and NRI accounts
- Fixed/term deposits, recurring deposits, sweep and overdraft facilities
- CASA, deposit pricing, interest accrual, compounding, payout and TDS concepts
- Account opening, funding, activation, freeze, lien, dormancy, reactivation and closure
- Available, ledger, cleared and hold balances
- Nomination, joint operating instructions, mandates and power of attorney
- Cheques, CTS, stop payment, return and clearing
- Statements, passbooks, advices and certificates

### D. Lending and credit
- Secured/unsecured lending; retail, home, auto, education, personal, MSME and corporate loans
- Loan origination, application, underwriting, bureau, scorecards and policy rules
- Collateral, valuation, LTV, FOIR/DTI, guarantor and covenants
- Sanction, agreement, disbursement and repayment schedule
- Principal, interest, fees, amortization, EMI and prepayment
- Fixed/floating rates, benchmark and reset
- Delinquency, DPD, SMA, NPA, provisioning and write-off concepts
- Collections, recovery, restructuring, settlement and foreclosure
- Loan servicing, accrual, suspense and reconciliation

### E. Payments, transfers and settlement
- Payment rails, instruments, channels, participants and clearing vs settlement
- Intra-bank and inter-bank transfers
- NEFT, RTGS, IMPS, UPI, NACH, AePS, APBS, BBPS and NETC
- Payment initiation, authentication, routing, authorization, processing and confirmation
- Beneficiary validation, limits, risk checks and transaction monitoring
- Switches, issuer, acquirer, remitter, beneficiary, sponsor bank and settlement bank
- Clearing files, settlement cycles, prefunding, net/gross settlement and finality
- Timeouts, pending/unknown outcomes, duplicate requests, retries, reversals and returns
- Reconciliation, dispute handling, failed transactions and customer communication

### F. Cards and merchant acquiring
- Debit, credit, prepaid and virtual cards
- Card lifecycle, issuance, activation, PIN, controls and hotlisting
- PAN/token, CVV, expiry, EMV, NFC and tokenization (never store sensitive authentication data)
- Authorization, clearing, presentment, settlement and chargebacks
- Issuer, acquirer, network, processor, gateway, terminal, merchant and POS
- Interchange, MDR, fees, refunds, voids and reversals
- 3-D Secure, PCI DSS concepts, fraud controls and dispute reason codes

### G. Ledger, accounting, treasury and finance
- Accounting equation, chart of accounts, GL, sub-ledger and control accounts
- Double-entry bookkeeping, debit/credit by account type
- Journal, posting date, value date, business date and cut-off
- Accruals, deferrals, interest, fees, tax and suspense accounts
- Customer balance vs bank GL balance
- Settlement accounts, nostro/vostro and inter-bank positions
- Liquidity, ALM, cash management, funding and treasury basics
- Trial balance, P&L, balance sheet and financial close
- Reconciliation, breaks, adjustments, audit trail and maker-checker

### H. Wealth, insurance, pensions and adjacent BFS
- Mutual funds, securities, demat, brokerage and investment distribution
- Insurance products, premiums, claims and bancassurance
- Pension/NPS, retirement products and annuity basics
- NBFC, microfinance, leasing and digital lending
- Wealth management, advisory suitability and customer disclosures
- Regulatory perimeter: RBI, SEBI, IRDAI and PFRDA

### I. Digital banking, channels and customer experience
- Internet/mobile banking, branch, ATM, call centre and assisted banking
- Authentication, authorization, MFA, device binding and session management
- Open banking, consent, APIs, account aggregation and ecosystem integrations
- Alerts, statements, service requests, complaints and grievance redressal
- Accessibility, localization, uptime and customer communication

### J. Risk, fraud, security and governance
- Credit, market, liquidity, operational, conduct and model risk
- Fraud typologies: account takeover, mule accounts, social engineering, card and payment fraud
- Transaction monitoring, velocity rules, device intelligence and graph risk
- Operational risk, incident management, BCP/DR and cyber resilience
- Data classification, privacy, retention, encryption, access control and audit
- Outsourcing/third-party risk, cloud governance and change management
- Consumer protection, complaints and ombudsman framework

### K. Banking technology and architecture
- Core banking system (CBS), product processor, channel, switch and payment hub
- Customer/party, account, deposit, loan, card, payment and ledger domains
- Product configuration, parameterization and business rules
- Real-time vs batch, online vs offline, synchronous vs asynchronous processing
- ISO 8583, ISO 20022, file-based integration, APIs and message contracts
- Idempotency, ledger posting, outbox/inbox, saga and reconciliation
- [Kafka outbox/inbox transport implementation](../messaging/lesson-01-kafka-outbox-inbox-integration.md)
- Data warehouse, regulatory reporting, MIS, audit and data lineage
- Core modernization, modular monolith, microservices and legacy integration

## Official and authoritative reference library

| Subject | Reference |
|---|---|
| Indian banking products, account types and payment modes | [Department of Financial Services — Banking](https://www.financialservices.gov.in/banking) |
| Banking introduction and financial literacy | [RBI — Financial Literacy for School Children (PDF)](https://www.rbi.org.in/commonman/English/content/01SCHOOL20042018.pdf) |
| Payment and settlement systems FAQs | [RBI — Payment and Settlement Systems](https://www.rbi.org.in/scripts/FS_FAQs.aspx?Id=60&fn=9) |
| NEFT rules and FAQs | [RBI — NEFT FAQ](https://www.rbi.org.in/commonman/Upload/English/FAQs/PDFs/FAQNEFT20112026.pdf) |
| Payment-system overview and regulatory material | [RBI — Payment Systems](https://www.rbi.org.in/Scripts/PaymentSystems.aspx) |
| UPI, IMPS, NACH, BBPS and other retail payment products | [NPCI — Products](https://www.npci.org.in/what-we-do) |
| IMPS product and operating overview | [NPCI — IMPS](https://www.npci.org.in/product/IMPS) |
| Financial markets and investor education | [SEBI Investor Education](https://investor.sebi.gov.in/) |
| Insurance regulation and consumer information | [IRDAI](https://irdai.gov.in/) |
| Pension regulation and NPS | [PFRDA](https://www.pfrda.org.in/) |
| International banking supervision standards | [Basel Committee on Banking Supervision](https://www.bis.org/bcbs/) |
| Financial crime standards | [FATF Recommendations](https://www.fatf-gafi.org/en/topics/fatf-recommendations.html) |
| Card security standards | [PCI Security Standards Council](https://www.pcisecuritystandards.org/) |
| Financial messaging standards | [ISO 20022](https://www.iso20022.org/) |

## Platform implementation mapping

| BFS concept | Platform capability |
|---|---|
| Customer and KYC | Customer, Identity and Compliance modules |
| Deposit accounts | Account and Deposit modules |
| Accounting and ledger | Ledger and Reconciliation modules |
| Payments and transfers | Beneficiary, Transfer and Payment modules |
| Bill payments | BBPS simulator |
| Cards | Card lifecycle and card transaction simulator |
| Lending | Loan origination and servicing simulator |
| Rewards and offers | Rewards, Campaign and Product modules |
| Risk and fraud | Fraud, Audit and Monitoring modules |
| Digital channels | React phone-banking application and REST APIs |
| Regulatory and management reporting | Reporting and Audit modules |

## Learning quality gate

A concept is not complete just because a page exists. It must include business purpose, actors, lifecycle, terminology, realistic example, controls, failure scenarios, authoritative links, implementation mapping, exercises and interview questions. Keep regulatory details dated and sourced. Use synthetic examples only.

## Registry and traceability

See the [149-row skills-matrix crosswalk](../SKILLS_MATRIX_CROSSWALK.csv), [canonical lesson registry](../LESSON_REGISTRY.md), [authoritative references/version baseline](../REFERENCES_AND_VERSION_BASELINE.md) and [implementation evidence map](../IMPLEMENTATION_EVIDENCE_MAP.md). Regulatory and scheme rules must be checked against current official sources and dated in each lesson. This index does not imply that planned products or payment rails are implemented.
