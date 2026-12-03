package ca.ufv.comp371.equipmentloan.domain.state;

import java.time.LocalDate;

import ca.ufv.comp371.equipmentloan.domain.Loan;
import ca.ufv.comp371.equipmentloan.domain.LoanStatus;

//State pattern: Returned. Nothing more can be done with this loan.
public class ReturnedState implements LoanState {
    @Override
    public void checkOut(Loan loan, LocalDate today, int loanDays) {
        throw new IllegalStateException("Loan " + loan.getLoanID() + " has already been returned");
    }

    @Override
    public void returnItem(Loan loan, LocalDate today) {
        throw new IllegalStateException("Loan " + loan.getLoanID() + " has already been returned");
    }

    @Override public LoanStatus status() { return LoanStatus.RETURNED; }
    @Override public boolean isActive() { return false; }
}