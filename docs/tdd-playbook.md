# CampusDesk TDD playbook, cycles C03-C14

**Read this first.** Everything below is *guidance from an AI-assisted answer key* (Claude). The sketches are not your evidence.
The cycle owner must write or adapt the test themselves, run it **Red first** (an assertion failure, never a compile error or missing class), commit Red, then Green, then Refactor, and store the **real** output in `evidence/tdd/Cxx/` (first line: `git rev-parse HEAD`). "Expected Red" texts are what you should *roughly* see, not recorded output. **Log every AI use** (date, tool, what you adopted, how you verified) in `docs/templates/ai_usage_log.md`. A test you cannot explain is not yours. Commit style: `CD-Cxx RED|GREEN|REFACTOR: ...` on branch `cycle/Cxx-slug` (Part 6, Part 7).

## Shared conventions

- Rules come from PART-04: workload limit **5**, reopen window **72 h inclusive** (`now <= resolvedAt + 72 h`), max **2** reopenings, note length **10** after trim, overdue strictly after the deadline, check order *existence, permission, version, transition, input, business limit* (PR-1).
- The repo has no service layer yet. The names `SlaPolicy`, `TransitionPolicy`, `OverduePolicy`, `TicketService`, `Dashboard` are **suggestions** (core = pure rules, service = orchestration); rename freely, keep the packages `com.campusdesk.core` / `.service` (NFR-07 scope).
- Red stub = the class compiles but returns a wrong or absent result (`return created;`, `return ticket;`, empty method). Never a missing class.
- Service test classes start with this scaffold (imports as in `TicketValidatorTest`, plus `Fixtures`, `MutableClock`, `Duration`, `Instant`):

```java
class TicketServiceXxxTest {                        // package com.campusdesk.service
    private final MutableClock clock = new MutableClock(Fixtures.T0);
    private final InMemoryTicketRepository repo = new InMemoryTicketRepository();
    private final TicketService service = new TicketService(repo, Fixtures.users(), clock);

    private Ticket saved(Ticket t) { return repo.save(t); }
    private static void assertCode(ErrorCode c, org.junit.jupiter.api.function.Executable e) {
        assertEquals(c, assertThrows(DeskException.class, e).getCode());
    }
}
```
- "Unchanged" assertions check three things: status, `getVersion()`, `getEvents().size()` (a failed operation changes nothing, SR-13).
- `Fixtures.ticketIn` builds a P3 ticket directly in any state (arrange only).

## C03 - SLA deadlines (SR-03, CD-04)

Test `core/SlaPolicyTest`: `firstResponseDeadlinesPerPriority`, `resolutionDeadlinesPerPriority`, `deadlinesUseCalendarHours`.
```java
@Test void resolutionDeadlinesPerPriority() {
    Instant c = clock.instant();                                    // Mon 09:00
    assertEquals(c.plus(Duration.ofHours(4)),   SlaPolicy.resolutionDue(Priority.P1, c));
    assertEquals(c.plus(Duration.ofHours(24)),  SlaPolicy.resolutionDue(Priority.P2, c));
    assertEquals(c.plus(Duration.ofHours(72)),  SlaPolicy.resolutionDue(Priority.P3, c));
    assertEquals(c.plus(Duration.ofHours(120)), SlaPolicy.resolutionDue(Priority.P4, c));
}
@Test void deadlinesUseCalendarHours() {                            // A-04, no business hours
    assertEquals(Instant.parse("2026-11-09T17:00:00Z"),
            SlaPolicy.resolutionDue(Priority.P3, Instant.parse("2026-11-06T17:00:00Z")));
}
```
First response: P1 1 h, P2 4 h, P3 8 h, P4 24 h (same shape).
**Green:** `switch (priority)` returning `created.plus(Duration.ofHours(n))` per DT-1 SLA table.
**Red:** stub returns `created`; expect `expected: <...T10:00:00Z> but was: <...T09:00:00Z>`. Wrong value, not an environment error.
**Refactor:** replace two switches by one `EnumMap<Priority, Sla>` (`record Sla(Duration first, Duration resolution)`); C14 reuses it.

