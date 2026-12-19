# BFS 01 — Introduction to Banking and the Financial System

## Learning outcomes

After this lesson, you should be able to:
- Explain what a bank does and why banks exist.
- Distinguish a bank from an NBFC, payment system operator, fintech and financial-market institution.
- Explain the basic flow of deposits, lending, payments and settlement.
- Identify the main participants and regulators in India's financial system.
- Map a banking business capability to a software domain without confusing a business concept with a technical component.

## 1. Start with a simple example

Imagine a customer deposits ₹10,000 into a savings account. The bank records a liability to the customer: the bank owes the customer that deposit, subject to the account terms and applicable law.

The bank may use its funding base to support lending and other permitted activities, while managing liquidity, capital, credit risk, interest-rate risk and regulatory requirements. If the same customer transfers ₹1,000 to another bank, the banks must process the payment instruction and settle the resulting inter-bank obligation through the relevant payment-system arrangement.

This is why banking is not simply CRUD over an account table. It is the controlled movement, safekeeping, lending and accounting of money, supported by trust, regulation, operational controls and financial infrastructure.

## 2. What is a bank?

A bank is a regulated financial institution that conducts banking business under the applicable legal and regulatory framework. Core activities commonly include accepting deposits, providing credit and enabling payments. Exact permitted activities depend on the institution's licence and jurisdiction.

**Example:** a commercial bank may offer savings accounts, current accounts, term deposits, home loans, cards, domestic transfers and digital banking.

**Why it matters to engineers:** a balance shown in a mobile application is only a view of financial records. The system must correctly represent holds, uncleared funds, pending payments, reversals, fees, interest and ledger postings.

