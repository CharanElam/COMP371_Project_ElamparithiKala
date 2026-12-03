package ca.ufv.comp371.equipmentloan.repository;

import java.util.List;
import java.util.Optional;

import ca.ufv.comp371.equipmentloan.domain.EquipmentItem;
import ca.ufv.comp371.equipmentloan.domain.ItemStatus;

//DESIGN PATTERN: Repository. Services use this interface, so they never see MongoDB.
public interface EquipmentItemRepository {
    Optional<EquipmentItem> findByID(String id);
    Optional<EquipmentItem> findFirstAvailableByType(String typeID);
    List<EquipmentItem> findByStatus(ItemStatus status);
    void save(EquipmentItem item);
}