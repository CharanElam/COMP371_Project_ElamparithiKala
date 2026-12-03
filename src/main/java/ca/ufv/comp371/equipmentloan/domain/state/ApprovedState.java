package ca.ufv.comp371.equipmentloan.domain.state;

import ca.ufv.comp371.equipmentloan.domain.Loan;
import ca.ufv.comp371.equipmentloan.domain.LoanStatus;

import java.time.LocalDate;

//State pattern: Approved. Check out is allowed, return is not.
public class ApprovedState implements LoanState {
    @Override
    public void checkOut(Loan loan, LocalDate today, int loanDays) {
        loan.recordCheckout(today, today.plusDays(loanDays));
        loan.setState(new CheckedOutState());
    }

    @Override
    public void returnItem(Loan loan, LocalDate today) {
        throw new IllegalStateException("Loan " + loan.getLoanID() + " is Approved and has not been checked out yet");
    }

    @Override public LoanStatus status() { return LoanStatus.APPROVED; }
    @Override public boolean isActive() { return true; }
}