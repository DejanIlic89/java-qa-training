# Homework 2 — Invoices API high-level practice test plan

**Scope / approach:** Create, retrieve, partial update and delete; validate HTTP status, payload, persistence via GET,
data integrity, errors and unchanged fields. Start with exploratory requests in Postman, verify the contract and resolve
ambiguities; automate stable, repeatable high-risk scenarios using TestNG/REST Assured, typed clients, request/response
DTOs, independent data and cleanup. Use BigDecimal for money. Status codes below are illustrative, not specified by the
assignment.

| Priority | Scenario / input                                                      | Expected behavior                                                 | Approach              |
|----------|-----------------------------------------------------------------------|-------------------------------------------------------------------|-----------------------|
| P1       | Valid invoice: contact 123, date 2026-12-16, positions, total 100 CHF | Created and retrievable with same values                          | Both                  |
| P1       | Total 0, -0.01; boundary 0.01                                         | Reject nonpositive; confirm smallest valid precision              | Automated             |
| P2       | Missing email; malformed email                                        | Optional omitted accepted; malformed rejected                     | Automated             |
| P1       | Omitted contact_id; null; duplicate contact_id                        | Clarify default and uniqueness before assertions                  | Manual then automated |
| P1       | GET existing and nonexistent invoice                                  | Correct data; missing resource error                              | Automated             |
| P1       | PATCH total 100→120                                                   | Currency and unrelated fields unchanged                           | Automated             |
| P1       | PATCH currency CHF→EUR                                                | Clarify exchange/discount rule before assertions                  | Both                  |
| P2       | PATCH date, malformed dates, unknown fields                           | Confirm supported fields and validation; unrelated data unchanged | Both                  |
| P1       | DELETE existing, then GET; delete nonexistent                         | Removed; subsequent requests give defined error                   | Automated             |

**Questions:** Can one customer have multiple invoices? Does unique contact_id mean unique customer identity or one
invoice per customer? How can default 12345 coexist with uniqueness? Is explicit null equivalent to omission? For
currency updates, does the numeric total stay constant or is exchange conversion required? Which exchange rate, discount
and rounding rules apply? Is total derived from positions or supplied by consumer? Confirm valid currencies, precision,
authorization, status codes and error schema.

**Training assumptions only:** local sample permits repeated contact_id and treats omitted/null as 12345; currency-only
patch preserves numeric total; total supplied by client, positions simplified to strings. Do not present these as
verified product requirements. Local automated tests intentionally leave unresolved uniqueness/default rules out of the
asserted contract.

**Exit criteria:** agreed P1 scenarios pass, negative inputs rejected according to clarified contract, no unresolved
high-impact defects or ambiguous acceptance criteria without documented risk; report evidence and remaining manual
coverage.
