# Interview with the simulated client (CD-27)

| | |
|---|---|
| Date and time | 2026-12-25, about 13:00 to 13:16 |
| Interviewer | Mehmet Ensar Dolgun |
| Client | **Simulated.** The role of the IT coordinator was played by Yunus Eren Kasikci, a member of our team |
| Notes | Taken in Turkish, translated and shortened with an AI tool (Claude Opus 5.6), see the AI usage log |

No real IT unit was involved. Because the client was played by a team member, this interview does not replace the review by
somebody outside the team.

## Questions and answers

| No. | Question | Answer of the client |
|---|---|---|
| 1 | How do problems reach you today? | People who need IT help contact us directly by phone or e-mail and ask for help |
| 2 | Is a limit of 5 active tickets per agent suitable? | Yes, 5 is a suitable number for us |
| 3 | A solved ticket can be reopened within 72 h, at most twice. Is this right? | Yes. The first time is for the work itself, the second time is enough for a check |
| 4 | What should happen to a ticket nobody has looked at in time? | It should only be flagged for the first 24 h, after that it can move up |
| 5 | How often should it move up, and what about P1? | Step by step at fixed intervals. If it is already at the top, it stays there |
| 6 | Is a rule missing, or would you change one? | Nothing is missing at the moment |

Questions 7 to 9 were asked afterwards, because answers 4 and 5 left open how to implement them:

| No. | Question | Answer of the client |
|---|---|---|
| 7 | When do the 24 h start? | When the first-response deadline has passed |
| 8 | How long is the interval between the next steps? | 2 h |
| 9 | What happens to the resolution deadline? | It can stay the same |

The client confirmed this example: a P3 ticket from Monday 09:00 is flagged after Monday 17:00, becomes P2 after Tuesday 17:00
and P1 after Tuesday 19:00.

## Results

| Requirement | Result |
|---|---|
| SR-06 | Confirmed |
| SR-09 | Confirmed |
| SR-16 / CHG-01 | Accepted with a different rule than planned: we wanted one step right after the first-response deadline and a new resolution deadline |
| New requirements | None |
