# Feature Traceability

| Feature | Requirement / rule | Use case | Key classes | Pattern | Automated test | Demo evidence |
|---|---|---|---|---|---|---|
| F1 Search available equipment | Students can see Available items | (supporting) | `EquipmentService.searchAvailable`, `EquipmentItemRepository.findByStatus` | Repository | None (supporting feature) | Menu option 1 |
| F2 Request loan: approved | BR-4 item must be Available | UC-1 main flow | `LoanService.requestLoan`, `Loan`, `ApprovedState`, `EquipmentItem.reserve` | State, Repository | `approvesLoanAndReservesItem` | Option 2, then Atlas shows APPROVED loan and RESERVED item |
| F2 Request loan: inactive student | BR-1 student must be Active | UC-1 flow 3a | `LoanService.requestLoan`, `Student.isActive`, `RejectedState` | State | `rejectsInactiveStudent_BR1` | Option 2 with S1003 |
| F2 Request loan: overdue | BR-2 no overdue loan | UC-1 flow 4a | `LoanService.requestLoan`, `Loan.isOverdue` | none | `rejectsStudentWithOverdueLoan_BR2` | Test run (cannot demo live) |
| F2 Request loan: limit | BR-3 active-loan limit by level | UC-1 flow 5a | `BorrowingRule`, `UndergraduateRule`, `PostgraduateRule`, `BorrowingRuleSelector` | Strategy | `rejectsSecondLoanForUndergraduate_BR3` | Option 2 twice with S1001 |
| F2 Request loan: no item | BR-4, nothing saved | UC-1 flow 2a | `LoanService.requestLoan`, `ItemRepository.findFirstAvailableByType` | Repository | `noAvailableItemSavesNoLoan_BR4` | Request a type with no free item |
| F3 Check out equipment | State decides if allowed; due date from level | UC-2 main flow | `LoanService.checkOut`, `ApprovedState`, `CheckedOutState`, `EquipmentItem.checkOut` | State, Strategy | `checkOutSetsDueDateSevenDaysForUndergraduate` | Option 3, then due date shown |
| F3 Check out: repeat | A loan cannot be checked out twice | UC-2 flow 3a | `CheckedOutState.checkOut` throws | State | `secondCheckOutOfSameLoanIsRefused_StatePattern` | Option 3 twice |
| F4 Return equipment | Only a checked-out loan can be returned | (feature F4) | `LoanService.returnItem`, `CheckedOutState`, `ReturnedState`, `EquipmentItem.release` | State | None | Option 4, then item Available again in Atlas |
| F5 Add new equipment | Staff can register items | (supporting) | `EquipmentService.addEquipmentItem` | Repository | None (supporting feature) | Option 5 |
| Persistence | Data survives restarts | all | `persistence.mongo.*`, `Main` | Repository | In-memory repos used in tests | Restart app, data still there |