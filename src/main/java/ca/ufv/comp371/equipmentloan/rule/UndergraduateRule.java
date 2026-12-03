package ca.ufv.comp371.equipmentloan.rule;

//Strategy pattern: undergraduate rule, 1 active loan for 7 days (BR-3).
public class UndergraduateRule implements BorrowingRule {
    @Override public int maxActiveLoans() { return 1; }
    @Override public int loanDays() { return 7; }
}