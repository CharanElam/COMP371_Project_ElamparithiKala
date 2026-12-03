package ca.ufv.comp371.equipmentloan.repository;

import java.util.Optional;

import ca.ufv.comp371.equipmentloan.domain.Student;

//DESIGN PATTERN: Repository. Services use this interface, so they never see MongoDB.
public interface StudentRepository {
    Optional<Student> findByID(String id);
    void save(Student student);
}