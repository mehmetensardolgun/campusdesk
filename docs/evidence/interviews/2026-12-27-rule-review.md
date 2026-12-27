# Review of the rules by somebody outside the team (CD-27)

| | |
|---|---|
| Date | 2026-12-27, answers received by 15:31 |
| Reviewer | P3, engineering student in the 4th year, not a member of the team. P3 had tried the web page before (CD-28) |
| Asked by | Yunus Eren Kasikci, in writing |
| Material | Seven rules in simple Turkish: priority, deadlines, limit of 5, resolution note, reopening, automatic closing, escalation |
| Questions | Which rule seems illogical or unfair? Is a rule missing? Which one would you change? |

The answers were given in Turkish. This is a translated summary, prepared with an AI tool from the original text.

| No. | Remark of P3 | Rule | Decision of the team |
|---|---|---|---|
| 1 | Nights and weekends count: a solution within 4 h on a weekend is unfair to the agent, and 120 h for P4 is long for a student | SR-03 | Not changed. A calendar with office hours is out of scope (section 1.2 of the SRS). Known limit |
| 2 | 10 characters do not guarantee a useful note, somebody can type "aaaa" or "1111" | SR-07 | Not changed. The program can check the length, not the meaning. Known limit |
| 3 | Several tickets about the same device should be merged and raise the priority | none | Idea for a later version |
| 4 | A photo of the error would help the agent | none | Out of scope (section 1.2 of the SRS) |
| 5 | The requester should be asked before a ticket closes automatically | SR-10 | Idea for a later version |
| 6 | **The rule P3 would change:** waiting another 24 h after the missed first response is much too long, for example on the day of an exam. The priority should go up much earlier and the supervisor should be told | SR-16 | **Accepted as CHG-02:** the first step comes 4 h after the missed deadline instead of 24 h. P3 named no number, the 4 h were chosen by the team. No notification, because e-mail is out of scope |
