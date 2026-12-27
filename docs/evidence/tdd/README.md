# Test-driven development

Every folder has the real output of a failing run (`red.txt`) and of a passing run (`green.txt`). The first line of each file is the commit.
All commits are in the history of the repository, we never rebase. The tests and the code were drafted with an AI tool, the
member named in the table ran them and made the commits, see the [AI usage log](../../templates/ai_usage_log.md).

## Six examples

| | [C04](C04) | [C06](C06) | [C23](C23) |
|---|---|---|---|
| Member | Mehmet | Mehmet | Mehmet |
| Work item, requirement | CD-6, SR-04 | CD-8, SR-06 | CD-9, SR-07 |
| Test | `TransitionPolicyTest`: every pair of two statuses | `TicketServiceAssignTest`: limit of 5, only a supervisor assigns | `TicketServiceResolveTest`: note with 9 and 10 characters |
| RED | bcf817b, 40 of 49 fail | a6843be, 10 of 10 fail | cc213f4, 9 of 10 fail |
| Failure | "Expected DeskException to be thrown, but nothing was thrown" | `sixthTicketIsRejected`: nothing was thrown | `noteOfTenCharactersIsAccepted`: expected RESOLVED but was IN_PROGRESS |
| Why it shows missing behaviour | The first version accepted every step, so all forbidden steps failed | The method existed but checked and changed nothing | The method existed but neither checked the note nor changed the status |
| GREEN | fce49f8, 49 pass | 9707fde, 10 pass | cd965d2, 10 pass |
| REFACTOR | 652a88f, the rules became a table | d501314, the limit got a name | 9217eb1, the minimum length got a name |

| | [C09](C09) | [C15b](C15b) | [C26](C26) |
|---|---|---|---|
| Member | Yunus | Yunus | Yunus |
| Work item, requirement | CD-12, SR-11 | CD-18, SR-15 | CD-36, SR-16 (CHG-02) |
| Test | `OverduePolicyTest`: exactly at the deadline and one second later | `FileTicketRepositoryTest`: a file without some fields | `EscalationPolicyTest`, `EscalationOfTicketTest`: first step after 4 h |
| RED | 152e1d2, 7 of 13 fail | afd5d81, 1 of 12 fails | 65c3dfe, 10 of 22 fail |
| Failure | `overdueOneSecondAfterFirstResponseDeadline`: expected true but was false | `missingFieldsGetDefaults`: unexpected NumberFormatException | `firstStepComesOneSecondAfterTheThreshold`: expected 1 but was 0 |
| Why it shows missing behaviour | The first version never reported a ticket as overdue | The program could not read an older file, the card asks for default values | The program still waited 24 h |
| GREEN | 3692c63, 13 pass | 549ca23, 12 pass | b07aff4, 22 pass |
| REFACTOR | 16679e5, the two checks got names | No separate commit, the change was small | Not needed, only one value changed |

## A changed requirement through tests (CHG-02)

| Step | Evidence |
|---|---|
| Old criterion | After the missed first response the priority goes up when more than 24 h have passed |
| Approved change | 4 h instead of 24 h, 2026-12-27, SRS section 14.2 |
| Tests replaced on purpose | The value 24 h in `EscalationPolicyTest` and `EscalationOfTicketTest` (65c3dfe, 3 lines). The old expectation is no longer required |
| Code | One constant in `EscalationPolicy` (b07aff4) |
| Regression | 22 of 22 escalation tests, all four checks of PR #15. Later PR #17 failed because its branch still had the old rule (D-06) |

## All cycles

"Tests" are the number of tests and of failures in the RED run. "-" means that there is no separate commit for a refactoring.