## C04 - Invalid transitions (SR-04, CD-05)

Test `core/TransitionPolicyTest`: `allowedTransitionsPass`, `newCannotBeResolved`, `terminalStatesAcceptNothing`, `rejectedTransitionLeavesTicketUnchanged`.
```java
private static void rejected(TicketStatus from, TicketStatus to) {
    Ticket t = Fixtures.ticketIn("T-0001", from, Fixtures.REQ1, Fixtures.AGT1, Fixtures.T0);
    DeskException e = assertThrows(DeskException.class, () -> TransitionPolicy.requireAllowed(t, to));
    assertEquals(ErrorCode.INVALID_TRANSITION, e.getCode());
    assertEquals(from, t.getStatus()); assertEquals(0, t.getVersion()); assertTrue(t.getEvents().isEmpty());
}
@Test void terminalStatesAcceptNothing() {
    for (TicketStatus to : TicketStatus.values()) { rejected(TicketStatus.CLOSED, to); rejected(TicketStatus.CANCELLED, to); }
}
```
`allowedTransitionsPass` lists NEW>ASSIGNED, NEW>CANCELLED, ASSIGNED>IN_PROGRESS, ASSIGNED>CANCELLED, IN_PROGRESS>WAITING_FOR_REQUESTER, IN_PROGRESS>RESOLVED, WAITING_FOR_REQUESTER>IN_PROGRESS, RESOLVED>CLOSED, RESOLVED>IN_PROGRESS with `assertDoesNotThrow`. *PART-04 refers to a "transition table" I could not find as a table; this list is derived from FS-1..3 and CD-05..CD-21. Confirm it against your table.*
**Green:** `Map<TicketStatus, Set<TicketStatus>> ALLOWED` (EnumMap); throw `INVALID_TRANSITION` if `to` is not in `ALLOWED.get(t.getStatus())`; no mutation.
**Red:** stub with empty body: `Expected DeskException to be thrown, but nothing was thrown` (`allowedTransitionsPass` stays green, which is fine; at least one test must fail).
**Refactor:** none needed beyond making the table `Map.copyOf`/unmodifiable.

## C05 - Only the assignee starts work (SR-05, CD-06)

Test `service/TicketServiceStartWorkTest`: `otherAgentIsForbidden`, `requesterIsForbidden`, `assigneeStartsWork`.
```java
@Test void otherAgentIsForbidden() {
    Ticket t = saved(Fixtures.ticketIn("T-0001", TicketStatus.ASSIGNED, Fixtures.REQ1, Fixtures.AGT1, Fixtures.T0));
    assertCode(ErrorCode.FORBIDDEN, () -> service.startWork(Fixtures.AGT2, "T-0001", t.getVersion()));
    Ticket after = repo.findById("T-0001").orElseThrow();
    assertEquals(TicketStatus.ASSIGNED, after.getStatus()); assertEquals(0, after.getEvents().size());
}
@Test void assigneeStartsWork() {
    saved(Fixtures.ticketIn("T-0001", TicketStatus.ASSIGNED, Fixtures.REQ1, Fixtures.AGT1, Fixtures.T0));
    clock.advance(Duration.ofMinutes(30));
    Ticket t = service.startWork(Fixtures.AGT1, "T-0001", 0);
    assertEquals(TicketStatus.IN_PROGRESS, t.getStatus());
    assertEquals(clock.instant(), t.getFirstResponseAt());
    assertEquals(1, t.getVersion()); assertEquals(1, t.getEvents().size());
}
```
**Green:** load ticket (`NOT_FOUND`), compare `callerId` with `getAssigneeId()` (`FORBIDDEN`), `TransitionPolicy.requireAllowed`, set status and `firstResponseAt`, version+1, add `TicketEvent`, save.
**Red:** stub `return repo.findById(id).orElse(null)`: `Expected DeskException to be thrown, but nothing was thrown`; `expected: <IN_PROGRESS> but was: <ASSIGNED>`.
**Refactor:** extract private `load(id)` and `recordChange(ticket, actor, from, to, note)`.

