package ca.ufv.comp371.equipmentloan.domain.state;

import java.time.LocalDate;

import ca.ufv.comp371.equipmentloan.domain.Loan;
import ca.ufv.comp371.equipmentloan.domain.LoanStatus;

//DESIGN PATTERN: State. Each loan status is its own class, so Loan does not need if/else on the status.
public interface LoanState {
    void checkOut(Loan loan, LocalDate today, int loanDays);
    void returnItem(Loan loan, LocalDate today);
    LoanStatus status();
    boolean isActive();

    //Rebuilds the state object from the status text saved in MongoDB.
    static LoanState fromStatus(LoanStatus status) {
        return switch (status) {
            case APPROVED -> new ApprovedState();
            case CHECKED_OUT -> new CheckedOutState();
            case RETURNED -> new ReturnedState();
            case REJECTED -> new RejectedState();
        };
    }
}