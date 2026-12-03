package ca.ufv.comp371.equipmentloan.rule;

import ca.ufv.comp371.equipmentloan.domain.GradLevel;

//Picks the rule for the student's GradLevel, so LoanService never uses if/else on the level.
public class BorrowingRuleSelector {
    public BorrowingRule ruleFor(GradLevel level) {
        return switch (level) {
            case UNDERGRADUATE -> new UndergraduateRule();
            case POSTGRADUATE -> new PostgraduateRule();
        };
    }
}