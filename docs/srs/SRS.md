# CampusDesk: Software Requirements Specification

| | |
|---|---|
| Version | 1.0 |
| Status | Baseline for the release 1.0.0. It counts as approved when Mehmet Ensar Dolgun has approved its pull request |
| Date | 2026-12-27 (first draft 2026-12-24) |
| Prepared by | Yunus Eren Kasikci. Text drafted with an AI tool (Claude Opus 5.6) from the sources below, see the AI usage log |
| Sources | Our Jira cards CD-1 to CD-38, the AI-assisted starter guide `docs/tdd-playbook.md`, our code and tests |

We wrote this document while the project was already running, so some of the code is older than this text. The
requirement IDs and the acceptance criteria are not new: they have been on our Jira board since the backlog was imported
in December 2026. Where we had to assume something or where a decision is still missing, we say so in section 8.

## 1. What we are building

When something breaks at university, like a lab PC or the Wi-Fi, the requests end up scattered across e-mails, WhatsApp
groups or just asking someone in person. Things get lost easily, nobody knows who is supposed to handle it, and as a
student you have no idea if anyone even saw your message. We are building CampusDesk to put these IT requests in one place,
so every ticket has a clear owner, a status you can track and a record from start to finish.

### 1.1 What happens to a ticket

1. A requester opens a ticket. The system checks the input, gives it an ID, derives the priority from impact and urgency and
   stores it with the status NEW.
2. A supervisor assigns it to an agent. An agent can have at most 5 active tickets.
3. When the agent starts working on it, the status changes to IN_PROGRESS. If the agent needs more information, the ticket
   waits for the requester.
4. After the problem is fixed, the agent writes down the solution and the ticket becomes RESOLVED.
5. The requester can reopen it within 72 h. If nobody does, the system closes it.

This is the target. Section 6 shows which of these steps already work.

### 1.2 What we left out, and why

- **Real login:** we have no access to the Active Directory of a university, so the users are simulated.
- **Microservices and message queues:** for a project of this size, one single program is much easier to build, debug and
  deploy.
- **Automatic diagnosis of problems:** a ticket should not be closed or sent to the wrong person by mistake. Topic 4 of the
  course guide leaves this out as well.
- **E-mail, file attachments, office-hour calendars, several campuses:** they would cost a lot of time and are not needed
  for the main workflow.

## 2. Who uses it

| Role | Test users | What they want |
|---|---|---|
| Requester | Ada, Ben | Report a problem, follow it, cancel or reopen it |
| Agent | Cem, Deniz | See the assigned tickets and solve them |
| Supervisor | Elif | Assign tickets and keep the workload fair |

The test users are invented, we do not store data of real people.

| ID | User requirement |
|---|---|
| UR-01 | As a requester I can submit a ticket and see its status and priority. |
| UR-02 | As a requester I can cancel my own ticket as long as nobody has started working on it. |
| UR-03 | As a supervisor I can assign tickets without overloading an agent. |
| UR-04 | As an agent I can start working on my tickets and resolve them with a note. |
| UR-05 | As a requester I can reopen a ticket if the solution did not help. |
| UR-06 | As an agent or supervisor I can see how the service is doing: counts, overdue tickets, resolution time. |
| UR-07 | I can submit my first ticket without asking anybody for help. |

### 2.1 Client and stakeholders

Our client is simulated: the coordinator of a university IT unit who wants fewer lost requests and a fair workload for the
agents. No real IT unit is involved. In the interview on 2026-12-25 this role was played by Yunus, a member of our team. A review of
the rules by a student from outside the team followed on 2026-12-27 (CD-27).

| Stakeholder | Goal | What they may decide | Contact |
|---|---|---|---|
| IT coordinator (simulated client) | No lost requests, visible deadlines | Accepts or rejects changes of the rules | Role played by Yunus |
| Requester | A quick solution, a visible status | Cancels or reopens the own ticket | Volunteers in CD-28 |
| Agent | Clear tickets, not too many at once | How a ticket is solved | Role in the simulation |
| Supervisor | A fair workload, no missed deadlines | Who gets which ticket | Role in the simulation |
| Operator, installs and runs the system | Easy start, health check, way back to the old version | When a version is installed or rolled back | Independent installer in CD-29 |
| Students in a class with a broken projector. They never use the system, but are affected by it | The problem is fixed soon | Nothing | Represented by the client |
| Instructor | A process that can be followed | Team size and scope of the project | Course channel |

Goals that work against each other:

- Requesters want everything to be urgent, the client wants a fair order. Therefore the system derives the priority (SR-02).
- The supervisor wants to hand out all tickets, the agent does not want to be overloaded. Therefore there is a limit of 5
  (SR-06). The price is that a ticket may have to stay NEW for a while.
- The requester wants to reopen at any time, the agent wants to be finished at some point. Therefore there is a window of
  72 h and at most two reopenings (SR-09).

### 2.2 How we found the requirements

We used three techniques:

1. **Document analysis:** we read Topic 4 of the course guide and the AI-assisted starter guide and turned them into the
   cards on our board.
