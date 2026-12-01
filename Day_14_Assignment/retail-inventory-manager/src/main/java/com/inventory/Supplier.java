package com.inventory;

/**
 * Represents a product supplier.
 * Implements Identifiable so it can also be stored in Repository<Supplier>.
 */
public class Supplier implements Identifiable {
    private String supplierId;
    private String name;
    private String contactEmail;

    public Supplier(String supplierId, String name, String contactEmail) {
        this.supplierId = supplierId;
        this.name = name;
        this.contactEmail = contactEmail;
    }

    @Override
    public String getId() {
        return supplierId;
    }

    public String getName() {
        return name;
    }

    public String getContactEmail() {
        return contactEmail;
    }

    @Override
    public String toString() {
        return String.format("[%s] %-18s | Contact: %s", supplierId, name, contactEmail);
    }
}
