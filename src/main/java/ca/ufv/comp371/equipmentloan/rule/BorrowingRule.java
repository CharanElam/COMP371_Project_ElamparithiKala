package ca.ufv.comp371.equipmentloan.rule;

//DESIGN PATTERN: Strategy. The loan limit and loan length change with the student level, so each level has its own rule class.
public interface BorrowingRule {
    int maxActiveLoans();
    int loanDays();
}