2. **Interview:** on 2026-12-25 Mehmet interviewed the simulated client, played by Yunus. The client confirmed the limit of 5
   (SR-06) and the rules for reopening (SR-09), and decided how the escalation works (SR-16). The notes are in
   `docs/evidence/interviews/2026-12-25-client-role-play.md`.
3. **Review by an outside person:** see below.

The interview changed our plan: we wanted to raise the priority once, as soon as the first-response deadline has passed. The
client wants to wait 24 h first and then raise it step by step.

On 2026-12-27 a student from outside the team reviewed seven of the rules (`docs/evidence/interviews/2026-12-27-rule-review.md`).
The student found the 24 h much too long, for example on the day of an exam. Therefore the escalation now starts after 4 h
(CHG-02). Nights and weekends in the deadlines and the merging of tickets about the same device were noted for later.

### 2.3 Use cases

The box is the system boundary. The timer is an actor because closing and flagging happen without a user.

```mermaid
%%{init: {"flowchart": {"nodeSpacing": 14, "rankSpacing": 70}}}%%
flowchart LR
    R["Requester"]
    S["Supervisor"]
    subgraph CampusDesk
        U1(["Submit a ticket"])
        U3(["Cancel a ticket"])
        U4(["Reopen a ticket"])
        U5(["Resume a waiting ticket"])
        U2(["See a ticket"])
        U9(["Assign or reassign"])
        U10(["See the dashboard"])
        U6(["Start work"])
        U7(["Wait for the requester"])
        U8(["Resolve a ticket"])
        U11(["Flag overdue tickets"])
        U12(["Close resolved tickets"])
        U13(["Check the health"])
    end
    A["Agent"]
    T["Timer"]
    O["Operator"]
    R --- U1
    R --- U3
    R --- U4
    R --- U5
    R --- U2
    S --- U2
    S --- U9
    S --- U10
    U5 --- A
    U2 --- A
    U10 --- A
    U6 --- A
    U7 --- A
    U8 --- A
    U11 --- T
    U12 --- T
    U13 --- O
```

The diagram does not show all conditions, for example that only the agent who has the ticket may start it. These are in
SR-05.

## 3. What the system must do

### 3.1 Creating a ticket

**SR-01 Input.** A ticket needs all of these fields:

- title: 3 to 80 characters, spaces at both ends are not counted
- description: 10 to 2000 characters, counted as typed
- category: ACCOUNT, NETWORK, HARDWARE, SOFTWARE or OTHER
- impact and urgency: LOW, MEDIUM or HIGH

If something is missing or outside its limits, the answer is `VALIDATION_ERROR` and nothing is stored.

**SR-02 Priority.** Users do not choose the priority, because everybody would choose "urgent". The system derives it from
impact and urgency (decision table DT-1). P1 is the most urgent.

| Impact \ Urgency | HIGH | MEDIUM | LOW |
|---|---|---|---|
| HIGH | P1 | P2 | P3 |
| MEDIUM | P2 | P3 | P4 |
| LOW | P3 | P4 | P4 |

**SR-03 Deadlines.** Each ticket gets two deadlines, counted from its creation. We use calendar hours, so nights and
weekends count as well.

| Priority | First response within | Resolution within |
|---|---|---|
| P1 | 1 h | 4 h |
| P2 | 4 h | 24 h |
| P3 | 8 h | 72 h |
| P4 | 24 h | 120 h |

Example: a P1 ticket from 09:00 needs an answer by 10:00 and a solution by 13:00.

### 3.2 Life of a ticket

**SR-04 Transitions.** A ticket can only move along the arrows in the diagram. Everything else gives
`INVALID_TRANSITION` and changes nothing. CLOSED and CANCELLED are the end.

```mermaid
stateDiagram-v2
    [*] --> NEW
    NEW --> ASSIGNED: assign
    NEW --> CANCELLED: cancel
    ASSIGNED --> ASSIGNED: reassign
    ASSIGNED --> IN_PROGRESS: start work
    ASSIGNED --> CANCELLED: cancel
    IN_PROGRESS --> IN_PROGRESS: reassign
    IN_PROGRESS --> WAITING_FOR_REQUESTER: wait with reason
    WAITING_FOR_REQUESTER --> IN_PROGRESS: resume
    IN_PROGRESS --> RESOLVED: resolve with note
    RESOLVED --> IN_PROGRESS: reopen
    RESOLVED --> CLOSED: automatic after 72 h
    CLOSED --> [*]
    CANCELLED --> [*]
```

**SR-05 Permissions.** Not everybody may do everything. A wrong person gets `FORBIDDEN` and the ticket stays as it is.

| Action | Who may do it |
|---|---|
| Create a ticket | Requester |
| See a ticket | Its requester, all agents and supervisors |
| Assign or reassign | Supervisor |
| Start work, resolve, wait | The agent who has the ticket |
| Resume after waiting | The agent who has the ticket, or its requester |
| Cancel, reopen | The requester of the ticket |
| See the dashboard | Agents and supervisors |

When the agent starts work for the first time, this counts as the first response.

**SR-06 Workload limit.** An agent can have at most 5 active tickets. Active means ASSIGNED, IN_PROGRESS or
WAITING_FOR_REQUESTER. The sixth assignment gives `WORKLOAD_LIMIT` and the ticket stays NEW. Somebody who is not an agent
cannot get tickets at all (`VALIDATION_ERROR`).

