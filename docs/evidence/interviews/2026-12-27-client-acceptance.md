# Client acceptance

| | |
|---|---|
| Date | 2026-12-27, 20:54 to 20:56 |
| Client | Simulated client (coordinator of a university IT unit), played by Yunus Eren Kasikci, a member of the team |
| Program | Docker package, built from the branch CD-25-dashboard (commit e2c9a15; the program is the same as in `main` b730efd) |
| Scenario | S-1 of the SRS, from the report to the resolved ticket |

| Step | Expected | Seen |
|---|---|---|
| Ada reports on the page that lab 2 has no network, impact and urgency HIGH | NEW, P1 | Yes |
| Elif assigns the ticket to Cem | ASSIGNED, first response due after 1 h, resolution after 4 h | Yes |
| Deniz tries to start the ticket of Cem | Refused | Yes, `FORBIDDEN` |
| Cem starts | IN_PROGRESS | Yes |
| Cem writes only "Done" | Refused, at least 10 characters | Yes, `acceptance-resolve.png` |
| Cem writes "Replaced the broken switch" | RESOLVED | Yes, `acceptance-resolve.png` |
| Ada reloads the page | Sees RESOLVED | Yes, `acceptance-page.png` |

**Decision: accepted, with remarks.**

1. The choices for impact and urgency should be extended and made clearer. Later version, because it changes the table of priorities.
2. The user interface should be improved. Later version. Agents and supervisors have no page yet.
3. The requester should see on the page how the problem was solved. Done on the same evening: the page shows the solution and a button to reopen the ticket
   (CD-38, PR #23). Tried on the page with Docker at 21:43 to 21:45: two reopenings worked, the third one was refused,
   see `acceptance-reopen-refused.png`.

Automatic closing after 72 h was not part of the trial, it is covered by tests. The acceptance by a real IT unit is still open, because our
client is simulated.
