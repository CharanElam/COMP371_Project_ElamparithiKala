package ca.ufv.comp371.equipmentloan.rule;

public interface BorrowingRule {
    int maxActiveLoans();
    int loanDays();
}