**SR-07 Resolving.** The agent has to write what was done, with at least 10 characters (without spaces at both ends).
"Done" is not enough. The time of the resolution is stored.

**SR-08 Waiting.** If the agent needs an answer from the requester, the ticket can wait. A reason is required and may not
be blank.

**SR-09 Reopening.** If the problem comes back, the requester can reopen the ticket within 72 h, and at most twice. The
last moment counts: 72 h after the resolution it still works, one second later the answer is `REOPEN_NOT_ALLOWED`.

**SR-10 Automatic closing.** If nobody reopens a resolved ticket, the system closes it after more than 72 h. At exactly
72 h it is still RESOLVED, so SR-09 and SR-10 never overlap. The history shows SYSTEM as the actor.

### 3.3 Deadlines and changes

**SR-11 Overdue.** An open ticket is overdue if

- nobody has responded and the first-response deadline has passed, or
- the resolution deadline has passed.

"Passed" means strictly after. A P2 ticket from 09:00 is not overdue at 13:00:00, but it is at 13:00:01. The ticket gets a
flag. The flag alone does not change the priority, see SR-16 for what happens later.

**SR-12 Two people at the same time.** Every ticket has a version number that goes up with each change. If two people
open the same version and both change it, the first one wins and the second one gets `CONFLICT`. Without this rule the
second change would silently overwrite the first.

**SR-13 History.** Each successful change adds one entry: when, who, old status, new status, note. A rejected attempt
leaves no entry.

**SR-16 Escalation (change requests CHG-01 and CHG-02).** If nobody responds to an open
ticket, its priority goes up step by step:

- After the first-response deadline the ticket is only flagged (SR-11).
- More than 4 h after this deadline the priority goes up by one level, and then by one more level every 2 h. (24 h until
  CHG-02)
- P1 is the highest level, a P1 ticket stays P1.
- As soon as an agent starts work, the escalation stops. The priority reached so far stays.
- Both deadlines stay as they were calculated at the creation.
- Each step adds an ESCALATED entry to the history. The actor is SYSTEM.
- If the program was switched off when a step was due, the next run makes up for it.

Example: a P3 ticket was created on Monday at 09:00 and nobody has responded.

| Time | Result |
|---|---|
| After Monday 17:00 | Flagged, still P3 |
| After Monday 21:00 | P2 |
| After Monday 23:00 | P1, no further change |

"After" means strictly after, as in SR-11: at exactly Monday 21:00:00 the ticket is still P3.

### 3.4 Dashboard, storage and operation

**SR-14 Dashboard.** Shows how many tickets there are per status and per priority, how many are overdue and how many hours
a resolution takes on average.

**SR-15 Storage.** Tickets and their history are still there after a restart. If a file comes from another version of the
program, unknown fields are ignored and missing fields get default values.

**SR-17 Health check.** `GET /health` answers with UP and the version. No user is needed for this.

**SR-18 Safe logs.** People write private things into tickets. That is why titles, descriptions and notes never appear in
the logs.

### 3.5 API and error codes

Every request under `/tickets` and `/dashboard` names its user in the header `X-User-Id`. There is no password, the identity is only
simulated.

| Address | Meaning | State on 2026-12-27 |
|---|---|---|
| `GET /health` | Health check | Works |
| `POST /tickets/{id}/assign` | Assign or reassign | Works |
| `POST /tickets/{id}/start` | Start work | Works |
| `POST /tickets/{id}/resolve` | Resolve with a note | Works |
| `POST /tickets/{id}/reopen` | Reopen a resolved ticket | Works |
| `POST /tickets` | Create a ticket | Works |
| `GET /tickets/{id}`, `GET /tickets` | See one ticket, list the tickets this user may see | Works |
| `GET /dashboard` | Figures for agents and supervisors (SR-14) | Works |
| `GET /` | Web page with the ticket form, the own tickets, their solution and a button to reopen them | Works |

| Code | HTTP | When |
|---|---|---|
| VALIDATION_ERROR | 400 | Input is missing or outside its limits |
| UNAUTHENTICATED | 401 | No user or an unknown user in the header |
| FORBIDDEN | 403 | This user may not do it |
| NOT_FOUND | 404 | No such ticket or address |
| METHOD_NOT_ALLOWED | 405 | Wrong HTTP method |
| INVALID_TRANSITION | 409 | Not possible in this status |
| WORKLOAD_LIMIT | 409 | The agent already has 5 active tickets |
| REOPEN_NOT_ALLOWED | 409 | Too late, or already reopened twice |
| CONFLICT | 409 | Somebody else changed the ticket first |
| INTERNAL_ERROR | 500 | Unexpected failure, without details |

If more than one rule is broken, we check in this order: does the ticket exist, permission, version, transition, input,
business limit.

## 4. How well it must do it

