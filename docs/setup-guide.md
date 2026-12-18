# Setup guide (to be completed in week 5 and tested by an independent person)
Prerequisites: Docker (or JDK 21 + Maven 3.9). Build/test: `mvn -B verify`. Run: `docker compose up --build`, then `curl localhost:8080/health`.
Reset data: `docker compose down -v`. Rollback: start the previously tagged image (see data-compatibility note in Part 8).
