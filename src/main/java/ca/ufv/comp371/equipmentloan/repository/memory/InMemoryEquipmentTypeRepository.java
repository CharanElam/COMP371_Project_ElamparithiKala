package ca.ufv.comp371.equipmentloan.repository.memory;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import ca.ufv.comp371.equipmentloan.domain.EquipmentType;
import ca.ufv.comp371.equipmentloan.repository.EquipmentTypeRepository;

//DESIGN PATTERN: Repository implementation kept in memory. Used by the unit tests, so no database is needed.
public class InMemoryEquipmentTypeRepository implements EquipmentTypeRepository {
    private final Map<String, EquipmentType> types = new LinkedHashMap<>();

    @Override public Optional<EquipmentType> findByID(String id) { return Optional.ofNullable(types.get(id)); }
    @Override public List<EquipmentType> findAll() { return new ArrayList<>(types.values()); }
    @Override public void save(EquipmentType type) { types.put(type.getTypeID(), type); }
}