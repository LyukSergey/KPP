package com.adidas.mlm;

class Supply {
    private String name;
    private SupplyType type;
    private int quantity;
    private int storageDays;

    public Supply(SupplyType type, String name, int quantity, int storageDays) {
        this.type = type;
        this.name = name;
        this.quantity = quantity;
        this.storageDays = storageDays;
    }

    public String name() { return name; }
    public SupplyType type() { return type; }
    public int quantity() { return quantity; }
    public int storageDays() { return storageDays; }

    @Override
    public String toString() {
        return String.format("Supply{name='%s', type=%s, qty=%d, days=%d}",
                name, type, quantity, storageDays);
    }

    // Helper to check if item is perishable
    public boolean isPerishable() {
        return type == SupplyType.FOOD || type == SupplyType.MEDICAL;
    }
}

