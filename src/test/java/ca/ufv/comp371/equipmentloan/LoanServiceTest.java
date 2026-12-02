package ca.ufv.comp371.equipmentloan;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ca.ufv.comp371.equipmentloan.domain.EquipmentItem;
import ca.ufv.comp371.equipmentloan.domain.GradLevel;
import ca.ufv.comp371.equipmentloan.domain.ItemStatus;
import ca.ufv.comp371.equipmentloan.domain.Loan;
import ca.ufv.comp371.equipmentloan.domain.LoanStatus;
import ca.ufv.comp371.equipmentloan.domain.Student;
import ca.ufv.comp371.equipmentloan.domain.StudentStatus;
import ca.ufv.comp371.equipmentloan.domain.state.CheckedOutState;
import ca.ufv.comp371.equipmentloan.repository.memory.InMemoryEquipmentItemRepository;
import ca.ufv.comp371.equipmentloan.repository.memory.InMemoryLoanRepository;
import ca.ufv.comp371.equipmentloan.repository.memory.InMemoryStudentRepository;
import ca.ufv.comp371.equipmentloan.rule.BorrowingRuleSelector;
import ca.ufv.comp371.equipmentloan.service.LoanService;

/*
Tests the loan rules (BR-1 to BR-4) and the loan state rule.
Uses in-memory repositories (no MongoDB) and a fixed Clock, so today is always 2026-12-01.
Each test is written Arrange - Act - Assert.
*/
class LoanServiceTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 1);

    private InMemoryStudentRepository students;
    private InMemoryEquipmentItemRepository items;
    private InMemoryLoanRepository loans;
    private LoanService service;

    @BeforeEach
    void setUp() {
        students = new InMemoryStudentRepository();
        items = new InMemoryEquipmentItemRepository();
        loans = new InMemoryLoanRepository();
        Clock fixedClock = Clock.fixed(Instant.parse("2026-12-01T12:00:00Z"), ZoneOffset.UTC);
        service = new LoanService(students, items, loans, new BorrowingRuleSelector(), fixedClock);

        students.save(new Student("S1", "Alex", GradLevel.UNDERGRADUATE, StudentStatus.ACTIVE));
        students.save(new Student("S2", "Sam", GradLevel.UNDERGRADUATE, StudentStatus.INACTIVE));
        items.save(new EquipmentItem("LAP-1", "LAPTOP", ItemStatus.AVAILABLE));
        items.save(new EquipmentItem("LAP-2", "LAPTOP", ItemStatus.AVAILABLE));
    }

    @Test
    void approvesLoanAndReservesItem() {
        // Arrange: done in setUp
        // Act
        Loan loan = service.requestLoan("S1", "LAPTOP");
        // Assert
        assertEquals(LoanStatus.APPROVED, loan.getStatus());
        assertEquals(ItemStatus.RESERVED, items.findByID(loan.getItemID()).get().getStatus());
    }

    @Test
    void rejectsSecondLoanForUndergraduate_BR3() {
        service.requestLoan("S1", "LAPTOP");                       // first loan uses the limit of 1
        Loan second = service.requestLoan("S1", "LAPTOP");         // Act
        assertEquals(LoanStatus.REJECTED, second.getStatus());
        assertEquals("Borrowing limit reached", second.getRejectionReason());
        assertEquals(ItemStatus.AVAILABLE, items.findByID(second.getItemID()).get().getStatus());
    }

    @Test
    void rejectsInactiveStudent_BR1() {
        Loan loan = service.requestLoan("S2", "LAPTOP");
        assertEquals(LoanStatus.REJECTED, loan.getStatus());
        assertEquals("Not eligible to borrow", loan.getRejectionReason());
    }

    @Test
    void rejectsStudentWithOverdueLoan_BR2() {
        // Arrange: S1 holds a laptop that was due yesterday
        items.save(new EquipmentItem("LAP-OLD", "OLD", ItemStatus.ON_LOAN));
        loans.save(new Loan("OLD-1", "S1", "LAP-OLD", TODAY.minusDays(8),
                TODAY.minusDays(8), TODAY.minusDays(1), null, null, new CheckedOutState()));
        // Act
        Loan loan = service.requestLoan("S1", "LAPTOP");
        // Assert
        assertEquals(LoanStatus.REJECTED, loan.getStatus());
        assertEquals("Return your overdue item first", loan.getRejectionReason());
    }

    @Test
    void secondCheckOutOfSameLoanIsRefused_StatePattern() {
        Loan loan = service.requestLoan("S1", "LAPTOP");
        service.checkOut(loan.getLoanID());                        // first check out works
        assertThrows(IllegalStateException.class,
                () -> service.checkOut(loan.getLoanID()));         // second is blocked by the loan's state
    }

    @Test
    void noAvailableItemSavesNoLoan_BR4() {
        students.save(new Student("S3", "Pat", GradLevel.POSTGRADUATE, StudentStatus.ACTIVE));
        assertThrows(IllegalStateException.class,
                () -> service.requestLoan("S3", "CAMERA"));        // no camera exists
        assertNull(loans.findByStudentID("S3").stream().findFirst().orElse(null));
    }

    @Test
    void checkOutSetsDueDateSevenDaysForUndergraduate() {
        Loan loan = service.requestLoan("S1", "LAPTOP");
        Loan checkedOut = service.checkOut(loan.getLoanID());
        assertNotNull(checkedOut.getDueDate());
        assertEquals(TODAY.plusDays(7), checkedOut.getDueDate());
    }
}