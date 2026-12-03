package ca.ufv.comp371.equipmentloan.domain.state;

import java.time.LocalDate;

import ca.ufv.comp371.equipmentloan.domain.Loan;
import ca.ufv.comp371.equipmentloan.domain.LoanStatus;

//State pattern: Rejected. This loan was never approved, so nothing can be done with it.
public class RejectedState implements LoanState {
    @Override
    public void checkOut(Loan loan, LocalDate today, int loanDays) {
        throw new IllegalStateException("Loan " + loan.getLoanID() + " was rejected and cannot be checked out");
    }

    @Override
    public void returnItem(Loan loan, LocalDate today) {
        throw new IllegalStateException("Loan " + loan.getLoanID() + " was rejected and cannot be returned");
    }

    @Override public LoanStatus status() { return LoanStatus.REJECTED; }
    @Override public boolean isActive() { return false; }
}