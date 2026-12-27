# Export of the board

The Jira board needs a login, so this folder holds an export of 2026-12-27 (read with an AI tool from Jira, nothing was changed there).

| File | Content |
|---|---|
| [cards.csv](cards.csv) | All 37 cards with status, assignee, dates, requirement, acceptance criteria and link |
| [status-history.csv](status-history.csv) | All 85 status changes with time and person |

The acceptance criteria on the card of CD-24 are the first plan. The rule that was built is SR-16 in the [SRS](../../srs/SRS.md). The
comments on the cards are not part of the export. CD-3 was a sample card of Jira and was deleted, see
[jira_id_mapping.md](../jira_id_mapping.md).

## Flow measures

| Measure | Definition | Result |
|---|---|---|
| Throughput | Cards that reached Done per day | 20 Dec: 1, 21: 1, 22: 5, 23: 0, 24: 6, 25: 2, 26: 5, 27: 13 |
| Work in progress | Highest number of cards at the same time | In Progress 3 (limit 3), Review 4 (limit 2, see the [WIP breach log](../../templates/wip_breach_log.md)) |
| Cycle time | From the first move into In Progress to Done, in hours of the calendar | Median 8.5 h, shortest 0.1 h (CD-32), longest 58.8 h (CD-19) |
| Cycle time before and after Flow Review #1 | Same definition, cards finished before and after 25 December, 10:00 | Median 24.3 h (7 cards) and 7.8 h (12 cards) |
| Item age | Time since the card was created, for the open cards on 27 December | 7 days for CD-10, CD-13, CD-14 and CD-22, all in the Backlog |

**Limits of these numbers**

- Only 19 of the 33 finished cards were moved into In Progress. The other 14 went from Backlog or Ready directly to Review or Done, because
  the card was moved after the work. They have no cycle time.
- 13 cards reached Done on the last day. This is not an even flow.
- Two wrong moves on 20 December are left out of the cycle time: a sample status of CD-2 and a short visit of CD-4 in Review.
