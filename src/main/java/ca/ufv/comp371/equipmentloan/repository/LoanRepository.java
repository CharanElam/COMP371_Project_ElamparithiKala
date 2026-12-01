package ca.ufv.comp371.equipmentloan.repository;

import java.util.List;
import java.util.Optional;

import ca.ufv.comp371.equipmentloan.domain.Loan;

public interface LoanRepository {
    Optional<Loan> findByID(String id);
    List<Loan> findByStudentID(String studentID);
    void save(Loan loan);
}