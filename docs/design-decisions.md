# Design Decision Record

| Decision | Alternatives considered | Decision | Reason |
|---|---|---|---|
| User interface | Console, JavaFX | Console | Keeps time on modelling, architecture and behaviour; a GUI earns no extra credit |
| Borrowing limits by student level | if/else on level in the service; Strategy | Strategy (BorrowingRule) | Limits and loan length vary by level and are used in both Request Loan and Check Out; a new level adds a class, not more conditionals |
| Loan lifecycle rules | status enum with if checks; State | State (LoanState) | Allowed actions depend on loan status; each state class holds its own rules and blocks illegal transitions |
| Item status | State; enum | Enum (ItemStatus) | Item states have no rules of their own; the loan drives them, so State would be over-engineering |
| Item model | Quantity count per type; individual items | Individual items with unique IDs | Each item has its own status, so we know exactly which item is reserved or on loan |
| Start of loan period | From approval; from checkout | From checkout | Fairer to students; due date is set when the item is collected |
| Rejected requests | Do not save; save as Rejected loan | Save as Rejected | Keeps a history of why requests failed |
| Uncollected approved loans | Auto-expiry; manual cancel; out of scope | Out of scope | Needs timers or extra workflow; documented as a known limitation |
| Loan state persistence | Store state object; store status text | Store status text, rebuild with LoanState.fromStatus | MongoDB stores data, not behaviour |
| Testing without a database | Mock database; in-memory repositories | In-memory repositories | Same interface as MongoDB, so tests run fast and need no credentials |