| Cycle | Work item, requirement | Member | RED | Tests | GREEN | REFACTOR |
|---|---|---|---|---|---|---|
| [C01](C01) | CD-2, SR-02 | Mehmet | aee8ae5 | 9, 6 | 3751b1b | 4d9fb21 |
| [C02](C02) | CD-4, SR-01 | Mehmet | 1251695 | 13, 9 | 1a124c4 | 5943879 |
| [C02b](C02b) | CD-31, SR-01 | Mehmet | c07272a | 16, 2 | 9ded541 | - |
| [C03](C03) | CD-5, SR-03 | Mehmet | b80ca0d | 8, 8 | d1b10f1 | c143964 |
| [C04](C04) | CD-6, SR-04 | Mehmet | bcf817b | 49, 40 | fce49f8 | 652a88f |
| [C05](C05) | CD-7, SR-05 | Mehmet | 87308db | 7, 7 | 0222ab8 | 592d345 |
| [C06](C06) | CD-8, SR-06 | Mehmet | a6843be | 10, 10 | 9707fde | d501314 |
| [C08](C08) | CD-11, SR-09 | Yunus | a12f56b | 5, 2 | 85c0d62 | - |
| [C08b](C08b) | CD-11, SR-09 | Mehmet | 5f680f7 | 8, 7 | 6550f7a | - |
| [C09](C09) | CD-12, SR-11 | Yunus | 152e1d2 | 13, 7 | 3692c63 | 16679e5 |
| [C12](C12) | CD-15, SR-14 | Yunus | 5d747f0 | 6, 5 | e45658a | 668ff19 |
| [C13](C13) | CD-16, SR-10 | Yunus | db7252f | 11, 4 | b34fe54 | 3e8b25f |
| [C14](C14) | CD-24, SR-16 | Mehmet | f63f87b (not repeatable, see [C14](C14/README.md)) | 10, 6 | a5b2644 | - |
| [C14b](C14b) | CD-24, SR-16 | Yunus | a3a4fc2 | 12, 6 | c0c280b | - |
| [C15](C15) | CD-18, SR-15 | Yunus | 38f9f04 | 17, 9 | f694fd5 | 532e094 |
| [C15b](C15b) | CD-18, SR-15 | Yunus | afd5d81 | 12, 1 | 549ca23 | - |
| [C16](C16) | CD-20, SR-17, SR-18 | Yunus | d6ac70c | 7, 6 | 5241de9 | 417e6bc |
| [C17](C17) | CD-19, SR-05 | Yunus | 36ff528 | 35, 28 | fbd935d | 6f9ca44 |
| [C18](C18) | CD-19, SR-01 | Yunus | a1f9212 | 13, 1 | 6de01ce | - |
| [C19](C19) | CD-34, SR-01 to SR-03 | Mehmet | 3d2b03b | 10, 10 | 4d75641 | 3c4044c |
| [C20](C20) | CD-35, SR-05 | Mehmet | 6961f90 | 10, 6 | ad3c934 | 9b9ec4a |
| [C21](C21) | CD-19, SR-01 | Yunus | 1f7bde5 | 15, 2 | 5ea45b4 | - |
| [C22](C22) | CD-21, UR-01 | Yunus | 9520e90 | 7, 2 | a18376f | - |
| [C23](C23) | CD-9, SR-07 | Mehmet | cc213f4 | 10, 9 | cd965d2 | 9217eb1 |
| [C24](C24) | CD-19, SR-07 | Yunus | 7a623d6 | 18, 2 | 1544582 | - |
| [C25](C25) | CD-21, SR-05 | Yunus | df32eec | 21, 3 | 7f455aa | - |
| [C26](C26) | CD-36, SR-16 | Yunus | 65c3dfe | 22, 10 | b07aff4 | - |
| [C27](C27) | CD-19, SR-10, SR-16 | Yunus | 052a1b4 | 2, 2 | 254f75b | - |
| [C28](C28) | CD-33, SR-11, SR-14 | Mehmet | 9aa6b50 | 9, 7 | 6ed440b | - |
| [C29](C29) | CD-19, SR-14 | Yunus | 9ee7351 | 24, 3 | 4670371 | - |
| [C30](C30) | CD-19, SR-09 | Yunus | a04b7a0 | 26, 2 | 18efb02 | - |
| [C33](C33) | CD-33, SR-10, SR-16 | Mehmet | c8b35a7 | 7, 5 | f467105 | - |

The commits of C14 have the number C24 in their messages. C07, C10, C11, C31 and C32 were not used.
A test with a deliberate fault is in the [fault injection record](../../templates/fault_injection_record.md).
