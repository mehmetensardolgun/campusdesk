# Evidence index

Single entry point for the instructor.

| | |
|---|---|
| Release tag | v1.0.0 |
| Source revision | dee7739 (tag). Documents were completed on `main` afterwards, the program did not change |
| Repository | https://github.com/mehmetensardolgun/campusdesk |
| Board | Jira project CD, https://cmpsdsktpmcbu.atlassian.net |
| Access | The repository is public for the delivery. The board needs a login, we show it in the presentation |

| Topic | Where |
|---|---|
| Final report | [../final-report.md](../final-report.md) |
| Requirements, models, scenarios, decisions, traceability | [../srs/SRS.md](../srs/SRS.md), traceability in section 6, decisions in 5.2, diagrams in 2.3, 3.2 and 9 |
| Changes of requirements | [../srs/SRS.md](../srs/SRS.md), section 14.2 (CHG-01, CHG-02) |
| Client interview | [interviews/2026-12-25-client-role-play.md](interviews/2026-12-25-client-role-play.md) |
| Review by an outside person | [interviews/2026-12-27-rule-review.md](interviews/2026-12-27-rule-review.md) |
| Client acceptance | [interviews/2026-12-27-client-acceptance.md](interviews/2026-12-27-client-acceptance.md) |
| TDD cycles, six explained examples and a changed requirement through tests | [tdd/README.md](tdd/README.md), the output of each run is in the folders beside it |
| Good examples of a cycle | [tdd/C26](tdd/C26) (changed rule), [tdd/C08](tdd/C08) (time limit), [tdd/C15b](tdd/C15b) (found by comparing with the card) |
| Acceptance scenarios as tests | `src/test/java/com/campusdesk/web/AcceptanceScenariosTest.java` |
| Fault injection | [../templates/fault_injection_record.md](../templates/fault_injection_record.md) |
| Coverage | `mvn -B verify`, then `target/site/jacoco/index.html` |
| CI history | Tab "Actions" of the repository, configuration in `.github/workflows/ci.yml` |
| Failed CI runs and their cause | [../templates/defect_log.md](../templates/defect_log.md), D-01 and D-06 |
| Defects | [../templates/defect_log.md](../templates/defect_log.md) |
| Reviews | [../templates/review_log.md](../templates/review_log.md) and the pull requests |
| Export of the board: cards, acceptance criteria, status history, flow measures | [board/README.md](board/README.md) |
| Board rules, WIP breaches, flow reviews | [board_policies.md](board_policies.md), [../templates/wip_breach_log.md](../templates/wip_breach_log.md), [../templates/flow_review_log.md](../templates/flow_review_log.md) |
| Performance | [performance/README.md](performance/README.md) |
| Trial with volunteers | [usability/README.md](usability/README.md) |
| Installation guide and independent installation | [../setup-guide.md](../setup-guide.md), [installation/README.md](installation/README.md) |
| Rollback rehearsal | [deployment/rollback.txt](deployment/rollback.txt) |
| Contributions | [../contributions](../contributions) |
| Use of AI | [../templates/ai_usage_log.md](../templates/ai_usage_log.md) |