## C06 - Workload limit 5 (SR-06, CD-07)

Test `service/TicketServiceAssignTest`: `fifthTicketIsAccepted`, `sixthTicketIsRejected`, `nonAgentAssigneeIsRejected`, `requesterCannotAssign`, `reassignToSameAgentIsNotCountedTwice`.
```java
private void agentHasActive(String agent, int n) {
    for (int i = 1; i <= n; i++)
        saved(Fixtures.ticketIn("A-" + i, TicketStatus.IN_PROGRESS, Fixtures.REQ2, agent, Fixtures.T0));
}
@Test void sixthTicketIsRejected() {
    agentHasActive(Fixtures.AGT1, 5);
    saved(Fixtures.ticketIn("T-0001", TicketStatus.NEW, Fixtures.REQ1, null, Fixtures.T0));
    assertCode(ErrorCode.WORKLOAD_LIMIT, () -> service.assign(Fixtures.SUP, "T-0001", Fixtures.AGT1, 0));
    Ticket t = repo.findById("T-0001").orElseThrow();
    assertEquals(TicketStatus.NEW, t.getStatus()); assertNull(t.getAssigneeId()); assertEquals(0, t.getEvents().size());
}
@Test void fifthTicketIsAccepted() {            // 4 active, then the 5th
    agentHasActive(Fixtures.AGT1, 4);
    saved(Fixtures.ticketIn("T-0001", TicketStatus.NEW, Fixtures.REQ1, null, Fixtures.T0));
    assertEquals(TicketStatus.ASSIGNED, service.assign(Fixtures.SUP, "T-0001", Fixtures.AGT1, 0).getStatus());
}
```
**Green:** supervisor-only (`FORBIDDEN`); assignee must exist with `Role.AGENT` (`VALIDATION_ERROR`); `active = repo.countActiveAssignedTo(id) - (same agent already holds this active ticket ? 1 : 0)`; `if (active >= 5) throw WORKLOAD_LIMIT`; then set assignee, `NEW -> ASSIGNED`, version+1, event.
**Red:** stub returns the stored ticket: `expected: <ASSIGNED> but was: <NEW>`; `Expected DeskException ... nothing was thrown`.
**Refactor:** `static final int WORKLOAD_LIMIT = 5;` named constant. Atomicity is deliberately left to C11.

## C07 - Resolve note and waiting reason (SR-07, SR-08, CD-08, CD-09)

