package ca.ufv.comp371.equipmentloan.persistence.mongo;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.bson.Document;

import com.mongodb.MongoException;
import com.mongodb.client.MongoCollection;
import static com.mongodb.client.model.Filters.eq;
import com.mongodb.client.model.ReplaceOptions;

import ca.ufv.comp371.equipmentloan.domain.EquipmentType;
import ca.ufv.comp371.equipmentloan.repository.EquipmentTypeRepository;
import ca.ufv.comp371.equipmentloan.repository.RepositoryException;

//DESIGN PATTERN: Repository implementation for equipment types.
public class MongoEquipmentTypeRepository implements EquipmentTypeRepository {
    private final MongoCollection<Document> collection;

    public MongoEquipmentTypeRepository(MongoCollection<Document> collection) {
        this.collection = collection;
    }

    @Override
    public Optional<EquipmentType> findByID(String id) {
        try {
            Document d = collection.find(eq("_id", id)).first();
            return Optional.ofNullable(d).map(this::toType);
        } catch (MongoException ex) {
            throw new RepositoryException("Could not read equipment type " + id + ".", ex);
        }
    }

    @Override
    public List<EquipmentType> findAll() {
        try {
            List<EquipmentType> types = new ArrayList<>();
            for (Document d : collection.find()) {
                types.add(toType(d));
            }
            return types;
        } catch (MongoException ex) {
            throw new RepositoryException("Could not read equipment types.", ex);
        }
    }

    @Override
    public void save(EquipmentType type) {
        Document d = new Document("_id", type.getTypeID())
                .append("name", type.getName())
                .append("description", type.getDescription());
        try {
            collection.replaceOne(eq("_id", type.getTypeID()), d, new ReplaceOptions().upsert(true));
        } catch (MongoException ex) {
            throw new RepositoryException("Could not save equipment type " + type.getTypeID() + ".", ex);
        }
    }

    private EquipmentType toType(Document d) {
        return new EquipmentType(d.getString("_id"), d.getString("name"), d.getString("description"));
    }
}