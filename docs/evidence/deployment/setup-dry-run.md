# Setup guide: dry run by a developer

This is **not** the independent setup test (CD-29). The person below develops the product.

- Date and person: 2026-12-25, Yunus Eren Kasikci
- Environment: Windows 11, Docker Desktop 4.103.0 already installed
- Revision: fa22a68, cloned from GitHub into the new folder `campusdesk-clean`
- Guide: `docs/setup-guide.md`, part A, steps 3 to 5

| Step | Result |
|---|---|
| `docker compose up --build -d --wait` | Finished at 11:13:32; image built in 17.5 s, container healthy after 11.0 s |
| http://localhost:8080/health | status UP, version 1.0.0-SNAPSHOT |
| Other port with `CAMPUSDESK_PORT=8081` | http://localhost:8081/health: status UP |
| `docker compose down -v` | Container, volume and network removed |

Where it got stuck: the first attempt was started in the wrong folder and gave
`no configuration file provided: not found`. The guide already lists this message with its solution.

Limits: Docker Desktop was not installed again, and the base images were on the computer from the day before. A first
installation on another computer takes longer. The repository was cloned with Git instead of downloading the ZIP file.
