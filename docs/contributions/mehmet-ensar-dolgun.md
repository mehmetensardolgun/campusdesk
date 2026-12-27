# Contribution record

**Member:** Mehmet Ensar Dolgun (GitHub: mehmetensardolgun)

The code and most texts were drafted with AI tools, every use is in `docs/templates/ai_usage_log.md`. The answers below were given by
Mehmet in Turkish on 2026-12-27 and translated with the Claude app of Yunus, which also made the table from our records. Mehmet
checks both in the pull request.

## Answers

**What I am most proud of.** Not the code, but the chain of evidence: first showing the failing test, then the passing one, and matching
both with the hashes of the commits. When this chain broke in C14, I did not hide it. I wrote down in the README and in the defect
log what is not valid and why.

**What was difficult.** Not an algorithm, but the details of the process. In C14 several things came together: the RED commit contained
empty class files, the class was put into the test folder by mistake, and the evidence was recorded at the wrong moment. I rebuilt
the evidence. In the cycles after that I checked with `git diff --cached --stat` which files were added before I made a commit.

**One rule explained: the workload limit (SR-06).** An agent can have at most five active tickets at the same time, because with
unlimited work nobody finishes anything in time. Only the supervisor assigns tickets, and only to agents. The fifth ticket is accepted,
the sixth is refused with `WORKLOAD_LIMIT`.

**What I learned.** Code and tests that are written from a guess can look clean and still be wrong. `Ticket.getVersion()` returns a
`long`, but I had written `int`. `TicketEvent` is a record, so the method is `type()` and not `getType()`. Both times I had guessed without
looking at the file, and the compiler corrected me. Now I look at the code or the output first and write afterwards. I also learned
that honest evidence is worth more than speed. It would have been easy to say "I ran it again, it is fine", but writing down what was
not valid made the work defensible.

## Work

| Work item | What I did | Evidence |
|---|---|---|
| CD-1 | Repository, build and first CI check | D-01 in `docs/templates/defect_log.md` |
| CD-2 | Priority from impact and urgency | C01 |
| CD-4, CD-31 | Checks of the ticket input, title measured without spaces at the ends | C02, C02b, D-02 |
| CD-5, CD-6 | Deadlines, table of allowed steps | C03, C04 |
| CD-34, CD-35 | Creating, reading and listing tickets in the service | C19, C20, PR #8 |
| CD-7, CD-8, CD-9 | Start work, assign with the limit of five, resolve with a note | C05, C06, C23, PR #4 |
| CD-24 | Number of escalation steps. Applying them to a ticket was written by Yunus | C14, PR #14 |
| CD-33 | Overdue flag, escalation, automatic closing and dashboard in the service | C33, C28, PR #17, #19 |
| CD-11 | Reopening in the service. The limits were written by Yunus | C08b, PR #22 |
| Reviews for Yunus | CD-12, CD-15, CD-16, CD-18 and the pull requests of Yunus | `docs/templates/review_log.md` |
| Records | Defect log, WIP breaches, flow review of 25 December | `docs/templates` |

The cycles (C..) are in `docs/evidence/tdd`, the first line of each file names the commit.
