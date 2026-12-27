# First-time submission with volunteers (CD-28, NFR-03, UR-07)

**Requirement:** at least 4 of 5 people who see the program for the first time submit a ticket within 120 seconds, without help.

**Result on 2026-12-27:** 6 of 6 participants within 120 seconds. Without P2, whose run is not completely clear (see below), 5 of 6.

## How it was done

- The page ran in Docker on the computer of Yunus and was reached through a temporary public link.
- Every participant got the same written task (in Turkish): "The printer on the 2nd floor jams the paper and you need your
  printout within an hour. Report this on the page." They were told to record the screen and not to ask questions.
- **Time:** from the last opening of the page before the submission until the ticket was accepted, both from the log of the
  server (`server-log.txt`). The recordings are shorter because most of them were started late.
- The recordings are not in the repository, because they show private things of the participants.

| Code | Participant | Page opened | Submitted | Time | In the recording | Priority of the ticket |
|---|---|---|---|---|---|---|
| P4 | Engineering, master's programme | 12:51:11 | 12:51:57 | 46 s | 44 s | P1 |
| P1 | Engineering, 4th year | 14:02:58 | 14:04:11 | 73 s | 55 s | P2 |
| P2 | Engineering, 4th year | 14:35:45 | 14:37:30 | 105 s | 52 s | P3 |
| P3 | Engineering, 4th year | 15:14:28 | 15:15:22 | 54 s | 46 s | P3 |
| P5 | Electrical and electronics engineering, 4th year | 15:26:41 | 15:27:30 | 49 s | 40 s | not recorded |
| P6 | Electrical and electronics engineering, 4th year | 15:44:18 | 15:44:51 | 33 s | 21 s | P1 |

Nobody got an error message. All six chose the category "Device" for the printer.

## What we learned

- **Impact and urgency need the most thinking.** P1 took about 10 s for each of them, P4 and P2 opened a list again.
- **The same task led to the priorities P1, P2 and P3.** The task did not say how many people are affected, and the
  participants answered "Who has the problem?" differently, from "Only me" to "A whole class or building".

## Limits

- **Pilot run:** before the trial one person tried the page without a task, while the list showed 4 test tickets of the team.
  It took about 130 s in the recording. It is not counted, because the task was missing. After it we wrote the task down.
- **P2:** the list already showed a ticket with the same title, sent at 14:27, 244 s after the page was opened. Yunus states that
  he sent it himself to check the system. There is no independent record of this.
- **One ticket sent at 15:11** (133 s after the page was opened) was a test ticket according to Yunus, not an attempt
  of a participant. It is not counted.
- The page was sometimes opened more than once before the submission. We do not know who did this, so somebody may have seen
  the page a little earlier than the table says.
- P1 and P2 could see the tickets of earlier participants below the form, because the data were not reset in between.
- The participants know the team, worked without supervision, and all of them study engineering. Other users may need longer.