Test `service/TicketServiceResolveTest`: `nineCharNoteRejected`, `tenCharNoteResolves`, `noteIsTrimmedBeforeMeasuring`, `resolveOnlyFromInProgress`, `blankWaitReasonRejected`, `waitReasonStored`.
```java
@Test void nineCharNoteRejected() {
    saved(Fixtures.ticketIn("T-0001", TicketStatus.IN_PROGRESS, Fixtures.REQ1, Fixtures.AGT1, Fixtures.T0));
    assertCode(ErrorCode.VALIDATION_ERROR, () -> service.resolve(Fixtures.AGT1, "T-0001", "123456789", 0));
    assertCode(ErrorCode.VALIDATION_ERROR, () -> service.resolve(Fixtures.AGT1, "T-0001", " 123456789 ", 0));
    assertEquals(TicketStatus.IN_PROGRESS, repo.findById("T-0001").orElseThrow().getStatus());
}
@Test void tenCharNoteResolves() {
    saved(Fixtures.ticketIn("T-0001", TicketStatus.IN_PROGRESS, Fixtures.REQ1, Fixtures.AGT1, Fixtures.T0));
    Ticket t = service.resolve(Fixtures.AGT1, "T-0001", "1234567890", 0);
    assertEquals(TicketStatus.RESOLVED, t.getStatus()); assertEquals(clock.instant(), t.getResolvedAt());
}
@Test void blankWaitReasonRejected() {
    saved(Fixtures.ticketIn("T-0001", TicketStatus.IN_PROGRESS, Fixtures.REQ1, Fixtures.AGT1, Fixtures.T0));
    assertCode(ErrorCode.VALIDATION_ERROR, () -> service.waitForRequester(Fixtures.AGT1, "T-0001", "   ", 0));
}
```
`resolveOnlyFromInProgress`: an ASSIGNED ticket with a *short* note yields `INVALID_TRANSITION` (transition is checked before input, PR-1).
**Green:** assignee check, `requireAllowed`, `note == null || note.trim().length() < 10` gives `VALIDATION_ERROR`, set note/`resolvedAt`/status, version+1, event; waiting: `reason == null || reason.isBlank()` gives `VALIDATION_ERROR`, store `waitReason`.
**Red:** stub returns ticket unchanged: no exception for 9 chars; `expected: <RESOLVED> but was: <IN_PROGRESS>`.
**Refactor:** reuse the private length helper idea from `TicketValidator` (`requireMinLength`) in a shared package-private class.

## C08 - Reopen window and limit (SR-09, CD-10, DT-2, FS-2)

Test `service/TicketServiceReopenTest`: `reopenExactlyAt72HoursIsAllowed`, `reopenOneSecondLateIsRejected`, `thirdReopenIsRejected`, `nonRequesterIsForbidden`, `notResolvedIsInvalidTransition`, `windowAndLimitBothViolatedGivesReopenNotAllowed`.
```java
private Ticket resolvedAtT0(int reopens) {
    Ticket t = Fixtures.ticketIn("T-0001", TicketStatus.RESOLVED, Fixtures.REQ1, Fixtures.AGT1, Fixtures.T0);
    t.setResolvedAt(Fixtures.T0); t.setReopenCount(reopens);
    return saved(t);
}
@Test void reopenExactlyAt72HoursIsAllowed() {
    resolvedAtT0(0);
    clock.set(Fixtures.T0.plus(Duration.ofHours(72)));
    Ticket t = service.reopen(Fixtures.REQ1, "T-0001", 0);
    assertEquals(TicketStatus.IN_PROGRESS, t.getStatus()); assertEquals(1, t.getReopenCount()); assertNull(t.getResolvedAt());
}
@Test void reopenOneSecondLateIsRejected() {
    resolvedAtT0(0);
    clock.set(Fixtures.T0.plus(Duration.ofHours(72)).plusSeconds(1));
    assertCode(ErrorCode.REOPEN_NOT_ALLOWED, () -> service.reopen(Fixtures.REQ1, "T-0001", 0));
    Ticket t = repo.findById("T-0001").orElseThrow();
    assertEquals(TicketStatus.RESOLVED, t.getStatus()); assertEquals(0, t.getReopenCount());
}
```
`thirdReopenIsRejected` uses `resolvedAtT0(2)` at `T0 + 1 h`. `reopenCount` 1 must still succeed (add that case).
**Green:** requester check (`FORBIDDEN`), `RESOLVED` check (`INVALID_TRANSITION`), `if (now.isAfter(resolvedAt.plus(72h))) throw REOPEN_NOT_ALLOWED`, `if (reopenCount >= 2) throw ...`, then `IN_PROGRESS`, count+1, `resolvedAt = null`, version+1, event. Reopening ignores the workload limit (ASM-RO).
**Red:** stub returns the ticket: `Expected DeskException ... nothing was thrown`, `expected: <IN_PROGRESS> but was: <RESOLVED>`.
**Refactor:** extract `ReopenPolicy.check(ticket, caller, now)` (pure, reusable for the controlled fault injection in Part 7.6: `!now.isAfter(deadline)` to `now.isBefore(deadline)` must make `reopenExactlyAt72HoursIsAllowed` fail).

