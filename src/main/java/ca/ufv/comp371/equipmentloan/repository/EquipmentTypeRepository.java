package ca.ufv.comp371.equipmentloan.repository;

import java.util.List;
import java.util.Optional;

import ca.ufv.comp371.equipmentloan.domain.EquipmentType;

//DESIGN PATTERN: Repository. Services use this interface, so they never see MongoDB.
public interface EquipmentTypeRepository {
    Optional<EquipmentType> findByID(String id);
    List<EquipmentType> findAll();
    void save(EquipmentType type);
}