# Use Cases

## UC-1 Request Loan
**Feature:** F2 | **Primary actor:** Student | **Goal:** Get an equipment loan approved

**Preconditions**
- The student exists in the system.
- At least one equipment type exists.

**Main success flow**
1. Student selects an equipment type.
2. System finds an Available item of that type. (BR-4)
3. System checks the student's status is Active. (BR-1)
4. System checks the student has no overdue loan. (BR-2)
5. System checks the student's active loans (Approved or CheckedOut) are below
   the limit for their level: Undergraduate 1, Postgraduate 3. (BR-3)
6. System creates a loan with status Approved and today's request date.
7. System changes the item's status from Available to Reserved.
8. System confirms approval and shows the loan ID.

**Alternative / failure flows**
- 2a. No Available item of that type exists → system shows "currently unavailable".
  No loan is created.
- 3a. Student is not Active → system saves a Rejected loan and shows
  "not eligible to borrow".
- 4a. Student has an overdue loan → system saves a Rejected loan and shows
  "return your overdue item first".
- 5a. Student's active loans have reached the limit for their level → system saves
  a Rejected loan and shows "borrowing limit reached".
- In 3a–5a, the item remains Available.

**Postconditions**
- Success: loan status is Approved; item status is Reserved.
- Failure (3a–5a): a Rejected loan is saved; item status is unchanged (Available).

## UC-2 Check Out Equipment
**Feature:** F3 | **Primary actor:** Lab Staff | **Goal:** Hand an approved item to the student

**Preconditions**
- A loan exists for the student.

**Main success flow**
1. Lab Staff enters the loan ID.
2. System finds the loan.
3. System checks the loan status is Approved.
4. System sets the checkout date to today.
5. System sets the due date = checkout date + loan length for the student's level
   (Undergraduate 7 days, Postgraduate 21 days). (BR-3)
6. System changes the loan status from Approved to CheckedOut.
7. System changes the item status from Reserved to OnLoan.
8. System confirms checkout and shows the due date.

**Alternative / failure flows**
- 2a. No loan with that ID exists → system shows "loan not found". Nothing changes.
- 3a. Loan status is not Approved (Rejected, CheckedOut or Returned) → system shows
  "loan cannot be checked out" with the current status. Nothing changes.

**Postconditions**
- Success: loan status is CheckedOut with checkout and due dates set;
  item status is OnLoan.
- Failure: loan and item are unchanged.