## C09 - Overdue only strictly after the deadline (SR-11, CD-11)

Test `core/OverduePolicyTest` + one sweep test: `notOverdueExactlyAtDeadline`, `overdueOneSecondAfter`, `respondedTicketIsNotFirstResponseOverdue`, `resolutionDeadlineOverdue`, `sweepFlagsButKeepsPriority`.
```java
@Test void overdueOneSecondAfter() {
    Ticket t = Fixtures.ticketIn("T-0001", TicketStatus.ASSIGNED, Fixtures.REQ1, Fixtures.AGT1, Fixtures.T0); // first response due T0+8h
    Instant due = t.getFirstResponseDue();
    assertFalse(OverduePolicy.isFirstResponseOverdue(t, due));
    assertTrue(OverduePolicy.isFirstResponseOverdue(t, due.plusSeconds(1)));
}
@Test void sweepFlagsButKeepsPriority() {          // v1 behaviour, replaced in C14
    saved(Fixtures.ticketIn("T-0001", TicketStatus.ASSIGNED, Fixtures.REQ1, Fixtures.AGT1, Fixtures.T0));
    clock.set(Fixtures.T0.plus(Duration.ofHours(8)).plusSeconds(1));
    assertEquals(1, service.flagOverdue());
    Ticket t = repo.findById("T-0001").orElseThrow();
    assertTrue(t.isOverdueFlagged()); assertEquals(Priority.P3, t.getPriority());
}
```
**Green:** `now.isAfter(due) && t.getFirstResponseAt() == null && t.getStatus().isOpenForSla()`; resolution variant on `getResolutionDue()`; `flagOverdue()` loops `repo.findAll()`, sets the flag, saves, returns the count.
**Red:** stub returns `false` / `0`: `expected: <true> but was: <false>`. The "at deadline" assertion already passes, so keep both in one method only if the first failing line is the +1 s one.
**Refactor:** pass `Instant now` explicitly (no hidden `Instant.now()`); share the `isOpenForSla` filter.

## C10 - Optimistic concurrency (SR-12, CD-12)

Test `service/TicketServiceVersionTest`: `staleVersionIsRejectedWithoutChange`, `matchingVersionIncrements`, `secondWriterWithSameVersionGetsConflict`.
```java
@Test void secondWriterWithSameVersionGetsConflict() {
    Ticket t = Fixtures.ticketIn("T-0001", TicketStatus.ASSIGNED, Fixtures.REQ1, Fixtures.AGT1, Fixtures.T0);
    t.setVersion(3); saved(t);
    assertEquals(4, service.startWork(Fixtures.AGT1, "T-0001", 3).getVersion());
    assertCode(ErrorCode.CONFLICT, () -> service.startWork(Fixtures.AGT1, "T-0001", 3));
    assertEquals(4, repo.findById("T-0001").orElseThrow().getVersion());
}
```
Add a stale-version case for `assign` and `resolve` (every mutating method, SR-12). Expected version is checked *after* permission and *before* transition (PR-1).
**Why this is a real Red:** until now the methods never compared `expectedVersion`; the first write passes, the second wrongly succeeds or fails with `INVALID_TRANSITION` instead of `CONFLICT`.
**Red:** `Expected DeskException ... nothing was thrown` or `expected: <CONFLICT> but was: <INVALID_TRANSITION>`.
**Green:** `if (t.getVersion() != expectedVersion) throw new DeskException(CONFLICT, ...)` in the shared load step.
**Refactor:** merge `load` + permission + version check into `loadFor(id, expectedVersion)`; remove duplicated checks.

## C11 - Concurrent assignment (NFR-04, CD-13, S-2)

