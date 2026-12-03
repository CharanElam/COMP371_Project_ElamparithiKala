# Equipment Loan System — Scope (Checkpoint 1)

## Problem statement
Some campus labs lend equipment such as laptops, cameras and Arduino kits without an efficient tracking system. A student goes to the lab staff and waits while the staff member checks each condition by hand and enters the loan on a computer. There is no quick record of which item was lent, to which student, when it was given out and when it is due.

This system automates that work. A student requests a loan, and the system checks eligibility automatically and approves or rejects the request. It also sets the loan limit and the due date from the student's level (undergraduate or postgraduate). For every loan it records the item, the student, the date the loan was given out and the due date.

Staff no longer enter or check anything by hand. They hand the item to the student and record the check out in one step. When the item comes back, they inspect it for damage and record the return.

The primary users are students, who search for equipment and request loans, and lab staff, who hand over and receive equipment and add new items.

## Actors
| Actor | Responsibilities |
|---|---|
| Student | Searches available equipment and requests loans |
| Lab Staff | Checks out equipment, accepts returns, adds new equipment |

## Features
| # | Feature | Actor | Type | Description |
|---|---|---|---|---|
| F1 | Search available equipment | Student | Supporting | View equipment items with status Available |
| F2 | Request loan | Student | Core | System checks BR-1 to BR-4 and approves or rejects automatically |
| F3 | Check out equipment | Lab Staff | Core | Student collects an approved item; loan and item change state |
| F4 | Return equipment | Lab Staff | Core | Item is returned; loan and item change state |
| F5 | Add new equipment | Lab Staff | Supporting | Register a new individual item with a unique ID |

## Business Rules
| Rule | Description |
|---|---|
| BR-1 | A student must have Active status to borrow. |
| BR-2 | A student with an overdue loan cannot borrow. |
| BR-3 | Borrowing limits depend on student level: Undergraduate = max 1 active loan, 7-day loan period; Postgraduate = max 3 active loans, 21-day loan period. |
| BR-4 | An item can only be requested if its status is Available. |

## States
**Equipment item:** Available → Reserved (loan approved) → OnLoan (checked out) → Available (returned)

**Loan:**
- Rejected (end state: a rule failed at request time)
- Approved → CheckedOut → Returned (end state)
- Overdue is derived (CheckedOut and past due date), not a stored state.

## Scope Boundaries
| In scope | Out of scope |
|---|---|
| Automatic approval/rejection using BR-1 to BR-4 | Rules based on year of study or program |
| Individual items with unique IDs and status | Priority or waiting queues |
| Check-out and return workflows | Automatic expiry of uncollected approved loans |
| Overdue detection on request | Cancelling approved loans |
| MongoDB persistence of students, items and loans | Fines, notifications, login/passwords |

## Known Limitations
- An approved loan that is never collected remains Approved and its item remains
  Reserved. Automatic expiry or manual cancellation is future work.

## Initial Risks
- **MongoDB integration:** I have limited experience with MongoDB. I have used it
  in only one course activity, so connecting it to a layered Java application will
  take time to learn.