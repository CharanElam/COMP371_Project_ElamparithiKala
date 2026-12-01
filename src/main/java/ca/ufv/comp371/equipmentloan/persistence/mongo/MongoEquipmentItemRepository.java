package ca.ufv.comp371.equipmentloan.persistence.mongo;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.bson.Document;

import com.mongodb.MongoException;
import com.mongodb.client.MongoCollection;
import static com.mongodb.client.model.Filters.and;
import static com.mongodb.client.model.Filters.eq;
import com.mongodb.client.model.ReplaceOptions;

import ca.ufv.comp371.equipmentloan.domain.EquipmentItem;
import ca.ufv.comp371.equipmentloan.domain.ItemStatus;
import ca.ufv.comp371.equipmentloan.repository.EquipmentItemRepository;
import ca.ufv.comp371.equipmentloan.repository.RepositoryException;

//DESIGN PATTERN: Repository implementation for equipment items.
public class MongoEquipmentItemRepository implements EquipmentItemRepository {
    private final MongoCollection<Document> collection;

    public MongoEquipmentItemRepository(MongoCollection<Document> collection) {
        this.collection = collection;
    }

    @Override
    public Optional<EquipmentItem> findByID(String id) {
        try {
            Document d = collection.find(eq("_id", id)).first();
            return Optional.ofNullable(d).map(this::toItem);
        } catch (MongoException ex) {
            throw new RepositoryException("Could not read item " + id + ".", ex);
        }
    }

    @Override
    public Optional<EquipmentItem> findFirstAvailableByType(String typeID) {
        try {
            Document d = collection.find(and(eq("typeID", typeID),
                    eq("status", ItemStatus.AVAILABLE.name()))).first();
            return Optional.ofNullable(d).map(this::toItem);
        } catch (MongoException ex) {
            throw new RepositoryException("Could not search items of type " + typeID + ".", ex);
        }
    }

    @Override
    public List<EquipmentItem> findByStatus(ItemStatus status) {
        try {
            List<EquipmentItem> items = new ArrayList<>();
            for (Document d : collection.find(eq("status", status.name()))) {
                items.add(toItem(d));
            }
            return items;
        } catch (MongoException ex) {
            throw new RepositoryException("Could not read items.", ex);
        }
    }

    @Override
    public void save(EquipmentItem item) {
        Document d = new Document("_id", item.getItemID())
                .append("typeID", item.getTypeID())
                .append("status", item.getStatus().name());
        try {
            collection.replaceOne(eq("_id", item.getItemID()), d, new ReplaceOptions().upsert(true));
        } catch (MongoException ex) {
            throw new RepositoryException("Could not save item " + item.getItemID() + ".", ex);
        }
    }

    private EquipmentItem toItem(Document d) {
        return new EquipmentItem(d.getString("_id"), d.getString("typeID"),
                ItemStatus.valueOf(d.getString("status")));
    }
}