Test `service/WorkloadConcurrencyTest`: `fiftyConcurrentAssignsYieldExactlyFive` as `@RepeatedTest(20)`.
```java
@RepeatedTest(20)
void fiftyConcurrentAssignsYieldExactlyFive() throws Exception {
    InMemoryTicketRepository inner = new InMemoryTicketRepository();
    TicketService svc = new TicketService(new SlowCountRepository(inner), Fixtures.users(), clock);
    for (int i = 1; i <= 50; i++) inner.save(Fixtures.ticketIn("N-" + i, TicketStatus.NEW, Fixtures.REQ1, null, Fixtures.T0));
    ExecutorService pool = Executors.newFixedThreadPool(50);
    CountDownLatch go = new CountDownLatch(1);
    List<Future<Boolean>> results = new ArrayList<>();
    for (int i = 1; i <= 50; i++) {
        String id = "N-" + i;
        results.add(pool.submit(() -> { go.await();
            try { svc.assign(Fixtures.SUP, id, Fixtures.AGT1, 0); return true; }
            catch (DeskException e) { assertEquals(ErrorCode.WORKLOAD_LIMIT, e.getCode()); return false; } }));
    }
    go.countDown();
    long ok = 0; for (Future<Boolean> f : results) if (f.get()) ok++;
    pool.shutdown();
    assertEquals(5, ok);
    assertEquals(5, inner.countActiveAssignedTo(Fixtures.AGT1));
}
```
`SlowCountRepository` is a test-only decorator implementing `TicketRepository` that delegates everything and sleeps ~5 ms inside `countActiveAssignedTo`. It widens the check-then-act window so Red is reliable instead of a lucky race. It is a test double, not production code.
**Red:** with the C06 implementation, `expected: <5> but was: <50>` (or another number above 5). If it passes by luck, it is not a valid Red: increase the delay.
**Green:** `ConcurrentHashMap<String,Object> agentLocks`; wrap workload check + save in `synchronized (agentLocks.computeIfAbsent(assigneeId, k -> new Object()))`.
**Refactor:** private `withAgentLock(agentId, Supplier<T>)`.

## C12 - Dashboard (SR-14, CD-14)

Test `service/TicketServiceDashboardTest`: `countsByStatusAndPriority`, `overdueCount`, `averageResolutionHours`, `averageIsZeroWithoutResolvedTickets`, `requesterIsForbidden`.
```java
@Test void averageResolutionHours() {
    Ticket a = Fixtures.ticketIn("T-1", TicketStatus.CLOSED, Fixtures.REQ1, Fixtures.AGT1, Fixtures.T0);
    a.setResolvedAt(Fixtures.T0.plus(Duration.ofHours(2)));
    Ticket b = Fixtures.ticketIn("T-2", TicketStatus.RESOLVED, Fixtures.REQ1, Fixtures.AGT1, Fixtures.T0);
    b.setResolvedAt(Fixtures.T0.plus(Duration.ofHours(4)));
    saved(a); saved(b);
    assertEquals(3.0, service.dashboard(Fixtures.SUP).averageResolutionHours(), 0.0001);
}
@Test void requesterIsForbidden() {
    assertCode(ErrorCode.FORBIDDEN, () -> service.dashboard(Fixtures.REQ1));
}
```
For counts, set priorities with `t.setPriority(...)` and assert `byStatus().get(TicketStatus.NEW)` etc.
**Green:** `record Dashboard(Map<TicketStatus,Long> byStatus, Map<Priority,Long> byPriority, long overdue, double averageResolutionHours)`; stream over `findAll()`, `Collectors.groupingBy`, average over tickets with `resolvedAt != null`.
**Red:** stub returns an empty `Dashboard`: `expected: <3.0> but was: <0.0>`; `FORBIDDEN` test: nothing thrown.
**Refactor:** `Dashboard.of(List<Ticket>, Instant now)` as a static factory. *PART-04 does not say what the average is when nothing is resolved; 0.0 here is an assumption to confirm.*

## C13 - Auto-close (SR-10, CD-15)

