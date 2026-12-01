package ca.ufv.comp371.equipmentloan.repository;

import java.util.List;
import java.util.Optional;

import ca.ufv.comp371.equipmentloan.domain.EquipmentType;

public interface EquipmentTypeRepository {
    Optional<EquipmentType> findByID(String id);
    List<EquipmentType> findAll();
    void save(EquipmentType type);
}