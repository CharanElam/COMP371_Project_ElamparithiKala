package ca.ufv.comp371.equipmentloan.domain.state;

import ca.ufv.comp371.equipmentloan.domain.Loan;
import ca.ufv.comp371.equipmentloan.domain.LoanStatus;

import java.time.LocalDate;

//State pattern: CheckedOut. Return is allowed, a second check out is not.
public class CheckedOutState implements LoanState {
    @Override
    public void checkOut(Loan loan, LocalDate today, int loanDays) {
        throw new IllegalStateException("Loan " + loan.getLoanID() + " is already checked out");
    }

    @Override
    public void returnItem(Loan loan, LocalDate today) {
        loan.recordReturn(today);
        loan.setState(new ReturnedState());
    }

    @Override public LoanStatus status() { return LoanStatus.CHECKED_OUT; }
    @Override public boolean isActive() { return true; }
}