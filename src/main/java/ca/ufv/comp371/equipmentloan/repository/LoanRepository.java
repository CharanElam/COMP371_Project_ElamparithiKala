package ca.ufv.comp371.equipmentloan.repository;

import java.util.List;
import java.util.Optional;

import ca.ufv.comp371.equipmentloan.domain.Loan;

//DESIGN PATTERN: Repository. Services use this interface, so they never see MongoDB.
public interface LoanRepository {
    Optional<Loan> findByID(String id);
    List<Loan> findByStudentID(String studentID);
    void save(Loan loan);
}