| ID | Requirement | How we check it |
|---|---|---|
| NFR-01 | With 5,000 tickets in memory, 95% of 30 dashboard queries take at most 500 ms. | Measurement on 2 processors and 4 GB memory, after a warm-up (CD-25) |
| NFR-02 | With 1,000 stored tickets, 95% of 50 submissions, one after the other, take at most 200 ms. | Same environment (CD-25) |
| NFR-03 | At least 4 of 5 people who see the program for the first time submit a ticket within 120 seconds, without help. | Trial with volunteers (CD-28) |
| NFR-04 | The limit of 5 holds even if 50 assignments arrive at once: exactly 5 succeed. | Concurrency test, 20 repetitions (CD-14) |
| NFR-05 | No ticket request without a user. | API tests (CD-19) |
| NFR-06 | Somebody who does not program can start the release with our guide in at most 15 minutes. | Independent installation (CD-29) |
| NFR-07 | At least 80% of the lines in `core` and `service` are covered by tests. | JaCoCo stops the build if not |

DR-02 is about the development itself: a fresh clone builds with `mvn -B verify`, CI runs on every push, the release
starts with Docker Compose, and we can go back to an earlier version.

## 5. Technical decisions

- Java 21, Maven, JUnit 5, JaCoCo, GitHub Actions and Docker.
- The business rules do not know HTTP or files. This makes them easy to test.
- The current time comes into a rule from outside. This lets us test cases like "exactly 72 hours" without waiting or
  changing the system clock.
- We store each ticket in its own file instead of a database. For a small project this avoids extra setup, and the data is
  easy to look into. A real campus would need a database.
- Docker gives everybody the same environment and lets us go back to an earlier version. We tested this in a rollback
  rehearsal (0.9.0 to 0.9.1 and back), and the tickets were kept.

### 5.1 Parts of the program

| Package | Responsibility | Knows about |
|---|---|---|
| `core` | Ticket, statuses and the pure rules (priority, deadlines, transitions, overdue, closing, statistics) | Nothing else |
| `service` | One method per action: checks the rules in order, changes the ticket, saves it. Defines the interfaces `TicketRepository` and `UserDirectory` | `core` |
| `persistence` | Stores tickets in files or in memory | `core`, `service` |
| `web` | HTTP, JSON, error codes, `/health` | `core`, `service` |

`App` puts the parts together at the start.

### 5.2 Decisions and their price

| Decision | Alternative | Why | Price |
|---|---|---|---|
| One text file per ticket | Database | Nothing to install, easy to back up and to look into | The program loads all tickets into memory at the start, and only one running program may use the folder |
| HTTP server of the JDK | A framework such as Spring Boot | No extra dependency, small image | We had to write the JSON and the routing ourselves |
| Version number per ticket (SR-12, the comparison is not in release 1.0.0) | Locking the ticket while somebody edits it | Nobody blocks a ticket by leaving the page open | The second person has to load the ticket again |

## 6. Where we stand (2026-12-27)

"Not in this release" means: planned and described here, but not implemented. The timed rules (SR-10, SR-11, SR-16) run at the
start of the program and then every minute.

| Requirement | Jira | Tests | State |
|---|---|---|---|
| SR-01 | CD-4, CD-31, CD-34 | TicketValidatorTest, TicketServiceCreateTest, TicketApiTest | Done |
| SR-02 | CD-2, CD-34 | PriorityPolicyTest, TicketServiceCreateTest, TicketApiTest | Done |
| SR-03 | CD-5, CD-34 | SlaPolicyTest, TicketServiceCreateTest | Done |
| SR-04 | CD-6 | TransitionPolicyTest | Done, but waiting and cancelling are only in the table of allowed steps, no action uses them (SR-08, UR-02) |
| SR-05 | CD-7, CD-8, CD-9, CD-19, CD-34, CD-35 | TicketServiceCreateTest, TicketServiceReadTest, TicketServiceAssignTest, TicketServiceStartWorkTest, TicketServiceResolveTest, TicketServiceReopenTest, TicketServiceOverdueDashboardTest, TicketApiTest | Done for all actions of this release |
| SR-06 | CD-8 | TicketServiceAssignTest, TicketApiTest | Done for one request at a time, see NFR-04 |
| SR-07 | CD-9 | TicketServiceResolveTest, TicketApiTest | Done |
| SR-08 | CD-10 | | Not in this release |
| SR-09 | CD-11, CD-19 | ReopenPolicyTest, TicketServiceReopenTest, TicketApiTest, AcceptanceScenariosTest | Done |
| SR-10 | CD-16, CD-33 | AutoClosePolicyTest, TicketServiceTimedRulesTest, TimerTest | Done |
| SR-11 | CD-12, CD-33 | OverduePolicyTest, TicketServiceOverdueDashboardTest | Done |
| SR-12 | CD-13 | | Not in this release. The version is stored and goes up, but an old version is not refused |
| SR-13 | CD-17 | TicketHistoryTest, TicketServiceReopenTest | Done |
| SR-14 | CD-15, CD-33, CD-19 | DashboardStatsTest, TicketServiceOverdueDashboardTest, TicketApiTest | Done through the API, there is no page for it |
| SR-15 | CD-18 | FileTicketRepositoryTest, InMemoryTicketRepositoryTest | Done |
| SR-16 | CD-24, CD-36, CD-33 | EscalationPolicyTest, EscalationOfTicketTest, TicketServiceTimedRulesTest | Done |
| SR-17 | CD-20 | WebServerTest, AppTest | Done |
| SR-18 | CD-20 | WebServerTest, TicketApiTest | Done |
| NFR-05 | CD-19 | TicketApiTest | Done |
| NFR-06, DR-02 | CD-23, CD-29 | CI job `package`, `docs/evidence/deployment` | Done: started by a person without programming knowledge in 7 minutes with one hint, see `docs/evidence/installation` |
| NFR-07 | CD-1 | JaCoCo | Done |
| UR-01 | CD-19, CD-21 | TicketApiTest, WebServerTest | Done, pictures in `docs/evidence/web-page` |
| UR-07, NFR-03 | CD-21, CD-28 | Trial with volunteers, `docs/evidence/usability` | Done, 6 of 6 people within 120 s |
| UR-05 | CD-11, CD-38 | AcceptanceScenariosTest (S-3) | Done, also on the web page |
| UR-02 | CD-22 | | Not in this release |
| NFR-01 | CD-25, CD-33 | `docs/evidence/performance` | Done, 95% within 1.4 ms |
| NFR-02 | CD-25 | `docs/evidence/performance` | Done, 95% within 44.3 ms |
| NFR-04 | CD-14 | | Not in this release |

