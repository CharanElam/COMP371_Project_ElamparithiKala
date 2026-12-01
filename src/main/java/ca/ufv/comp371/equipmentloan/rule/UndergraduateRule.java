package ca.ufv.comp371.equipmentloan.rule;

public class UndergraduateRule implements BorrowingRule {
    @Override public int maxActiveLoans() { return 1; }
    @Override public int loanDays() { return 7; }
}