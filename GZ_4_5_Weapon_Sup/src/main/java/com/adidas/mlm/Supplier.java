package com.adidas.mlm;

class Supplier {
    private String name;
    private SupplierType type;
    private int quantity;
    private int storageDays;

    public Supplier(SupplierType type, String name, int quantity, int storageDays) {
        this.type = type;
        this.name = name;
        this.quantity = quantity;
        this.storageDays = storageDays;
    }

    public String name() { return name; }
    public SupplierType type() { return type; }
    public int quantity() { return quantity; }
    public int storageDays() { return storageDays; }

    @Override
    public String toString() {
        return String.format("Supply{name='%s', type=%s, qty=%d, days=%d}",
                name, type, quantity, storageDays);
    }

    // Helper to check if item is perishable
    public boolean isPerishable() {
        return type == SupplierType.FOOD || type == SupplierType.MEDICAL;
    }
}

