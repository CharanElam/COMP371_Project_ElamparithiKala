package ca.ufv.comp371.equipmentloan.rule;

import ca.ufv.comp371.equipmentloan.domain.GradLevel;

public class BorrowingRuleSelector {
    public BorrowingRule ruleFor(GradLevel level) {
        return switch (level) {
            case UNDERGRADUATE -> new UndergraduateRule();
            case POSTGRADUATE -> new PostgraduateRule();
        };
    }
}