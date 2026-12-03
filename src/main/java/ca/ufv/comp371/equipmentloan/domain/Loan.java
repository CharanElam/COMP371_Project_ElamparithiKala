package ca.ufv.comp371.equipmentloan.domain;

import java.time.LocalDate;

import ca.ufv.comp371.equipmentloan.domain.state.LoanState;

//DOMAIN: Loan keeps its own data and passes its actions to its current state (State pattern).
public class Loan {
    private final String loanID;
    private final String studentID;
    private final String itemID;
    private final LocalDate requestDate;
    private LocalDate checkoutDate;
    private LocalDate dueDate;
    private LocalDate returnDate;
    private final String rejectionReason;
    private LoanState state;

    public Loan(String loanID, String studentID, String itemID, LocalDate requestDate,
                LocalDate checkoutDate, LocalDate dueDate, LocalDate returnDate,
                String rejectionReason, LoanState state) {
        this.loanID = loanID;
        this.studentID = studentID;
        this.itemID = itemID;
        this.requestDate = requestDate;
        this.checkoutDate = checkoutDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
        this.rejectionReason = rejectionReason;
        this.state = state;
    }

    //actions: Loan does not decide, it delegates to its current state
    public void checkOut(LocalDate today, int loanDays) { state.checkOut(this, today, loanDays); }
    public void returnItem(LocalDate today) { state.returnItem(this, today); }

    //queries
    public LoanStatus getStatus() { return state.status(); }
    public boolean isActive() { return state.isActive(); }

    public boolean isOverdue(LocalDate today) {
        return getStatus() == LoanStatus.CHECKED_OUT && dueDate != null && today.isAfter(dueDate);
    }

    //helpers called by the state classes to update the loan's data
    public void setState(LoanState newState) { this.state = newState; }
    public void recordCheckout(LocalDate checkout, LocalDate due) {
        this.checkoutDate = checkout;
        this.dueDate = due;
    }
    public void recordReturn(LocalDate returned) { this.returnDate = returned; }

    public String getLoanID() { return loanID; }
    public String getStudentID() { return studentID; }
    public String getItemID() { return itemID; }
    public LocalDate getRequestDate() { return requestDate; }
    public LocalDate getCheckoutDate() { return checkoutDate; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDate getReturnDate() { return returnDate; }
    public String getRejectionReason() { return rejectionReason; }
}