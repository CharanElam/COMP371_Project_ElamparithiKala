package ca.ufv.comp371.equipmentloan.persistence.mongo;

import java.util.Optional;

import org.bson.Document;

import com.mongodb.MongoException;
import com.mongodb.client.MongoCollection;
import static com.mongodb.client.model.Filters.eq;
import com.mongodb.client.model.ReplaceOptions;

import ca.ufv.comp371.equipmentloan.domain.GradLevel;
import ca.ufv.comp371.equipmentloan.domain.Student;
import ca.ufv.comp371.equipmentloan.domain.StudentStatus;
import ca.ufv.comp371.equipmentloan.repository.RepositoryException;
import ca.ufv.comp371.equipmentloan.repository.StudentRepository;

//DESIGN PATTERN: Repository implementation. Only this class knows the student document format.
public class MongoStudentRepository implements StudentRepository {
    private final MongoCollection<Document> collection;

    public MongoStudentRepository(MongoCollection<Document> collection) {
        this.collection = collection;
    }

    @Override
    public Optional<Student> findByID(String id) {
        try {
            Document d = collection.find(eq("_id", id)).first();
            return Optional.ofNullable(d).map(this::toStudent);
        } catch (MongoException ex) {
            throw new RepositoryException("Could not read student " + id + ".", ex);
        }
    }

    @Override
    public void save(Student student) {
        Document d = new Document("_id", student.getStudentID())
                .append("studentName", student.getStudentName())
                .append("gradLevel", student.getGradLevel().name())
                .append("status", student.getStatus().name());
        try {
            collection.replaceOne(eq("_id", student.getStudentID()), d, new ReplaceOptions().upsert(true));
        } catch (MongoException ex) {
            throw new RepositoryException("Could not save student " + student.getStudentID() + ".", ex);
        }
    }

    private Student toStudent(Document d) {
        return new Student(d.getString("_id"), d.getString("studentName"),
                GradLevel.valueOf(d.getString("gradLevel")),
                StudentStatus.valueOf(d.getString("status")));
    }
}