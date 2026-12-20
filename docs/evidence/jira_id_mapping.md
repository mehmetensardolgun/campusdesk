# Plan ID to Jira key mapping

The work items in the plan are numbered CD-01 to CD-24. In Jira, key CD-3
was consumed by a sample sub-task created by the Jira template ("Alt görev 2.1").
It was deleted on 2026-12-20 before any work was done on it. The imported
backlog therefore starts at CD-4.

Rule: Jira key = plan ID + 1, for plan items CD-03 to CD-24.
CD-01 and CD-02 are unchanged (Jira CD-1 and CD-2).

| Plan ID | Jira key | Title | Status on 2026-12-20 |
|---|---|---|---|
| CD-01 | CD-1 | Repository, build and basic CI check | Done (work done 2026-12-19, before the board existed) |
| CD-02 | CD-2 | Derive priority from impact and urgency | Ready |
| CD-03 | CD-4 | Validate ticket input | Backlog |
| CD-04 | CD-5 | Compute SLA deadlines | Backlog |
| CD-05 | CD-6 | Enforce the transition table | Backlog |
| CD-06 | CD-7 | Enforce actor permissions | Backlog |
| CD-07 | CD-8 | Assign with workload limit | Backlog |
| CD-08 | CD-9 | Resolve with resolution note | Backlog |
| CD-09 | CD-10 | Wait for requester with reason | Backlog |
| CD-10 | CD-11 | Reopen within limits | Backlog |
| CD-11 | CD-12 | Flag overdue tickets | Backlog |
| CD-12 | CD-13 | Optimistic concurrency | Backlog |
| CD-13 | CD-14 | Atomic workload limit under concurrency | Backlog |
| CD-14 | CD-15 | Service dashboard | Backlog |
| CD-15 | CD-16 | Auto-close resolved tickets | Backlog |
| CD-16 | CD-17 | Audit trail | Backlog |
| CD-17 | CD-18 | Persistent storage | Backlog |
| CD-18 | CD-19 | REST API with simulated identity | Backlog |
| CD-19 | CD-20 | Health check and safe logging | Backlog |
| CD-20 | CD-21 | Minimal web page | Backlog |
| CD-21 | CD-22 | Cancel own request | Backlog |
| CD-22 | CD-23 | Package and deploy to test environment | Backlog |
| CD-23 | CD-24 | Escalation of first-response-overdue tickets (CHG-01) | Backlog |
| CD-24 | CD-25 | Performance checks | Backlog |
