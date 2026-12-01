package ca.ufv.comp371.equipmentloan.repository.memory;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import ca.ufv.comp371.equipmentloan.domain.Student;
import ca.ufv.comp371.equipmentloan.repository.StudentRepository;

public class InMemoryStudentRepository implements StudentRepository {
    private final Map<String, Student> students = new HashMap<>();

    @Override public Optional<Student> findByID(String id) { return Optional.ofNullable(students.get(id)); }
    @Override public void save(Student student) { students.put(student.getStudentID(), student); }
}