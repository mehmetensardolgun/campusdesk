# Weekly flow review
| Week | WIP | Throughput | Cycle time (median, In Progress -> Done) | Oldest item age | Bottleneck observed | Action | Next-week check |
|---|---|---|---|---|---|---|---|
## Flow Review #1 (held 2026-12-25; originally planned for 2026-12-23, missed)
- Time: 10:00-10:50, participants: Mehmet Ensar Dolgun, Yunus Eren Kasikci
- Board numbers: Backlog [CD-11, CD-13, CD-21, CD-9, CD-10, CD-14, CD-17, CD-22, CD-24, CD-25, CD-33], Ready [CD-27, CD-28, CD-29, CD-30], In Progress [CD-8, CD-19, CD-20], Review [CD-23], Done [CD-1,CD-4, CD-15, CD-2, CD-6, CD-16, CD-18, CD-5, CD-7, CD-12, CD-26, CD-31, CD-32]; oldest card in Review: CD-23 (in Review since 2026-12-24 ~14:00)
- Blocker found: CD-20 is waiting for the controlled API (CD-19); it can go to Review/Done after that.
- Cause of the Review WIP breach (4/2, 23-24 Dec): workload (see wip_breach_log.md).
- Change to try until Flow Review #2: a card that enters Review is reviewed within 24 hours. The pending review of CD-23 is finished first.- Decisions: team continues with 2 members; the instructor was consulted and CD-26 was approved. CHG-01 will be written by Mehmet with date 2026-12-25; code (CD-24/C14) after that.
- Rebalancing: CD-19 (REST API) and the test side of CD-17 moved to Yunus; TicketService and its tests stay with Mehmet; Yunus does not touch those files.
- Target: work finished 2026-12-27; presentation to the instructor on 2026-12-30 (daytime).