package ca.ufv.comp371.equipmentloan.domain;

public class EquipmentType {
    private final String typeID;
    private final String name;
    private final String description;

    public EquipmentType(String typeID, String name, String description) {
        this.typeID = typeID;
        this.name = name;
        this.description = description;
    }

    public String getTypeID() { return typeID; }
    public String getName() { return name; }
    public String getDescription() { return description; }
}