## 7. Older references

Some cards, comments and logs refer to an earlier text. This is what they mean here:

| Older reference | Place in this document |
|---|---|
| SRS 4.6.3 | SR-01 |
| Part 5, section 5.4.5, transitions T1 to T9 | SR-04 |
| DT-1 | Tables in SR-02 and SR-03 |
| CHG-01 | SR-16 |

## 8. What we assumed and what is still open

| No. | Point | Current handling |
|---|---|---|
| 1 | May a supervisor start work on a ticket? | No, only the agent who has it |
| 2 | What is the average resolution time if nothing is resolved yet? | We show nothing. A 0 would look as if everything was solved at once |
| 3 | Are spaces at the ends stored? | The title is stored without them (CD-34). The description is stored as typed, so 10 spaces count as a description. Confirmed by Mehmet |
| 4 | Do the deadlines stop while a ticket waits for the requester? | No, they continue |
| 5 | Does reopening delete the resolution time? This changes the average and the automatic closing | Yes, the ticket loses it, otherwise an open ticket would count as resolved in the average. The old time stays in the history. Confirmed by Mehmet on 2026-12-27 |
| 6 | What happens to a P1 ticket in an escalation? | It stays P1. Decided in the interview on 2026-12-25 |
| 7 | Creating a ticket had no Jira card of its own | Closed: CD-34, done on 2026-12-25 |
| 8 | Which open requirements will be part of the release? | Creating, assigning, resolving and reopening with their tests, CHG-01 and CHG-02, the timed rules and the dashboard. SR-08, SR-12, NFR-04 and UR-02 are not in release 1.0.0. The test with 50 assignments at once (CD-14) was the first one to drop, because it is not urgent. Agreed on 2026-12-27 |
| 9 | Are the priorities in section 12 right? | Proposed by Yunus, confirmed by Mehmet on 2026-12-27 |
| 10 | Has a client confirmed the rules? | SR-06, SR-09 and SR-16 were confirmed or decided by the simulated client, played by a team member. A student from outside the team reviewed seven rules on 2026-12-27, which led to CHG-02 |
| 11 | What if the program was switched off when an escalation step was due? | The missed steps are made up for in the next run (CD-24) |

Closed since the first draft: Mehmet compared the transitions with the diagram of the earlier text on 2026-12-24 (comment
on CD-6). They match; the two reassignment arrows were added here.
Which of NFR-01 and NFR-02 is the dashboard and which is the submission is answered by the acceptance criteria of CD-25.

## 9. Models

### 9.1 Classes of the core domain

```mermaid
classDiagram
    direction LR
    class User {
        id, name
        role
    }
    class Ticket {
        id, title, description
        category, impact, urgency
        priority, status
        createdAt, firstResponseDue, resolutionDue
        firstResponseAt, resolvedAt
        resolutionNote, waitReason
        reopenCount, overdueFlagged, version
    }
    class TicketEvent {
        type, at, actorId
        from, to, note
    }
    class TicketService {
        startWork()
        assign()
    }
    class TicketRepository {
        <<interface>>
        save()
        findById()
        findAll()
        countActiveAssignedTo()
        nextId()
    }
    User "1" -- "0..*" Ticket : requests
    User "0..1" -- "0..*" Ticket : is assigned to
    Ticket "1" *-- "0..*" TicketEvent : history
    TicketService --> TicketRepository : uses
    TicketRepository ..> Ticket : stores copies
```

A ticket has exactly one requester and at most one agent. An agent can have many tickets over time, but only 5 of them may be
active (SR-06); the diagram cannot show this. The events belong to the ticket and do not exist without it (SR-13). In the
code a ticket keeps only the IDs of the users, not the objects.

The rules themselves (`PriorityPolicy`, `SlaPolicy`, `TransitionPolicy`, `OverduePolicy`, `AutoClosePolicy`) have no data of
their own, so we left them out.

