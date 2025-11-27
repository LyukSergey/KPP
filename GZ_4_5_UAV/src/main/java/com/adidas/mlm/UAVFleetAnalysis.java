package com.adidas.mlm;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class UAVFleetAnalysis {

    public UAVFleetAnalysis() {
    }

    // 1. List IDs of Operational Combat UAVs
    // Return a list of IDs of operational UAVs of type COMBAT.
    public List<String> listOperationalCombatUAVs(List<UAV> uavs) {
        return uavs.stream()
                .filter(UAV::isOperational)             // Filter operational
                .filter(u -> u.getType() == UAVType.COMBAT) // Filter COMBAT
                .map(UAV::getId)                        // Map to ID
                .collect(Collectors.toList());
    }

    // 2. Display UAV with Most Missions
    // Print details of the UAV with the highest missionsCompleted.
    public void displayUAVWithMostMissions(List<UAV> uavs) {
        uavs.stream()
                .max(Comparator.comparingInt(UAV::getMissionsCompleted)) // Find max
                .ifPresentOrElse(
                        u -> System.out.println("UAV with most missions: " + u),
                        () -> System.out.println("No UAVs found.")
                );
    }

    // 3. Total Flight Hours for Recon UAVs
    // Calculate the total flight hours for all UAVs of type RECON.
    public int totalFlightHoursForReconUAVs(List<UAV> uavs) {
        return uavs.stream()
                .filter(u -> u.getType() == UAVType.RECON) // Filter RECON
                .mapToInt(UAV::getHoursFlown)              // Map to hours
                .sum();
    }

    // 4. Average Missions of Operational UAVs
    // Calculate the average number of missions completed by operational UAVs.
    public double averageMissionsOfOperationalUAVs(List<UAV> uavs) {
        return uavs.stream()
                .filter(UAV::isOperational)                // Filter operational
                .mapToInt(UAV::getMissionsCompleted)       // Map to missions
                .average()
                .orElse(0.0);
    }

    // 5. Group UAVs by Type
    // Group all UAVs by their UAVType.
    public Map<UAVType, List<UAV>> groupUAVsByType(List<UAV> uavs) {
        return uavs.stream()
                .collect(Collectors.groupingBy(UAV::getType));
    }

    // 6. Summary of Non-Operational UAVs by Type
    // Generate a summary of total flight hours for each type of non-operational UAVs.
    public Map<UAVType, Integer> summaryOfNonOperationalUAVsByType(List<UAV> uavs) {
        return uavs.stream()
                .filter(u -> !u.isOperational())           // Filter NON-operational
                .collect(Collectors.groupingBy(
                        UAV::getType,
                        Collectors.summingInt(UAV::getHoursFlown) // Sum hours
                ));
    }

    // --- Main Method ---
    public static void main(String[] args) {
        UAVFleetAnalysis analysis = new UAVFleetAnalysis();

        // Creating sample data
        List<UAV> fleet = new ArrayList<>();
        fleet.add(new UAV("RX-101", UAVType.RECON, 50, 200, true));
        fleet.add(new UAV("RX-102", UAVType.RECON, 120, 500, false)); // Non-operational
        fleet.add(new UAV("CB-201", UAVType.COMBAT, 15, 80, true));
        fleet.add(new UAV("CB-202", UAVType.COMBAT, 0, 10, true));
        fleet.add(new UAV("CB-203", UAVType.COMBAT, 40, 150, false)); // Non-operational
        fleet.add(new UAV("SP-301", UAVType.SUPPORT, 100, 400, true));

        System.out.println("--- Fleet Analysis ---");

        // 1. Test Operational Combat IDs
        System.out.println("\n1. Operational Combat UAV IDs:");
        List<String> combatIds = analysis.listOperationalCombatUAVs(fleet);
        combatIds.forEach(System.out::println);

        // 2. Test Most Missions
        System.out.println("\n2. UAV with most missions:");
        analysis.displayUAVWithMostMissions(fleet);

        // 3. Test Flight Hours Recon
        System.out.println("\n3. Total flight hours for RECON: " +
                analysis.totalFlightHoursForReconUAVs(fleet));

        // 4. Test Avg Missions Operational
        System.out.println("\n4. Avg missions for operational UAVs: " +
                analysis.averageMissionsOfOperationalUAVs(fleet));

        // 5. Test Group by Type
        System.out.println("\n5. Grouped by Type:");
        Map<UAVType, List<UAV>> grouped = analysis.groupUAVsByType(fleet);
        grouped.forEach((type, list) ->
                System.out.println(type + ": " + list.size() + " UAVs"));

        // 6. Test Summary Non-Operational Hours
        System.out.println("\n6. Non-Operational Flight Hours Summary:");
        Map<UAVType, Integer> summary = analysis.summaryOfNonOperationalUAVsByType(fleet);
        summary.forEach((type, hours) ->
                System.out.println(type + ": " + hours + " hours"));
    }
}
