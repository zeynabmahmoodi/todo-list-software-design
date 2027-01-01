# CLI / Service / Repository responsibility matrix

| User story | CLI responsibility | Service responsibility | Repository responsibility |
|---|---|---|---|
| 1 Register | Read username/password; show result | Normalize and validate inputs, hash password, register account | Find username; save user |
| 2 Login | Read credentials; show success/error | Verify credentials and establish session | Find user by username |
| 3 Logout | Receive logout command | Clear authenticated session | None |
| 4 Create list | Read list name | Require login, normalize/validate name, check per-user uniqueness | Check name; save list |
| 5 View lists | Display ID/name/remaining count | Require login and calculate pending count | Find owner's lists and tasks per list |
| 6 Delete list | Read list ID and show result | Check ownership and reject any non-empty list | Find list/tasks; delete list |
| 7 Add task | Read list ID/title/priority/deadline | Check ownership and validate all values | Save task |
| 8 View tasks | Display task fields and empty message | Check list ownership and retrieve tasks | Find list and tasks |
| 9 Edit task | Read ID and new values | Check ownership/status; validate all values before update | Find and update task |
| 10 Change status | Read ID and target status | Check ownership and reject same status | Find and update task |
| 11 Delete task | Ask for confirmation | Check ownership and honor cancellation | Find and delete task |
| 12 View overdue | Display overdue tasks | Filter pending tasks with past deadline and sort by date then ID | Find owner's lists and all tasks |
