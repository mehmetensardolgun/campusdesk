# CampusDesk: final report

| | |
|---|---|
| Team | Yunus Eren Kaşıkçı, Mehmet Ensar Dolgun |
| Course | CSE4123 Software Engineering, instructor Asst. Prof. Didem Abidin |
| Method | Kanban with practices from XP (test-driven development, refactoring, continuous integration) |
| Release | 1.0.0, tag `v1.0.0` |
| Repository | [github.com/mehmetensardolgun/campusdesk](https://github.com/mehmetensardolgun/campusdesk) |
| Evidence | `docs/evidence/index.md` in the repository |
| Board | Jira project CD. It needs a login, so we show it in the presentation |

This report was drafted with an AI tool from our records. We checked it and take responsibility for it, see section 9.

## 1. What we built

At a university, IT problems are reported by e-mail, in WhatsApp groups or in person. Requests get lost and nobody knows who takes
care of them. CampusDesk puts them in one place: a requester opens a ticket, the program derives its priority, a supervisor
assigns it and an agent solves it. The program watches the deadlines and keeps a history of every step.

We left out a real login, e-mails, attachments and office hours. The reasons are in section 1.2 of the SRS (`docs/srs/SRS.md`).

**What works and what does not** (complete table in section 6 of the SRS):

| Part | State |
|---|---|
| Create a ticket, see the own tickets and their solution, reopen a ticket, on the web page | Works |
| Assign, start work, resolve | Work through the API, there is no web page for agents and supervisors |
| Workload limit of 5 tickets | Works for one request at a time |
| Overdue flag, escalation, automatic closing | Work, they run at the start and then every minute |
| Dashboard | Works through the API |
| Conflict check with version numbers, waiting for the requester, cancelling | Not in this release (CD-13, CD-10, CD-22) |
| Exactly 5 of 50 assignments at the same moment | Not in this release (CD-14) |

## 2. Important decisions

- **The rules know nothing about HTTP or files.** Each rule is a small class in `core`, so we can test it without a server. The
  change request CHG-02 needed one changed value in the program because of this.
- **The time comes from outside.** The tests set the clock, so "exactly 72 hours" is tested without waiting.
- **One file per ticket instead of a database.** Nothing has to be installed. The price: all tickets are loaded into memory at the
  start, and only one running program may use the folder.
- **Two different rules for deadlines and priority.** The escalation raises the priority, but the promised times stay as they were.

More decisions and their price are in section 5.2 of the SRS.

**Was the project feasible?**

| Point | Our situation | What followed from it |
|---|---|---|
| Team and time | Two people, most of the work in nine days | Small scope, four planned cards were left out |
| Access | No access to the user accounts or the e-mail of a university | Simulated users, no e-mail |
| Data | No real tickets | Invented users and tickets |
| Technology | Java, Maven and Docker cost nothing and run on our computers. Docker did not run on the computer of Mehmet | Docker was tested by Yunus and by GitHub Actions |

## 3. How we worked

**Why Kanban.** There were two of us, and both were busy with university and work. We could not plan regular Sprints of two weeks, so we chose
Kanban, where we could take the next card whenever we had time. Kanban was also the method closest to the size of our team.

**Two members instead of three to five.** We did not find a third member and asked the instructor only in the week before the delivery. We
were allowed to continue as two people and were told that a small deduction is possible (CD-26). Next time we would check the rules for the
team at the start.

We used a board with the columns Backlog, Ready, In Progress (at most 3 cards), Review (at most 2) and Done.

**Flow measures** (definitions, limits and the export of all cards in `docs/evidence/board`):

| Measure | Result |
|---|---|
| Throughput | 33 of 37 cards done, 13 of them on the last day |
| Work in progress | At most 3 cards in In Progress (limit 3), at most 4 in Review (limit 2) |
| Cycle time, first move into In Progress to Done | Median 24.3 h before 25 December (7 cards), 7.8 h after it (12 cards) |
| Item age | The 4 open cards are 7 days old and still in the Backlog |

14 cards were moved only after the work was done, so they have no cycle time.

**Bottleneck (written by Yunus, translated).** Most of the work waited in the column Review. From 22 to 24 December there were up to
4 cards in it, the limit is 2, and this lasted about 39 hours. The reason was that both of us were busy with university and work.
First we stopped moving new cards to Review and finished the waiting ones. In the meeting on 25 December we agreed that a card in
Review is reviewed within 24 hours, and we started to use pull requests instead of pushing to `main`. The cards after that
followed this rule. This taught me that work has to move on in time and in an orderly way.

**Improvement 1: a review within 24 hours**

| Cards that entered Review | Before (20 to 23 December) | After (25 to 27 December) |
|---|---|---|
| Number of cards | 7 | 6 |
| Median time in Review | 36 h | about 40 minutes |
| Longest time | 61 h (CD-5) | 7.6 h (CD-20) |

The times come from the history of the Jira cards. CD-25 is left out, because it waited for other work and not for a review. The rule is
not the only reason: in the last days both of us had more time for the project, and some cards were moved late. Cards that were finished later on the evening of 27 December are not counted.

**Improvement 2: pull requests instead of direct pushes**

Before 25 December we pushed to `main` and reviewed afterwards. CD-2 and CD-4 were reviewed by the other member only on 25 December, five and
four days after the request. CD-34 was the last code that was pushed directly (25 December). Since then every change of the code has gone through a pull request with four automatic checks and an approval before the merge:
more than 20 pull requests, listed in `docs/templates/review_log.md`.

## 4. Changes of requirements

| | CHG-01 | CHG-02 |
|---|---|---|
| Origin | Change challenge of the course, details from the simulated client on 25 December | Outside review by a student on 27 December |
| Before | An overdue ticket was only flagged | The priority went up 24 h after the missed first response |
| After | The priority goes up step by step if nobody responds | It goes up after 4 h |
| Reason | A flag does not help if nobody looks at it | Nobody can wait a day on the day of an exam |
| Code | C14, C14b, PR #14, connected in PR #17 and #18 | C26, PR #15 |

The student made five more remarks. We did not follow them and wrote down why
(`docs/evidence/interviews/2026-12-27-rule-review.md`).

## 5. Tests and quality

- **Tests:** 290 automatic tests. The build stops if less than 80% of the lines in `core` and `service` are
  covered. At the release all 303 lines of these two packages are covered, and 138 of 144 branches. The web and storage packages are not
  part of this limit (96% of the lines each). 100% does not prove that the program is correct.
- **Test-driven development:** 32 cycles have a recorded failing and passing run. Six are explained in `docs/evidence/tdd/README.md`.
- **Fault injection:** we changed "after the deadline" to "at the deadline" in a separate copy. Two tests found the fault.
- **Acceptance scenarios:** three scenarios of the SRS run as tests from the HTTP request to the file (S-1, S-2, S-3).
- **Client acceptance:** the simulated client accepted the program with remarks. One of them, showing the solution on the page, was
  done on the same evening (CD-38), see `docs/evidence/interviews/2026-12-27-client-acceptance.md`.
- **Defects:** six are analysed in `docs/templates/defect_log.md`. The most instructive one: our coverage check was always green,
  because it checked nothing (D-04). Since then we trust a check only after we have seen it fail.

| Check | Limit | Result |
|---|---|---|
| Dashboard with 5,000 tickets (NFR-01) | 500 ms | 1.4 ms |
| Submitting a ticket with 1,000 stored tickets (NFR-02) | 200 ms | 44.3 ms |
| First ticket without help (NFR-03) | 4 of 5 people within 120 s | 6 of 6, or 5 of 6 without one unclear run |
| Installation by somebody who does not program (NFR-06) | 15 minutes | 7 minutes with one hint, Docker was already installed |

## 6. What differed from the plan

- The plan was made at the end of October, but the repository and nearly all of the work date from 19 to 27 December. The work was not
  spread evenly over the project.
- The SRS was written on 24 and 25 December. Until then the Jira cards were our requirements.
- We did not hand in a written proposal or a progress report at the end of week 3.
- The client gave feedback twice, in the interview on 25 December and in the acceptance on 27 December, and not every week.
- Creating a ticket had no card in the first plan. We noticed it late and added CD-34.
- Two rules were moved from Mehmet to Yunus on 27 December, so that the escalation and the reopening could be finished.
- Four cards are not part of the release: CD-10, CD-13, CD-14 and CD-22.
- The first failing run of C14 cannot be repeated, because the tests were missing in its commit (`docs/evidence/tdd/C14/README.md`).

## 7. Known limits and risks

| Limit | Effect | What we would do next |
|---|---|---|
| The identity is only simulated | Everybody who reaches the page can act as any user. It must not be used with real data | Connect the login of the university |
| An old version of a ticket is not refused | If two people change a ticket, the later change wins without a warning | CD-13 |
| Agents and supervisors have no web page | They need a program that sends HTTP requests | A page for each role |
| Two assignments at the same moment can both succeed | An agent can get a sixth ticket | CD-14 |
| Nights and weekends count | A P1 ticket on a Saturday is overdue after one hour | A calendar with office hours |
| "Impact" is understood differently | In the trial the same task led to P1, P2 and P3 | Ask "How many people cannot work?" and try it again |
| Participants were engineering students | Other users may need longer | A trial with other people |

**Risks during the project**

| Risk | Owner | Likelihood | Impact | What we did |
|---|---|---|---|---|
| Reviews wait too long | Both | High, it happened | High | Rule of 24 h, pull requests |
| Work of one member blocks the other | Both | High, it happened | High | Rules were moved to Yunus on 27 December |
| Text or code of the AI tool is wrong | Both | Medium, it happened (D-02, D-04, D-05) | Medium | Tests first, comparison with the card, review by the other member |
| The program does not start on another computer | Yunus | Medium | High | Docker, independent installation, rollback rehearsal |
| No internet at the presentation, so Docker cannot build | Yunus | Medium, a download failed once on 27 December | High | The image is built the day before and started without a build |

## 8. What we learned

Both answers were given in Turkish and translated with the AI tool.

**Yunus:** I learned how a system between users and an IT department is developed, and how to deal with errors.

**Mehmet:** Code that is written from a guess can look clean and still be wrong. Now I look at the code or the output first and write
afterwards. Honest evidence is worth more than speed: writing down what was not valid made the work defensible. (Shortened, the whole
answer is in `docs/contributions/mehmet-ensar-dolgun.md`.)

**As a team:** In the flow review on 27 December we agreed that the rule of 24 hours made our work much faster. In a next version we would
add accounts for users and an administration part.

## 9. Use of AI

Much of the code and most of the texts were drafted with AI tools (Claude). Both of us ran the tests and made the commits, read the changes of
each other and decided what to accept. Every use, its result and the corrections are in `docs/templates/ai_usage_log.md`.

## 10. Tools and how they work together

| Tool | Used for | Connected to |
|---|---|---|
| Jira | Board, cards with acceptance criteria | The card number is in every branch, commit and pull request |
| Git and GitHub | Code, documents, pull requests, reviews | A push or a pull request starts GitHub Actions |
| GitHub Actions | Build, tests, coverage check, then the Docker package with a smoke test | Packaging runs only if the tests pass |
| Maven, JUnit 5, JaCoCo | Build, tests, coverage | Started on our computers and by GitHub Actions |
| Docker | The same environment everywhere, going back to an earlier version | Uses the Maven build |
| Claude | Drafts of code, tests and texts | Every use is in the AI usage log |

**Software we depend on:** the program itself uses only Java 21 (Eclipse Temurin image, GPL 2 with Classpath Exception). JUnit 5 (EPL 2.0) and
JaCoCo (EPL 2.0) are needed for the tests, Maven (Apache 2.0) for the build. We did not choose a license for our own code.

**Rules for `main`:** a change comes in through a pull request with four green checks and the approval of the other member. This is an
agreement in the team, GitHub does not enforce it.

## 11. Quick start

With Docker Desktop, in the project folder:

```powershell
docker compose up --build -d --wait
```

Then open http://localhost:8080. The guide for people who do not program is `docs/setup-guide.md`.