### 9.2 Sequence: an agent starts work (SR-04, SR-05)

```mermaid
sequenceDiagram
    actor Cem as Cem (agent)
    participant API as TicketApi
    participant S as TicketService
    participant R as TicketRepository
    Cem->>API: POST /tickets/T-0001/start, X-User-Id, version
    API->>API: is the user known?
    API->>S: startWork(cem, T-0001, version)
    S->>R: findById(T-0001)
    R-->>S: copy of the ticket, ASSIGNED
    S->>S: is Cem the assignee? is the step allowed?
    S->>S: IN_PROGRESS, first response, version + 1, event
    S->>R: save(ticket)
    R-->>S: saved copy
    S-->>API: ticket
    API-->>Cem: 200 and the ticket
```

### 9.3 Sequence: the sixth ticket is refused (SR-06, failure path)

```mermaid
sequenceDiagram
    actor Elif as Elif (supervisor)
    participant API as TicketApi
    participant S as TicketService
    participant R as TicketRepository
    Elif->>API: POST /tickets/T-0006/assign, assigneeId, version
    API->>S: assign(elif, T-0006, cem, version)
    S->>R: findById(T-0006)
    R-->>S: copy of the ticket, NEW
    S->>S: is Elif a supervisor? is Cem an agent?
    S->>R: countActiveAssignedTo(cem)
    R-->>S: 5
    S-->>API: DeskException WORKLOAD_LIMIT
    Note over S,R: save is never called, the ticket stays NEW
    API-->>Elif: 409 WORKLOAD_LIMIT
```

The state diagram is in SR-04. Compared with the diagram in the earlier text we added the two reassignment arrows, because
the assignment in the code (CD-8) can also change the agent of a ticket that is already ASSIGNED or IN_PROGRESS.

## 10. Scenarios

S-1, S-2 and S-3 also run as automatic tests over HTTP (`AcceptanceScenariosTest`). The closing after 72 h in S-1 and the points
"At the same time" are not part of these tests.

### S-1 From the report to the closed ticket

- **Start:** Ada is a requester, Elif a supervisor, Cem an agent with 2 active tickets.
- **Normal flow:**
  1. Ada reports at 09:00 that the network in her lab is down, impact HIGH, urgency HIGH. The ticket is NEW and P1, first
     response until 10:00, resolution until 13:00.
  2. Elif assigns it to Cem at 09:10. It is ASSIGNED.
  3. Cem starts at 09:20. It is IN_PROGRESS, and the first response is on time.
  4. Cem resolves it at 11:00 with the note "Replaced the broken switch". It is RESOLVED.
  5. Ada does nothing. After more than 72 h the system closes it.
- **Exceptions:** The title is too short: `VALIDATION_ERROR`, nothing is stored. Deniz tries to start Cem's ticket:
  `FORBIDDEN`. Cem writes only "Done": `VALIDATION_ERROR`, the ticket stays IN_PROGRESS.
- **At the same time:** Another requester can submit a ticket, the two do not influence each other.
- **End:** The ticket is CLOSED, its history has one entry per step, the last one by SYSTEM.

### S-2 The agent already has enough to do

- **Start:** Cem has 4 active tickets, T-0005 and T-0006 are NEW. Elif wants to give him both.
- **Normal flow:** T-0005 is assigned to Cem, he now has 5 active tickets. T-0006 is refused with `WORKLOAD_LIMIT`, because
  the limit is reached. It stays NEW and without an agent, so Elif gives it to Deniz.
- **Exceptions:** Elif assigns T-0006 to Ada: `VALIDATION_ERROR`, because Ada is not an agent. Ada tries to assign it:
  `FORBIDDEN`.
- **At the same time:** Two supervisors each give Cem another ticket in the same moment. Today both requests can see 4 active
  tickets, both are accepted and Cem ends up with 6. This is a race condition; NFR-04 forbids it. (known limit of this release, CD-14)
- **End:** Cem has T-0005 and 5 active tickets, Deniz has T-0006.

### S-3 The problem comes back

- **Start:** Ada's ticket was resolved on Monday at 10:00 and has never been reopened.
- **Normal flow:** On Tuesday the problem is back. Ada reopens the ticket. It is IN_PROGRESS again, still with Cem, and the
  number of reopenings is 1.
- **Exceptions:** Ada reopens on Thursday at exactly 10:00:00: allowed. At 10:00:01: `REOPEN_NOT_ALLOWED`. It is the third
  time: `REOPEN_NOT_ALLOWED`. Ben tries it: `FORBIDDEN`.
- **At the same time:** Ada reopens while the automatic closing runs. The two rules never allow both at the same time: until
  72 h only reopening is possible, afterwards only closing.
- **End:** The ticket is IN_PROGRESS, or unchanged after a rejected attempt.

## 11. Two operations in detail

### FS-1 Assign a ticket

