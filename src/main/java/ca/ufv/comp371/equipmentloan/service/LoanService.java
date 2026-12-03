package ca.ufv.comp371.equipmentloan.service;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import ca.ufv.comp371.equipmentloan.domain.EquipmentItem;
import ca.ufv.comp371.equipmentloan.domain.Loan;
import ca.ufv.comp371.equipmentloan.domain.Student;
import ca.ufv.comp371.equipmentloan.domain.state.ApprovedState;
import ca.ufv.comp371.equipmentloan.domain.state.RejectedState;
import ca.ufv.comp371.equipmentloan.repository.EquipmentItemRepository;
import ca.ufv.comp371.equipmentloan.repository.LoanRepository;
import ca.ufv.comp371.equipmentloan.repository.StudentRepository;
import ca.ufv.comp371.equipmentloan.rule.BorrowingRule;
import ca.ufv.comp371.equipmentloan.rule.BorrowingRuleSelector;

/*
Service layer: the loan workflow (UC-1, UC-2, F4) and the business rules BR-1 to BR-4.
It uses the Strategy pattern (BorrowingRuleSelector) and the State pattern (Loan),
and it only talks to storage through the repository interfaces.
*/
public class LoanService {
    private final StudentRepository studentRepo;
    private final EquipmentItemRepository itemRepo;
    private final LoanRepository loanRepo;
    private final BorrowingRuleSelector ruleSelector;
    private final Clock clock;

    public LoanService(StudentRepository studentRepo, EquipmentItemRepository itemRepo,
                       LoanRepository loanRepo, BorrowingRuleSelector ruleSelector, Clock clock) {
        this.studentRepo = studentRepo;
        this.itemRepo = itemRepo;
        this.loanRepo = loanRepo;
        this.ruleSelector = ruleSelector;
        this.clock = clock;
    }

    //UC-1 Request Loan. Returns an Approved or a Rejected loan.
    public Loan requestLoan(String studentID, String typeID) {
        Student student = studentRepo.findByID(studentID)
                .orElseThrow(() -> new IllegalArgumentException("Student not found: " + studentID));

        //BR-4: an Available item must exist (2a: no loan is saved)
        EquipmentItem item = itemRepo.findFirstAvailableByType(typeID)
                .orElseThrow(() -> new IllegalStateException("Currently unavailable"));

        LocalDate today = LocalDate.now(clock);
        List<Loan> existing = loanRepo.findByStudentID(studentID);
        BorrowingRule rule = ruleSelector.ruleFor(student.getGradLevel());

        String reason = null;
        if (!student.isActive()) {                                                   //BR-1
            reason = "Not eligible to borrow";
        } else if (existing.stream().anyMatch(l -> l.isOverdue(today))) {            //BR-2
            reason = "Return your overdue item first";
        } else if (existing.stream().filter(Loan::isActive).count() >= rule.maxActiveLoans()) { //BR-3
            reason = "Borrowing limit reached";
        }

        String loanID = UUID.randomUUID().toString().substring(0, 8);

        if (reason != null) {
            Loan rejected = new Loan(loanID, studentID, item.getItemID(), today,
                    null, null, null, reason, new RejectedState());
            loanRepo.save(rejected);   //item stays Available
            return rejected;
        }

        Loan approved = new Loan(loanID, studentID, item.getItemID(), today,
                null, null, null, null, new ApprovedState());
        loanRepo.save(approved);
        item.reserve();
        itemRepo.save(item);
        return approved;
    }

    //UC-2 Check Out. The loan's state decides if this is allowed.
    public Loan checkOut(String loanID) {
        Loan loan = findLoan(loanID);
        Student student = studentRepo.findByID(loan.getStudentID())
                .orElseThrow(() -> new IllegalStateException("Student missing for loan " + loanID));
        BorrowingRule rule = ruleSelector.ruleFor(student.getGradLevel());

        loan.checkOut(LocalDate.now(clock), rule.loanDays());   //throws if not Approved
        EquipmentItem item = findItem(loan.getItemID());
        item.checkOut();

        loanRepo.save(loan);
        itemRepo.save(item);
        return loan;
    }

    //F4 Return.
    public Loan returnItem(String loanID) {
        Loan loan = findLoan(loanID);
        loan.returnItem(LocalDate.now(clock));                   //throws if not CheckedOut
        EquipmentItem item = findItem(loan.getItemID());
        item.release();

        loanRepo.save(loan);
        itemRepo.save(item);
        return loan;
    }

    private Loan findLoan(String loanID) {
        return loanRepo.findByID(loanID)
                .orElseThrow(() -> new IllegalArgumentException("Loan not found: " + loanID));
    }

    private EquipmentItem findItem(String itemID) {
        return itemRepo.findByID(itemID)
                .orElseThrow(() -> new IllegalStateException("Item missing: " + itemID));
    }
}