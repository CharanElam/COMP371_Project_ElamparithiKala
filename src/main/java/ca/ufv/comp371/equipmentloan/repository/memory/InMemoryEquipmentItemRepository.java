package ca.ufv.comp371.equipmentloan.repository.memory;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import ca.ufv.comp371.equipmentloan.domain.EquipmentItem;
import ca.ufv.comp371.equipmentloan.domain.ItemStatus;
import ca.ufv.comp371.equipmentloan.repository.EquipmentItemRepository;

//DESIGN PATTERN: Repository implementation kept in memory. Used by the unit tests, so no database is needed.
public class InMemoryEquipmentItemRepository implements EquipmentItemRepository {
    private final Map<String, EquipmentItem> items = new LinkedHashMap<>();

    @Override public Optional<EquipmentItem> findByID(String id) { return Optional.ofNullable(items.get(id)); }

    @Override
    public Optional<EquipmentItem> findFirstAvailableByType(String typeID) {
        return items.values().stream()
                .filter(i -> i.getTypeID().equals(typeID) && i.getStatus() == ItemStatus.AVAILABLE)
                .findFirst();
    }

    @Override
    public List<EquipmentItem> findByStatus(ItemStatus status) {
        return items.values().stream().filter(i -> i.getStatus() == status).toList();
    }

    @Override public void save(EquipmentItem item) { items.put(item.getItemID(), item); }
}