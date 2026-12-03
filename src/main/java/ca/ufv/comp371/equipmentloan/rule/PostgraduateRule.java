package ca.ufv.comp371.equipmentloan.rule;

//Strategy pattern: postgraduate rule, 3 active loans for 21 days (BR-3).
public class PostgraduateRule implements BorrowingRule {
    @Override public int maxActiveLoans() { return 3; }
    @Override public int loanDays() { return 21; }
}