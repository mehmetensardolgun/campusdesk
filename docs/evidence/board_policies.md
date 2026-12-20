# Board policies (Kanban)

## Columns and WIP limits
| Column | WIP limit |
|---|---|
| Backlog | none |
| Ready | 6 |
| In Progress | 3 |
| Review | 2 |
| Done | none |

## Entry policies
- Ready: the item has a requirement ID, acceptance criteria and a class of service.
- In Progress: pulled only when In Progress is below its limit. The cycle-time clock starts at the first move into this column.
- Review: the change is pushed, CI is green, and another team member is asked to review.
- Done: the Definition of Done is met (tests pass, coverage gate holds, review recorded, evidence saved).

## Pull rule
- Work is pulled from the right: finish items in Review before starting new ones.
- A WIP limit is not exceeded. If an item is blocked, flag it and record the reason.

## Classes of service
- Expedite: at most one at a time; may exceed the In Progress limit only with a written reason.
- Standard: normal pull order.
- Intangible: pulled when capacity is free.

## Metrics reviewed weekly (Flow Review)
WIP, throughput, cycle time, item age.

## Numbering note
Jira key = plan ID + 1 for plan items CD-03 to CD-24 (see docs/evidence/jira_id_mapping.md).
