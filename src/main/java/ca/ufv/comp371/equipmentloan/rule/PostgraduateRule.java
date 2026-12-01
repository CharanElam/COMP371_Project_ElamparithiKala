package ca.ufv.comp371.equipmentloan.rule;

public class PostgraduateRule implements BorrowingRule {
    @Override public int maxActiveLoans() { return 3; }
    @Override public int loanDays() { return 21; }
}