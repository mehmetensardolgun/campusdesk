# Performance check (CD-25, NFR-01 and NFR-02)

Measured on 2026-12-26 by Yunus Eren Kasikci at commit aed361a. The complete output is in `result.txt`.

| Requirement | Measured | p95 | Limit | Result |
|---|---|---|---|---|
| NFR-01 | 30 dashboard queries on 5,000 tickets in memory | 1.2 ms | 500 ms | Passed |
| NFR-02 | 50 calls of `POST /tickets`, one after the other, starting with 1,000 stored tickets | 44.3 ms | 200 ms | Passed |

**Environment:** a Docker container with 2 processors and 4 GB of memory on Yunus's Windows PC, Java 21 (heap up to 3 GB).
Before each measurement the same action ran 200 times as a warm-up. The program is `PerformanceCheck` in `src/test`. It is
started by hand and is not part of the build, because the times depend on the computer.

**How to repeat it** (PowerShell, in the project folder):

```powershell
mvn -B -q test-compile
docker run --rm --cpus 2 --memory 4g -v "${PWD}\target:/t:ro" eclipse-temurin:21-jre sh -c "java -XX:MaxRAMPercentage=75 -cp /t/classes:/t/test-classes com.campusdesk.PerformanceCheck 2>/dev/null"
```

**Limits of this result**

- NFR-01 measures the calculation `DashboardStats.of` together with reading all tickets. The dashboard method of
  `TicketService` does not exist yet (CD-33). The check has to be repeated when it is finished.
- The caller and the server run on the same computer, so the time of a real network is not included.
- The requests come one after the other. Many users at the same time were not measured.
