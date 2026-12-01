package ca.ufv.comp371.equipmentloan.persistence.mongo;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.bson.Document;

import com.mongodb.MongoException;
import com.mongodb.client.MongoCollection;
import static com.mongodb.client.model.Filters.eq;
import com.mongodb.client.model.ReplaceOptions;

import ca.ufv.comp371.equipmentloan.domain.Loan;
import ca.ufv.comp371.equipmentloan.domain.LoanStatus;
import ca.ufv.comp371.equipmentloan.domain.state.LoanState;
import ca.ufv.comp371.equipmentloan.repository.LoanRepository;
import ca.ufv.comp371.equipmentloan.repository.RepositoryException;

/*
DESIGN PATTERN: Repository implementation for loans.
The loan state is saved as text (e.g. "CHECKED_OUT") and rebuilt with LoanState.fromStatus,
because MongoDB stores data, not behaviour. Dates are saved as ISO text (yyyy-MM-dd).
*/
public class MongoLoanRepository implements LoanRepository {
    private final MongoCollection<Document> collection;

    public MongoLoanRepository(MongoCollection<Document> collection) {
        this.collection = collection;
    }

    @Override
    public Optional<Loan> findByID(String id) {
        try {
            Document d = collection.find(eq("_id", id)).first();
            return Optional.ofNullable(d).map(this::toLoan);
        } catch (MongoException ex) {
            throw new RepositoryException("Could not read loan " + id + ".", ex);
        }
    }

    @Override
    public List<Loan> findByStudentID(String studentID) {
        try {
            List<Loan> loans = new ArrayList<>();
            for (Document d : collection.find(eq("studentID", studentID))) {
                loans.add(toLoan(d));
            }
            return loans;
        } catch (MongoException ex) {
            throw new RepositoryException("Could not read loans for student " + studentID + ".", ex);
        }
    }

    @Override
    public void save(Loan loan) {
        Document d = new Document("_id", loan.getLoanID())
                .append("studentID", loan.getStudentID())
                .append("itemID", loan.getItemID())
                .append("requestDate", text(loan.getRequestDate()))
                .append("checkoutDate", text(loan.getCheckoutDate()))
                .append("dueDate", text(loan.getDueDate()))
                .append("returnDate", text(loan.getReturnDate()))
                .append("rejectionReason", loan.getRejectionReason())
                .append("status", loan.getStatus().name());
        try {
            collection.replaceOne(eq("_id", loan.getLoanID()), d, new ReplaceOptions().upsert(true));
        } catch (MongoException ex) {
            throw new RepositoryException("Could not save loan " + loan.getLoanID() + ".", ex);
        }
    }

    private Loan toLoan(Document d) {
        LoanState state = LoanState.fromStatus(LoanStatus.valueOf(d.getString("status")));
        return new Loan(d.getString("_id"), d.getString("studentID"), d.getString("itemID"),
                date(d, "requestDate"), date(d, "checkoutDate"), date(d, "dueDate"),
                date(d, "returnDate"), d.getString("rejectionReason"), state);
    }

    private static String text(LocalDate date) {
        return date == null ? null : date.toString();
    }

    private static LocalDate date(Document d, String key) {
        String value = d.getString(key);
        return value == null ? null : LocalDate.parse(value);
    }
}