| Field | Content |
|---|---|
| Requirements | SR-04, SR-05, SR-06, SR-12, SR-13 |
| Purpose | A supervisor gives a ticket to an agent or changes the agent |
| Inputs | Caller, ticket ID, ID of the new agent, version of the ticket the caller has seen |
| Precondition | The ticket is NEW, ASSIGNED or IN_PROGRESS |
| Steps | 1. Load the ticket. 2. Check that the caller is a supervisor. 3. Compare the version (not in this release, CD-13). 4. Check the status. 5. Check that the new person is an agent. 6. Count the active tickets of this agent, without this ticket if the agent already has it, because then no new work is added. 7. Save |
| Result | The ticket has the new agent, its version is one higher and it has one more history entry. NEW becomes ASSIGNED, the other statuses stay |
| Errors, in this order | `NOT_FOUND`, `FORBIDDEN`, `CONFLICT` (not in this release), `INVALID_TRANSITION`, `VALIDATION_ERROR`, `WORKLOAD_LIMIT` |
| After an error | Nothing has changed |
| Boundary | With 4 active tickets the fifth is accepted, with 5 the sixth is refused |

### FS-2 Reopen a ticket

| Field | Content |
|---|---|
| Requirements | SR-04, SR-05, SR-09, SR-12, SR-13 |
| Purpose | The requester says that the solution did not help |
| Inputs | Caller, ticket ID, version of the ticket the caller has seen |
| Precondition | The ticket is RESOLVED |
| Steps | 1. Load the ticket. 2. Check that the caller is its requester. 3. Compare the version (not in this release, CD-13). 4. Check the status. 5. Check the 72 h and the number of reopenings. 6. Save |
| Result | The ticket is IN_PROGRESS, the number of reopenings and the version are one higher, one more history entry. The resolution time is removed, the deadlines stay |
| Errors, in this order | `NOT_FOUND`, `FORBIDDEN`, `CONFLICT` (not in this release), `INVALID_TRANSITION`, `REOPEN_NOT_ALLOWED` |
| After an error | Nothing has changed |
| Boundary | Exactly 72 h after the resolution is allowed, one second later is not. The second reopening is allowed, the third is not |

The conditions of FS-2 as a decision table (DT-2). The status is RESOLVED in all columns, "-" means that it does not matter:

| Condition | Case 1 | Case 2 | Case 3 | Case 4 |
|---|---|---|---|---|
| Caller is the requester | no | yes | yes | yes |
| At most 72 h since the resolution | - | no | yes | yes |
| Reopened fewer than 2 times | - | - | no | yes |
| **Result** | FORBIDDEN | REOPEN_NOT_ALLOWED | REOPEN_NOT_ALLOWED | IN_PROGRESS |

## 12. Attributes of the requirements

- **Type:** U = user level, S = system level; F = functional, N = non-functional.
- **Source:** G4 = Topic 4 of the course guide, G = another part of the course guide, B = our backlog, based on the
  AI-assisted starter guide. "Domain" marks rules that come from the work of a help desk.
- **Priority:** M = must be in the release, S = should be, C = could be. Proposed by Yunus,
  confirmed by Mehmet on 2026-12-27.
- **Version:** SR-16 is in version 3, its rule was changed on 2026-12-25 (CHG-01) and on 2026-12-27 (CHG-02). All others are
  in version 1.
- **Status and tests** are in section 6, the **acceptance criteria** are on the Jira cards named there.

| ID | Type | Source | Reason | Priority | Depends on | Verified by |
|---|---|---|---|---|---|---|
| UR-01 | U, F | G4 | Without tickets there is no system | M | SR-01, SR-02 | API test, web page |
| UR-02 | U, F | B | Problems sometimes solve themselves | S | SR-04, SR-05 | Service test |
| UR-03 | U, F | G4 | Somebody has to distribute the work | M | SR-06 | Service and API test |
| UR-04 | U, F | G4 | This is the daily work of an agent | M | SR-05, SR-07 | Service test |
| UR-05 | U, F | G4 | A solution does not always last | M | SR-09 | Service test |
| UR-06 | U, F | G4 | Problems of the service become visible | S | SR-11, SR-14 | Unit test |
| UR-07 | U, N | B | Requesters get no training | S | UR-01 | Trial (NFR-03) |
| SR-01 | S, F | B | Agents need enough information | M | - | Unit test |
| SR-02 | S, F | B, domain | A fair order of the tickets | M | SR-01 | Unit test, all 9 cases |
| SR-03 | S, F | G4, domain | Urgent tickets need shorter deadlines | M | SR-02 | Unit test |
| SR-04 | S, F | G4, domain | Nobody can skip a step | M | - | Unit test |
| SR-05 | S, F | G4, domain | Not everybody may change everything | M | SR-04 | Service and API test |
| SR-06 | S, F | B, domain | Protects the agents from overload | M | SR-04, SR-05 | Service and API test |
| SR-07 | S, F | G4, domain | The requester must understand the solution | M | SR-04, SR-05 | Service test |
| SR-08 | S, F | B, domain | Shows why nothing happens | S | SR-04, SR-05 | Service test |
| SR-09 | S, F | G4, domain | Reopening must end at some point | M | SR-07 | Service test |
| SR-10 | S, F | B, domain | Solved tickets do not stay open forever | S | SR-07, SR-09 | Unit test |
| SR-11 | S, F | G4, domain | Missed deadlines must be visible | M | SR-03 | Unit test, fault injection |
| SR-12 | S, F | B | No change gets lost | S | - | Service test |
| SR-13 | S, F | B | It must be clear who did what | M | SR-04 | Service test |
| SR-14 | S, F | G4 | The figures for UR-06 | S | SR-11 | Unit test |
| SR-15 | S, F | B | A restart must not delete the tickets | M | - | Integration test |
| SR-16 | S, F | G4, client | Forgotten tickets get attention. The course also asks for a change of an implemented rule | M | SR-03, SR-11 | Service test |
| SR-17 | S, F | G | The operator sees if the system runs | M | - | Integration test |
| SR-18 | S, N | G | Tickets can contain private things | M | - | Integration test |
| NFR-01, NFR-02 | S, N | B | Waiting is annoying | S | SR-14, UR-01 | Measurement |
| NFR-03 | U, N | B | Makes UR-07 measurable | S | UR-07 | Trial |
| NFR-04 | S, N | B | The limit must also hold under load | C | SR-06, SR-12 | Concurrency test |
| NFR-05 | S, N | B | Every change needs a name | M | SR-05 | API test |
| NFR-06 | S, N | G | Other people must be able to run it | M | SR-17 | Trial installation |
| NFR-07 | S, N | G | About our development, not visible to users | M | - | CI |
| DR-02 | S, N | G | About our development, not visible to users | M | - | CI, rollback rehearsal |

