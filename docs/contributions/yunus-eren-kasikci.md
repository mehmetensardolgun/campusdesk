# Contribution record

**Member:** Yunus Eren Kasikci (GitHub: darkswat)

The code and most texts were drafted with an AI tool, every use is in `docs/templates/ai_usage_log.md`. I ran the tests, made the
commits and decided what to accept. The three answers below were written by me in Turkish and translated with the tool.

## In my own words

**What I am most proud of.** The problems reported by the users are put into an order and are solved within fixed times. To me
this is the core of the project.

**What was difficult.** First, keeping the tickets visible: after a reload of the page the list was empty. The tickets were
already stored on the server, one file per ticket, but the page did not ask for them. Now it loads the list when it opens.
Second, the trial with volunteers: the recordings started too late and the tickets of different people got mixed up. We used the
clock of the server for the times and reset the page between the participants.

**One rule explained: the escalation (SR-16).** Every ticket has a time for the first response, which depends on its priority. If
nobody starts work before it ends, the ticket is flagged as overdue, but the priority does not change yet. If another 4 h pass
without a response, the priority goes up step by step, by one level every 2 h. P1 is the highest level, there it stops. The rule
used to wait 24 h. A student from outside the team told us that nobody can wait a day on the day of an exam, so we changed it
to 4 h.

## Work

| Work item | What I did | Evidence |
|---|---|---|
| CD-12, CD-16, CD-15 | Rules for overdue tickets, automatic closing and the figures of the dashboard | C09, C13, C12 |
| CD-11 | Limits for reopening (72 h, twice). The action in the service is Mehmet's part | C08, PR #11 |
| CD-24 | Applying the escalation to a ticket. The number of steps was written by Mehmet | C14b, PR #14 |
| CD-36 | Change request CHG-02: escalation after 4 h instead of 24 h | C26, PR #15 |
| CD-18 | Storage in files, survives a restart | C15, C15b |
| CD-20, CD-19 | Health check, safe log, REST API, timer for the rules that depend on the time | C16, C17, C18, C21, C24, C25, C27, C29, C30, PR #2, #3, #7, #9, #18, #20, #23 |
| CD-21, CD-38 | Web page, solution and button to reopen | C22, C25, PR #5, #9, #23 |
| CD-37 | Acceptance scenarios S-1 to S-3 as tests | PR #16, #23 |
| CD-17 | Test of the ticket history | PR #10 |
| CD-23 | Docker package, setup guide, rollback rehearsal | `docs/evidence/deployment` |
| CD-25 | Performance measurement | PR #6, #21, `docs/evidence/performance` |
| CD-27, CD-28, CD-29 | Outside review of the rules, trial with six volunteers, independent installation | PR #12, #13 |
| Requirements | SRS (first version and updates), final report, played the simulated client in the interview and in the acceptance | PR #1, `docs/evidence/interviews` |
| Reviews for Mehmet | CD-2, CD-4, CD-5, CD-6, CD-7, CD-8, CD-31, CD-34, PR #4, #8, #17, #19, #22, C14 in PR #14 | `docs/templates/review_log.md` |
| Diagnosis | Found with the AI tool that the coverage gate never failed (D-04) and that two classes were in the wrong folder (D-03) | `docs/templates/defect_log.md` |

The cycles (C..) are in `docs/evidence/tdd`, the first line of each file names the commit.