Test `service/TicketServiceAutoCloseTest`: `staysResolvedExactlyAt72Hours`, `closedOneSecondLater`, `onlyResolvedTicketsAreTouched`, `secondSweepIsNoOp`.
```java
@Test void closedOneSecondLater() {
    Ticket t = Fixtures.ticketIn("T-0001", TicketStatus.RESOLVED, Fixtures.REQ1, Fixtures.AGT1, Fixtures.T0);
    t.setResolvedAt(Fixtures.T0); saved(t);
    clock.set(Fixtures.T0.plus(Duration.ofHours(72)));
    assertEquals(0, service.autoCloseResolved());
    clock.advance(Duration.ofSeconds(1));
    assertEquals(1, service.autoCloseResolved());
    Ticket after = repo.findById("T-0001").orElseThrow();
    assertEquals(TicketStatus.CLOSED, after.getStatus());
    assertEquals("SYSTEM", after.getEvents().get(0).actorId());
    assertEquals(0, service.autoCloseResolved());
}
```
**Green:** loop `findAll()`; for `RESOLVED` tickets with `now.isAfter(resolvedAt.plus(72h))` set `CLOSED`, version+1, event by `SYSTEM`, save, count.
**Red:** stub returns 0: `expected: <1> but was: <0>`.
**Refactor:** share the 72 h constant with C08 (`Policies.REOPEN_WINDOW`); the boundary (`isAfter`) is the exact complement of the reopen rule.

## C14 - CHG-01 escalation (SR-16, CD-23, S-4)

Only after CHG-01 is approved and logged. Test `service/TicketServiceEscalationTest`: `p3EscalatesToP2AfterFirstResponseDeadline`, `notEscalatedExactlyAtDeadline`, `secondRunDoesNothing`, `p1StaysP1ButSupervisorIsNotified`, `ticketWithFirstResponseIsNotEscalated`.
```java
private final List<String> notices = new ArrayList<>();
private final TicketService service = new TicketService(repo, Fixtures.users(), clock, notices::add);

@Test void p3EscalatesToP2AfterFirstResponseDeadline() {
    saved(Fixtures.ticketIn("T-0001", TicketStatus.ASSIGNED, Fixtures.REQ1, Fixtures.AGT1, Fixtures.T0));
    clock.set(Fixtures.T0.plus(Duration.ofHours(8)).plusSeconds(1));
    assertEquals(1, service.escalateOverdue());
    Ticket t = repo.findById("T-0001").orElseThrow();
    assertEquals(Priority.P2, t.getPriority()); assertTrue(t.isEscalated());
    assertEquals(Fixtures.T0.plus(Duration.ofHours(24)), t.getResolutionDue());
    assertEquals("ESCALATED", t.getEvents().get(0).type());
    assertEquals(0, service.escalateOverdue());                 // once only
}
```
**Compile-only prerequisites in the Red revision:** add `escalated` (default `false`) with `isEscalated()`/`setEscalated()` to `Ticket` *and* to `copy()`, plus `escalateOverdue()` returning 0 and the notifier constructor. Missing field/method would be a compile error, not a valid Red.
**Red:** `expected: <P2> but was: <P3>`.
**Green:** for open tickets past `firstResponseDue` with no first response and `!escalated`: `priority.raise()`, `SlaPolicy.resolutionDue(newPriority, createdAt)`, `escalated = true`, `ESCALATED` event, call the notifier; P1 stays P1 and still notifies (spec leaves the `escalated` flag for P1 open, decide and record it).
**Intentional replacement:** the C09 test `sweepFlagsButKeepsPriority` asserts the obsolete behaviour. Rewrite or remove it **in the same PR**, list it in the change log (Part 7.7), and show full-suite results before and after.
**Refactor:** merge `flagOverdue` and `escalateOverdue` into one sweep if the flag-only path is no longer needed. Persistence compatibility: reader must default `escalated` to false (Part 8.5).
