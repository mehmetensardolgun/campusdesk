# Controlled fault injection

## 1. Overdue exactly at the deadline (2026-12-25, Yunus Eren Kasikci)

- Rule chosen (ID): SR-11, a ticket is overdue only strictly after its first-response deadline
- Isolated working copy (path/branch): separate clone in the folder `campusdesk-clean`, revision fa22a68; the fault was never committed or pushed
- Fault introduced (diff), in `OverduePolicy.missedFirstResponse`:

  ```diff
  -        return ticket.getFirstResponseAt() == null && now.isAfter(ticket.getFirstResponseDue());
  +        return ticket.getFirstResponseAt() == null && !now.isBefore(ticket.getFirstResponseDue());
  ```

  With this fault a ticket is overdue already at the deadline itself, not one second later.
- Test that detected it + failure output: 2 of 185 tests failed, BUILD FAILURE (`docs/evidence/fault-injection/detected.txt`)
  - `OverduePolicyTest.notOverdueExactlyAtFirstResponseDeadline`: expected `<false>` but was `<true>`
  - `DashboardStatsTest.countsOnlyTicketsOverdueAtTheGivenTime`: expected `<1>` but was `<2>`
- Fault removed, revision, passing output: `git restore src`, revision fa22a68, 185 of 185 tests pass, BUILD SUCCESS (`docs/evidence/fault-injection/removed.txt`)
- What it shows: the boundary "exactly at the deadline" is protected by two independent tests. The same fault in the resolution deadline was not tried.
