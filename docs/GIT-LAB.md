# Day 2 — Git and GitHub lab

Use the extracted order-management folder. Commands work in macOS Terminal,
Git Bash, WSL2 or PowerShell, unless specified. Edit files in an IDE/editor.
Never type angle-bracket placeholders into a shell; substitute actual values.
Use a private GitHub repository for training. Do not commit credentials.

## Demo 1 — Initialize and commit

    git init -b main
    git config user.name "Training Developer"
    git config user.email "training@example.com"
    git status
    git add .
    git diff --cached
    git commit -m "Initial Order Management REST API"
    git log --oneline
    git status

Use your own GitHub-associated email for attribution on a real remote.
Expected: main branch, one commit, clean working tree.
Run `mvn clean test` to establish the baseline before changes.

## Demo 2 — Working tree, staging and history

In README.md, append a sentence: "The service supports customer order tracking."
Save and run:

    git status
    git diff
    git add README.md
    git diff --cached
    git commit -m "Document order tracking capability"
    git log --oneline

Show that git diff is empty after staging and git diff --cached shows staged changes.

## Demo 3 — Remote repository and clone

In GitHub, create a private repository named order-management.
Do NOT initialize it with README, license or .gitignore.
Copy its HTTPS repository URL and substitute it for the example below.
Authenticate using your configured Git credential manager or another approved
GitHub method. Do not put passwords or tokens in commands or source files.

    git remote add origin https://github.com/YOUR-USERNAME/order-management.git
    git remote -v
    git push -u origin main

From the parent directory, clone into a different folder:

    cd ..
    git clone https://github.com/YOUR-USERNAME/order-management.git order-management-clone
    cd order-management-clone
    git log --oneline

Return to the original folder for the remaining demos.

## Demo 4 — Feature branch and merge (real Java change)

    git switch main
    git switch -c feature/order-count

Open OrderService.java and add this method inside the class:

    public long count() {
        return repository.count();
    }

Open OrderController.java and add this method inside the class:

    @GetMapping("/count")
    public long count() {
        return service.count();
    }

Open OrderApiTest.java and add this test inside the class:

    @Test
    void countOrders() throws Exception {
        mvc.perform(get("/api/orders/count")).andExpect(status().isOk());
    }

    mvn clean test
    git status
    git diff
    git add src
    git commit -m "Add total order count endpoint"
    git switch main
    git merge --no-ff feature/order-count -m "Merge order count feature"
    git log --oneline --graph --all
    git push origin main

Start the updated app and visit http://localhost:8080/api/orders/count.
Expected: 0 for an empty database, increasing as orders are created.

## Demo 5 — Controlled merge conflict

Imagine two developers want different application ports.
Both branches must start from the same commit before either is merged.

    git switch main
    git switch -c feature/port-8081

In src/main/resources/application.properties, change only
`server.port=8080` to `server.port=8081`.

    git add src/main/resources/application.properties
    git commit -m "Use port 8081 for development"
    git switch main
    git switch -c feature/port-9090

Change the original `server.port=8080` to `server.port=9090`.

    git add src/main/resources/application.properties
    git commit -m "Use port 9090 for testing"
    git switch main
    git merge feature/port-8081
    git merge feature/port-9090
    git status

Expected: CONFLICT (content) in application.properties. Open the file.
Typical markers:

    <<<<<<< HEAD
    server.port=8081
    =======
    server.port=9090
    >>>>>>> feature/port-9090

Team decision: retain default 8080 for future container labs; developers can
override it via --server.port when launching. Replace the entire conflicted
block (including markers) with `server.port=8080`.

    git add src/main/resources/application.properties
    git commit -m "Resolve port conflict and preserve default port 8080"
    git status
    git log --oneline --graph --all
    git push origin main

During a conflicted merge, git merge --abort cancels it if you want to retry.

## Demo 6 — GitHub pull request and review

    git switch -c feature/document-order-count

Add a row to the REST API table in README.md documenting GET /api/orders/count.

    git add README.md
    git commit -m "Document order count API"
    git push -u origin feature/document-order-count

In GitHub, create a pull request with base main and compare
feature/document-order-count. Add a summary and test notes. Ask a colleague
with suitable repository access to review the diff. They can comment, approve
or request changes. Merge only after the agreed review requirements are met.
After merging:

    git switch main
    git pull --ff-only origin main

In the cloned folder, run git pull --ff-only origin main and verify the new
README content. In GitHub repository settings, review collaborator permissions
and branch protection/rulesets if supported by your plan and permissions.
Avoid granting write/admin access unnecessarily.

## Demo 7 — Branching strategy discussion

Trunk-based development:
main -> short-lived feature/order-count -> pull request -> main.
Small commits; merge frequently. Keep main deployable.

GitFlow overview (illustrative):
main is released code; develop integrates features; feature branches originate
from develop. Release branches stabilize releases and hotfix branches address
urgent production fixes. Do not create unnecessary branches for this small lab.

## Troubleshooting

- "not a git repository": enter the extracted project directory.
- "remote origin already exists": inspect git remote -v; do not overwrite blindly.
- Authentication failed: confirm the URL, account and repository permission;
  use approved credentials.
- Non-fast-forward push: fetch, inspect history and integrate remote changes.
  Do not force push in a shared lab.
- Merge conflict: check git status, edit markers, stage, commit and retest.
- Port occupied: stop the other server or override its port.
- Maven dependency download failed: check network/proxy access to Maven Central.
- Unexpected generated files: confirm .gitignore ignores target/.

## Learner assignments

1. Basic: Create a branch feature/update-readme; add setup prerequisites and merge
   through a pull request. Acceptance: clean working tree, traceable commit, updated README.
2. Intermediate: Implement GET /api/orders/status?value=PLACED using repository/service/controller.
   Add a test. Acceptance: filters only the requested status, all tests pass,
   feature is reviewed and merged.
3. Challenging: Developers on two branches edit the same validation constraint
   in CreateOrderRequest.java (quantity maximum 50 vs 100). Merge both, resolve
   conflict to the agreed business limit, test boundary cases and record the
   resolution. Acceptance: no markers remain, test cases pass, branch history preserved.

Day 2 deliverables: working Git repository, remote, initial commits, order count
feature, resolved conflict, reviewed pull request and clean main branch.
For Day 3, keep the same repository and build target/order-management.jar.
