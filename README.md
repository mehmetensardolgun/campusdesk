# CampusDesk

CampusDesk is an IT help desk for a campus. Students and staff report a problem as a ticket, a supervisor assigns it to
an agent, and the agent solves it. The program derives the priority, watches the deadlines and closes solved tickets.

Semester project in Software Engineering (CSE4123, instructor: Asst. Prof. Didem Abidin), developed with Kanban and XP practices
(test-driven development, refactoring, continuous integration, peer review).

Team: Yunus Eren Kasikci, Mehmet Ensar Dolgun

## Start it

With Docker Desktop, in this folder:

```powershell
docker compose up --build -d --wait
```

Then open http://localhost:8080. The full guide, also for people who do not program, is
[docs/setup-guide.md](docs/setup-guide.md).

## Build and test it

Java 21 and Maven 3.9 or newer:

```powershell
mvn -B verify
```

The build fails if a test fails or if less than 80% of the lines in the packages `core` and `service` are covered.

## Structure

| Folder | Content |
|---|---|
| `src/main/java/com/campusdesk/core` | Business rules without any technology: priority, deadlines, transitions, overdue, automatic closing, escalation, reopening, dashboard figures |
| `.../service` | `TicketService`: checks permissions and rules and stores the result |
| `.../persistence` | Storage of the tickets, in memory or one file per ticket |
| `.../web` | HTTP server, REST API and the web page |
| `docs` | Requirements, guides and evidence |
| `scripts` | Rollback rehearsal |

## Documents

| Document | Place |
|---|---|
| Final report | [docs/final-report.md](docs/final-report.md) |
| Requirements | [docs/srs](docs/srs) |
| Evidence index | [docs/evidence/index.md](docs/evidence/index.md) |
| Real test output of every TDD cycle | [docs/evidence/tdd](docs/evidence/tdd) |
| Reviews, defects, WIP breaches, flow reviews, fault injection | [docs/templates](docs/templates) |
| Use of AI tools | [docs/templates/ai_usage_log.md](docs/templates/ai_usage_log.md) |

## Use of AI

The project started from an AI-assisted starter kit: the skeleton of the code, `docs/tdd-playbook.md` and the folder
`answer-key` with sample solutions for the first two cycles. Much of the later code was drafted with AI tools too. Every
use, what was adopted, how it was checked and what had to be corrected is recorded in the AI usage log.
