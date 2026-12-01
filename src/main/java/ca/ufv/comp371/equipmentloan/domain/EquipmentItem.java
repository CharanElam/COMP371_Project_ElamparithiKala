package ca.ufv.comp371.equipmentloan.domain;

public class EquipmentItem {
    private final String itemID;
    private final String typeID;
    private ItemStatus status;

    public EquipmentItem(String itemID, String typeID, ItemStatus status) {
        this.itemID = itemID;
        this.typeID = typeID;
        this.status = status;
    }

    public String getItemID() { return itemID; }
    public String getTypeID() { return typeID; }
    public ItemStatus getStatus() { return status; }

    /** Available -> Reserved (loan approved). */
    public void reserve() {
        require(ItemStatus.AVAILABLE, "reserve");
        status = ItemStatus.RESERVED;
    }

    /** Reserved -> OnLoan (student collects the item). */
    public void checkOut() {
        require(ItemStatus.RESERVED, "check out");
        status = ItemStatus.ON_LOAN;
    }

    /** OnLoan -> Available (item returned). */
    public void release() {
        require(ItemStatus.ON_LOAN, "release");
        status = ItemStatus.AVAILABLE;
    }

    private void require(ItemStatus expected, String action) {
        if (status != expected) {
            throw new IllegalStateException("Cannot " + action + " item " + itemID
                    + ": status is " + status + ", expected " + expected);
        }
    }
}