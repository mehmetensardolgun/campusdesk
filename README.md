# CampusDesk starter kit (answer key — AI-assisted)

This is a **skeleton + guidance**, not finished work and not your evidence.
- `src/` skeleton: enums, ports, in-memory repository, test utilities, `pom.xml` (Java 21, JUnit 5, JaCoCo gate 80 % on core+service).
- `answer-key/C01`, `C02`: red / green / refactor patches for the first two TDD cycles (`git apply`).
- `docs/tdd-playbook.md`: test sketches for the remaining cycles.
- `.github/workflows/ci.yml`, `Dockerfile`, `docker-compose.yml`: unverified templates (not executed in the authoring sandbox; Maven Central was blocked there). The `App` main class, `/health` and the HTTP layer are written by the team in later cycles.

Rules: commit your own RED, GREEN, REFACTOR revisions, run the real tests yourself (`mvn -B verify`) and store the real output. Log every AI use. Never submit the answer key output as your evidence.