## 13. Glossary

| Word | Meaning in this document |
|---|---|
| Ticket | One reported problem with everything that belongs to it |
| Impact | How many people or how much work the problem affects |
| Urgency | How soon it has to be solved |
| Priority | P1 to P4, derived from impact and urgency |
| First response | The moment when the agent starts work for the first time |
| Deadline | The latest time for the first response or for the resolution |
| Overdue | A deadline has passed and the ticket is still open, see SR-11 |
| Active ticket | ASSIGNED, IN_PROGRESS or WAITING_FOR_REQUESTER, counts for the limit of 5 |
| Resolved | The agent says the problem is solved, the requester can still reopen |
| Closed | Finished for good |
| Escalation | Raising the priority of a ticket nobody has reacted to |
| History entry, event | One line in the history of a ticket |
| Calendar hours | All 24 hours of all 7 days |

## 14. History

### 14.1 This document

| Version | Date | Change |
|---|---|---|
| 0.1 | 2026-12-24 | First draft from the Jira cards, the starter guide and the code |
| 0.2 | 2026-12-25 | Rewritten in simpler language, state of the work updated |
| 0.3 | 2026-12-25 | Added stakeholders, use cases, parts of the program, class and sequence diagrams, scenarios, FS-1, FS-2, attributes, glossary and this history. NFR-01 and NFR-02 separated |
| 0.4 | 2026-12-25 | Section 1 replaced by a text supplied by Yunus, corrected to match the project |
| 0.5 | 2026-12-25 | Reasons for the clock, the file storage and Docker in section 5 written by Yunus, corrected with the AI tool |
| 0.6 | 2026-12-25 | Proposals for points 5, 6 and 8 in section 8, based on answers by Mehmet and corrected with the AI tool; priorities of UR-05, SR-09 and SR-16 raised |
| 0.7 | 2026-12-25 | S-2 rewritten and step 6 of FS-1 explained from the answers by Mehmet, corrected with the AI tool |
| 0.8 | 2026-12-25 | Interview with the simulated client added, SR-16 decided, CHG-01 updated |
| 0.9 | 2026-12-27 | State of the work, API table and permissions updated. Remarks by Mehmet: the title is stored without spaces at the ends, the status table was out of date. Points 5, 8 and 9 in section 8 answered by Mehmet. Outside review, CHG-02, results of the trials |
| 1.0 | 2026-12-27 | Reopening, timed rules and dashboard are connected. State of every requirement for release 1.0.0, client acceptance (CD-38) |

Version 1.0 is the first baseline. Seven of the rules were reviewed by a person outside the team (version 0.9), not the whole
document.

### 14.2 Requested changes of requirements

| ID | Requested by | Reason | Affects | Impact | Decision | Implementation |
|---|---|---|---|---|---|---|
| CHG-01 | Change challenge of Topic 4 in the course guide, details from the simulated client | A flag alone does not help if nobody looks at it | SR-11, SR-13, SR-16 | New rule and new history entry. Tests that expect an unchanged priority of an overdue ticket must be checked and replaced where they contradict SR-16 | Accepted on 2026-12-25 by the simulated client (Yunus). First plan (one step, at once, new deadline) replaced by: 24 h, then one step every 2 h, deadlines unchanged | CD-24 (C14, C14b), PR #14. Connected in CD-33 (C33), PR #17, and by the timer (C27), PR #18 |
| CHG-02 | P3, a student from outside the team, in the review of the rules (CD-27) | Waiting another 24 h after a missed first response is much too long, for example on the day of an exam | SR-16 | One constant and two test classes. More tickets reach P1 on the same day | Accepted on 2026-12-27 by Yunus and Mehmet. The student named no number, the 4 h were chosen by the team | CD-36 (C26), PR #15 |

CD-31 is not in this table. There the code measured the title in the wrong way and was corrected, the requirement itself did
not change.