Reference: [Department of Financial Services — Banking](https://www.financialservices.gov.in/banking).

## 3. The financial system

The financial system is the network of institutions, markets, instruments, payment and settlement infrastructure, regulators and customers that moves funds and allocates financial resources.

| Participant | Plain-language role | Example |
|---|---|---|
| Depositor / borrower | Supplies funds or seeks credit | Individual or business |
| Bank | Takes deposits, lends and provides banking services within its licence | Commercial bank |
| NBFC | Provides specified financial services under its regulatory framework; not automatically a bank | Finance company |
| Payment system operator | Operates a payment arrangement or network under applicable authorization | NPCI-operated systems |
| Central bank / regulator | Sets rules, supervises entities and supports monetary/financial stability | RBI |
| Market intermediary | Connects investors and financial markets | Broker, mutual fund |
| Insurer / pension provider | Provides risk protection or retirement products | Insurer, pension intermediary |

India's financial-sector regulatory responsibilities are distributed. RBI regulates and supervises banks and has important payment-system and monetary functions; SEBI oversees securities markets; IRDAI oversees insurance; PFRDA oversees the pension sector within their respective mandates.

References: [RBI](https://www.rbi.org.in/), [SEBI](https://www.sebi.gov.in/), [IRDAI](https://irdai.gov.in/), [PFRDA](https://www.pfrda.org.in/).

## 4. Main banking business lines

1. **Retail banking:** services for individuals and small businesses — deposits, cards, personal loans and digital channels.
2. **Corporate banking:** services for companies — working capital, term loans, cash management, trade finance and collections.
3. **Wholesale banking:** large-value institutional funding, liquidity and transaction services.
4. **Transaction banking:** payments, collections, liquidity management and trade-related operational services.
5. **Treasury:** liquidity, funding, investments and management of financial-market exposures.
6. **Digital banking:** customer-facing and partner-facing channels that expose banking capabilities.

These business lines overlap. A single customer can use retail deposits, a card, a loan and digital payments.

## 5. How money and instructions move

A simplified domestic transfer has several distinct stages:

1. Customer enters a beneficiary and amount.
2. Bank authenticates the customer and authorizes the instruction.
3. Bank validates account status, limits, risk and available funds.
4. Payment orchestration selects the appropriate permitted rail.
5. Payment messages are exchanged among the relevant participants.
6. The payment system processes clearing and settlement according to its rules.
7. Banks post appropriate accounting entries and update customer-facing transaction status.
8. Banks reconcile their records against scheme, settlement and partner records.

**Do not collapse these into one status.** A customer request accepted by the bank is not necessarily settled. A network timeout does not prove that the payment failed. A successful API response is not, by itself, proof that every accounting and settlement obligation is complete.

Reference: [RBI — Payment and Settlement Systems FAQs](https://www.rbi.org.in/scripts/FS_FAQs.aspx?Id=60&fn=9).

## 6. Payment rails you will encounter in India

| Rail | High-level purpose | Official reference |
|---|---|---|
| NEFT | Nationwide account-to-account funds transfer operated by RBI | [RBI NEFT FAQ](https://www.rbi.org.in/commonman/Upload/English/FAQs/PDFs/FAQNEFT20112026.pdf) |
| RTGS | Real-time gross settlement, commonly used for high-value transfers | [RBI payment systems](https://www.rbi.org.in/Scripts/PaymentSystems.aspx) |
| IMPS | Immediate inter-bank funds transfer service | [NPCI IMPS](https://www.npci.org.in/product/IMPS) |
| UPI | Instant payment system supporting person-to-person and merchant use cases | [NPCI UPI](https://www.npci.org.in/what-we-do/upi/product-overview) |
| NACH | Bulk and recurring credit/debit use cases | [NPCI NACH](https://www.npci.org.in/what-we-do/nach/product-overview) |
| BBPS | Interoperable bill-payment ecosystem | [NPCI BBPS](https://www.npci.org.in/what-we-do/bharat-billpay/product-overview) |

Product features, limits, operating windows, dispute rules and participant responsibilities can change. Always consult the latest official circulars and operating procedures before implementing a rule.

## 7. Core banking terms

- **Customer / party:** a person or legal entity that has a relationship with a financial institution.
- **CIF:** Customer Information File; a customer-master concept used by many banking systems.
- **Account:** a contractual banking relationship and record used to hold or track funds/obligations.
- **Core Banking System (CBS):** the bank's core platform for maintaining customer, account, deposit, loan and transaction records.
- **Payment rail:** the scheme or infrastructure through which a payment is processed.
- **Clearing:** exchange, validation and calculation of payment obligations before settlement, depending on the system.
- **Settlement:** discharge of obligations between participants through the applicable settlement arrangement.
- **Ledger:** accounting record of financial events; a properly controlled ledger supports auditability and financial correctness.
- **Reconciliation:** comparing independent records and resolving mismatches.
- **KYC:** Know Your Customer controls for identifying and understanding customers, as required by applicable rules.

## 8. Technology mapping in this project

| Business concept | Software responsibility |
|---|---|
| Customer identity and profile | Customer domain |
| Login and permissions | Identity and access domain |
| Deposit account and status | Account domain |
| Financial postings | Ledger domain |
| Transfer instruction and lifecycle | Transfer / Payment domain |
| Inter-bank payment adapter | Rail-specific integration adapter |
| Clearing and settlement records | Payment / Settlement domain |
| Comparing records | Reconciliation domain |
| Customer confirmation | Notification domain |
| Evidence and traceability | Audit domain |

The project starts as a modular application. These domains are not automatically separate microservices. Service boundaries will be justified by ownership, consistency, deployment, scaling and operational needs.

## 9. Practical exercise

A customer has ₹10,000 in an active savings account and requests a ₹1,000 transfer to another bank.

Write down:
1. Which customer/account validations happen before accepting the instruction?
2. What is the difference between available balance and ledger balance?
3. Which records represent the customer's instruction, payment lifecycle and accounting impact?
4. What should happen if the bank times out after sending the payment request?
5. How would operations discover whether the transfer settled?
6. Which records must be reconciled?
7. Which actions must be idempotent?

Do not implement the transfer yet. First explain the business lifecycle in your own words.

## 10. Interview questions

- What is the difference between a bank and an NBFC?
- What is the difference between clearing and settlement?
- What is the difference between a payment channel and a payment rail?
- Why is a bank account balance not sufficient as an accounting source of truth?
- What is the role of a core banking system?
- Why can a payment timeout produce an unknown outcome?
- Why are reconciliation and audit essential in financial systems?

## 11. Further reading

- [RBI — Financial Literacy for School Children](https://www.rbi.org.in/commonman/English/content/01SCHOOL20042018.pdf)
- [Department of Financial Services — Banking](https://www.financialservices.gov.in/banking)
- [RBI — Payment and Settlement Systems](https://www.rbi.org.in/scripts/FS_FAQs.aspx?Id=60&fn=9)
- [RBI — Overview of Payment Systems](https://www.rbi.org.in/scripts/fs_overview.aspx?fn=9)
- [Basel Committee on Banking Supervision](https://www.bis.org/bcbs/)

## Completion checklist

- [ ] Explain what a bank does without using only textbook definitions.
- [ ] Draw the financial-system participants.
- [ ] Explain the difference between payment initiation, clearing and settlement.
- [ ] Trace the ₹1,000 example from customer instruction to reconciliation.
- [ ] Answer the interview questions aloud.
- [ ] Complete the exercise before moving to customer onboarding.

### Suggested answers

1. A bank is licensed to conduct banking activities such as deposit-taking under its jurisdiction's rules. An NBFC provides specified financial services under a different regulatory framework; its permitted activities and deposit-taking powers depend on its licence and local law.
2. Clearing validates/exchanges payment instructions and determines obligations; settlement discharges those obligations between participants using the applicable settlement arrangement.
3. A channel is how a customer or system initiates a payment, such as a mobile app. A rail is the scheme or infrastructure that processes it, such as UPI or NEFT.
4. A displayed balance is a projection and may omit holds, pending entries, reversals or accounting obligations. The authoritative financial record is the controlled ledger and related account state, with projections reconciled to it.
5. A core banking system maintains and processes core customer, account, deposit, loan and transaction records. It can comprise multiple components; it is not necessarily one monolithic application.
6. The remote participant may have accepted or completed the instruction even if its response was lost. Keep the outcome unknown and resolve it using the original reference, status enquiry and reconciliation rather than initiating another debit.
7. Reconciliation compares independent records to discover missing, duplicate or mismatched activity. Audit preserves who did what, when and why, supporting investigation, control and accountable correction.
