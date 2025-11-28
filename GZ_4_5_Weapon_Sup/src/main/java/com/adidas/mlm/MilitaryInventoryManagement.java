package com.adidas.mlm;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class MilitaryInventoryManagement {

    private List<Supplier> supplies = new ArrayList<>();

    public MilitaryInventoryManagement() {
    }

    public void addSupply(Supplier supply) {
        supplies.add(supply);
    }

    public void displaySupplies() {
        System.out.println("\n--- All Supplies ---");
        supplies.forEach(System.out::println);
    }

    // 1. Filter Perishable Items with Low Quantity
    // Requirement: Return a list of names of perishable items with a quantity below 50.
    // Hint: Use filter(), map().
    public List<String> filterPerishableItemsWithLowQuantity(int threshold) {
        return supplies.stream()
                .filter(Supplier::isPerishable)           // Filter perishable items
                .filter(s -> s.quantity() < threshold)  // Filter quantity below threshold
                .map(Supplier::name)                      // Map to names
                .collect(Collectors.toList());          // Collect to list
    }

    // 2. Find Longest Stored Non-Perishable Item
    // Requirement: Find the non-perishable item that has been in storage the longest.
    // Hint: Use filter() and max().
    public Optional<Supplier> findLongestStoredNonPerishableItem() {
        return supplies.stream()
                .filter(s -> !s.isPerishable())         // Filter non-perishable
                .max(Comparator.comparingInt(Supplier::storageDays)); // Find max by storageDays
    }

    // 3. Total Quantity of Weaponry Supplies
    // Requirement: Calculate the total quantity of all supplies of type "Weaponry".
    // Hint: Use filter() and mapToInt() with sum().
    public int totalQuantityOfWeaponrySupplies() {
        return supplies.stream()
                .filter(s -> s.type() == SupplierType.WEAPONRY) // Filter for Weaponry
                .mapToInt(Supplier::quantity)                   // Map to int quantity
                .sum();                                       // Sum
    }

    // 4. Average Storage Days for Medical Supplies
    // Requirement: Find the average number of days in storage for items of type "Medical".
    // Hint: Use filter(), mapToInt(), and average().
    public double averageStorageDaysForMedicalSupplies() {
        return supplies.stream()
                .filter(s -> s.type() == SupplierType.MEDICAL)  // Filter for Medical
                .mapToInt(Supplier::storageDays)                // Map to int storageDays
                .average()                                    // Calculate average
                .orElse(0.0);                                 // Default if empty
    }

    // 5. Group Supplies by Type (New Method)
    // Requirement: Group all supplies by their type.
    // Hint: Use Collectors.groupingBy().
    public Map<SupplierType, List<Supplier>> groupSuppliesByType() {
        return supplies.stream()
                .collect(Collectors.groupingBy(Supplier::type));
    }

    // 6. Summary of Perishable Supplies by Type
    // Requirement: Create a summary of the total quantity of perishable supplies, grouped by their type.
    // Hint: Use filter(), collect(), Collectors.groupingBy(), and Collectors.summingInt().
    public void summaryOfPerishableSuppliesByType() {
        System.out.println("\n--- Summary of Perishable Supplies (Grouped by Type & Summed) ---");

        Map<SupplierType, Integer> summary = supplies.stream()
                .filter(Supplier::isPerishable) // Filter perishable
                .collect(Collectors.groupingBy(
                        Supplier::type,
                        Collectors.summingInt(Supplier::quantity) // Summing quantities
                ));

        summary.forEach((type, totalQty) ->
                System.out.println(type + ": " + totalQty));
    }

    // Method from original diagram (kept for utility)
    public void getSuppliesByType(SupplierType type) {
        System.out.println("\n--- Supplies of type: " + type + " ---");
        supplies.stream()
                .filter(s -> s.type() == type)
                .forEach(System.out::println);
    }

    public static void main(String[] args) {
        MilitaryInventoryManagement mim = new MilitaryInventoryManagement();

        // Adding test data
        mim.addSupply(new Supplier(SupplierType.WEAPONRY, "AK-74", 100, 365));
        mim.addSupply(new Supplier(SupplierType.WEAPONRY, "Javelin", 10, 50));
        mim.addSupply(new Supplier(SupplierType.MEDICAL, "Bandages", 500, 120));
        mim.addSupply(new Supplier(SupplierType.MEDICAL, "Morphine", 30, 10));  // Perishable, low qty
        mim.addSupply(new Supplier(SupplierType.FOOD, "MRE Packs", 1000, 10));
        mim.addSupply(new Supplier(SupplierType.FOOD, "Bread", 20, 2));         // Perishable, low qty
        mim.addSupply(new Supplier(SupplierType.CLOTHING, "Boots", 200, 600));

        // 1. Test Filter Perishable Low Quantity
        System.out.println("\n1. Perishable items with quantity < 50:");
        List<String> lowQtyPerishables = mim.filterPerishableItemsWithLowQuantity(50);
        lowQtyPerishables.forEach(System.out::println);

        // 2. Test Longest Stored Non-Perishable
        System.out.println("\n2. Longest stored non-perishable item:");
        mim.findLongestStoredNonPerishableItem()
                .ifPresent(s -> System.out.println(s.name() + " (" + s.storageDays() + " days)"));

        // 3. Test Total Weaponry
        System.out.println("\n3. Total Weaponry Quantity: " + mim.totalQuantityOfWeaponrySupplies());

        // 4. Test Average Storage Medical
        System.out.println("\n4. Avg storage days for Medical: " + mim.averageStorageDaysForMedicalSupplies());

        // 5. Test Group By Type
        System.out.println("\n5. Grouped by Type:");
        Map<SupplierType, List<Supplier>> grouped = mim.groupSuppliesByType();
        grouped.forEach((k, v) -> {
            System.out.println(k + ": " + v.size() + " items");
        });

        // 6. Test Summary Perishable
        mim.summaryOfPerishableSuppliesByType();
    }
}
