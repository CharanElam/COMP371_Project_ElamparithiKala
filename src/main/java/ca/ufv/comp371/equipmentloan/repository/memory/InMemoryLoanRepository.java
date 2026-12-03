package ca.ufv.comp371.equipmentloan.repository.memory;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import ca.ufv.comp371.equipmentloan.domain.Loan;
import ca.ufv.comp371.equipmentloan.repository.LoanRepository;

//DESIGN PATTERN: Repository implementation kept in memory. Used by the unit tests, so no database is needed.
public class InMemoryLoanRepository implements LoanRepository {
    private final Map<String, Loan> loans = new LinkedHashMap<>();

    @Override public Optional<Loan> findByID(String id) { return Optional.ofNullable(loans.get(id)); }

    @Override
    public List<Loan> findByStudentID(String studentID) {
        return loans.values().stream().filter(l -> l.getStudentID().equals(studentID)).toList();
    }

    @Override public void save(Loan loan) { loans.put(loan.getLoanID(), loan); }
}