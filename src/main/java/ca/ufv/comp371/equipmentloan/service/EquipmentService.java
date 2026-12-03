package ca.ufv.comp371.equipmentloan.service;

import java.util.List;
import java.util.UUID;

import ca.ufv.comp371.equipmentloan.domain.EquipmentItem;
import ca.ufv.comp371.equipmentloan.domain.EquipmentType;
import ca.ufv.comp371.equipmentloan.domain.ItemStatus;
import ca.ufv.comp371.equipmentloan.repository.EquipmentItemRepository;
import ca.ufv.comp371.equipmentloan.repository.EquipmentTypeRepository;

//Service layer: equipment types and items (F1 and F5).
public class EquipmentService {
    private final EquipmentTypeRepository typeRepo;
    private final EquipmentItemRepository itemRepo;

    public EquipmentService(EquipmentTypeRepository typeRepo, EquipmentItemRepository itemRepo) {
        this.typeRepo = typeRepo;
        this.itemRepo = itemRepo;
    }

    public EquipmentType addEquipmentType(String name, String description) {
        EquipmentType type = new EquipmentType(UUID.randomUUID().toString().substring(0, 8), name, description);
        typeRepo.save(type);
        return type;
    }

    //F5: registers one physical item as Available.
    public EquipmentItem addEquipmentItem(String itemID, String typeID) {
        typeRepo.findByID(typeID)
                .orElseThrow(() -> new IllegalArgumentException("Equipment type not found: " + typeID));
        EquipmentItem item = new EquipmentItem(itemID, typeID, ItemStatus.AVAILABLE);
        itemRepo.save(item);
        return item;
    }

    //F1: items a student could request.
    public List<EquipmentItem> searchAvailable() {
        return itemRepo.findByStatus(ItemStatus.AVAILABLE);
    }

    //Lets the UI show the available equipment types.
    public List<EquipmentType> listTypes() {
        return typeRepo.findAll();
    }
}