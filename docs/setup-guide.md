# Setup guide (to be completed in week 5 and tested by an independent person)
Prerequisites: Docker (or JDK 21 + Maven 3.9). Build/test: `mvn -B verify`. Run: `docker compose up --build`, then `curl localhost:8080/health`.
Reset data: `docker compose down -v`. Rollback (PowerShell, example for version 0.9.0): `$env:CAMPUSDESK_VERSION="0.9.0"; docker compose up -d --no-build --wait` starts the previously tagged image; the data volume is kept (see data-compatibility note in Part 8). Rehearsal: `powershell -ExecutionPolicy Bypass -File scripts\rollback-rehearsal.ps1`.
