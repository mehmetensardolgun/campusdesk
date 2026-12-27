# Installation by somebody outside the team (CD-29, NFR-06)

**Requirement:** somebody who does not program can start the release with our guide in at most 15 minutes.

**Result on 2026-12-27:** the program ran after 7 minutes (15:58 to 16:05), with one hint from the team.

| | |
|---|---|
| Installer | A relative of Yunus, not a member of the team, no programming knowledge, no translation tool used |
| Material | The ZIP file of the branch `main` from GitHub, with `docs/setup-guide.md`, Part A from step 2 |
| Computer | The Windows 11 computer of Yunus. Docker Desktop was already installed and running |
| End | http://localhost:8080/health shows status UP (step 4 of the guide). `docker compose ls` shows that the program was started from the extracted folder on the desktop (`campusdesk-main`) and not from the folder of the team |

## What happened

1. **First attempt, 15:02 to 15:05, not counted.** The page that opened had the address of the public link of the
   team and not `localhost`. So it did not show that the installation worked.
2. **Second attempt.** The program of the team was stopped before. At 16:00 the installer was stuck in step 3: the word
   `powershell` was typed into the internet browser instead of the folder window, together with the signs ` that Notepad shows.
   The table for problems in the guide did not help. At 16:02 Yunus explained the difference.
3. After this the installer finished alone.

## What we changed

| Before | After |
|---|---|
| "Click the address bar of the folder window" | Says that File Explorer is meant and not the internet browser, and where the address bar is |
| Nothing about the signs ` | Explains at the beginning that they are not typed |
| No entry in the table for problems | New entry for the message of the browser |

The new text has not been tried with another person yet.

## Limits

- The installation of Docker itself was not measured, and parts of the download were already on the computer. The first start on
  a new computer takes longer.
- The installer had seen the guide in the first attempt.
- The times are taken from messages, so they are exact to about one minute.
