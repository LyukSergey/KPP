# Практичне заняття № 4/5: Практичне застосування Stream API (6 балів)

---

## Task 1: Military Inventory Management (Управління військовим інвентарем) 3 бали

### Умова завдання та методи для реалізації

1. **Фільтрація запасів короткого терміну зберігання із малою кількістю (`filterPerishableItemsWithLowQuantity`)**
   - **Опис:** вивести список продуктів короткого терміну зберігання (`FOOD`, `MEDICAL`), кількість яких менша за задане значення (наприклад, 50 або 100).
   - **Пояснення:** Фільтрує елементи з кількістю нижче порогу та виводить їх (або збирає назви у список).
   - **Підказка:** Використовуйте `filter()` та `map()` / `forEach()`.

2. **Пошук продукту з найдовшим терміном зберігання (`findLongestStoredNonPerishableItem`)**
   - **Опис:** Знайти продукт (не `FOOD` і не `MEDICAL`), який зберігається на складі найдовше.
   - **Пояснення:** Фільтрує продукт у якого найбільше значення `storageDays`.
   - **Підказка:** Використовуйте `filter()` та `max()`.

3. **Загальна кількість запасів озброєння / боєприпасів (`totalQuantityOfWeaponrySupplies`)**
   - **Опис:** Обчислити загальну кількість усіх запасів типу `AMMUNITION` («Weaponry»).
   - **Пояснення:** Фільтрує запаси потрібного типу та підсумовує їхню кількість (`quantity`).
   - **Підказка:** Використовуйте `filter()`, `mapToInt()` та `sum()`.

4. **Середній термін зберігання медичних запасів (`averageStorageDaysForMedicalSupplies`)**
   - **Опис:** Знайти середню кількість днів зберігання для предметів типу `MEDICAL`.
   - **Пояснення:** Фільтрує медичні запаси та обчислює середнє арифметичне значення `storageDays`.
   - **Підказка:** Використовуйте `filter()`, `mapToInt()` та `average()`.

5. **Групування / вибір запасів за типом (`getSuppliesByType`)**
   - **Опис:** Згрупувати всі запаси за їхнім типом (`SupplyType`) або вивести всі запаси заданого типу.
   - **Пояснення:** Групує запаси у `Map`, де ключем є тип, а значенням — список запасів (або фільтрує за переданим типом і виводить у консоль).
   - **Підказка:** Використовуйте `Collectors.groupingBy()` або `filter()`.

6. **Підсумок запасів з коротким терміном зберігання за типом (`summaryOfPerishableSuppliesByType`)**
   - **Опис:** Створити зведення загальної кількості запасів котрі швидко псуються (`FOOD`, `MEDICAL`), згрупованих за їхнім типом.
   - **Пояснення:** Фільтрує запаси котрі швидко псуються, групує їх за типом і підсумовує кількість (`quantity`) для кожного типу.
   - **Підказка:** Використовуйте `filter()`, `collect()`, `Collectors.groupingBy()` та `Collectors.summingInt()`.

### `SupplyType.java`

```java
public enum SupplyType {
    AMMUNITION,
    FOOD,
    MEDICAL,
    FUEL,
    EQUIPMENT
}
```

### `Supply.java`

```java
public record Supply(SupplyType type, String name, int quantity, int storageDays) {
    @Override
    public String toString() {
        return "Supply{type=" + type +
                ", name='" + name + '\'' +
                ", quantity=" + quantity +
                ", storageDays=" + storageDays + '}';
    }
}
```

### `MilitaryInventoryManagement.java`

```java
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MilitaryInventoryManagement {
    private final List<Supply> supplies = new ArrayList<>();

    public void addSupply(Supply supply) {
        // TODO: додати supply у список supplies
    }

    public void displaySupplies() {
        // TODO: вивести всі елементи supplies
    }

    /**
     * 1. Filter Perishable Items with Low Quantity
     * Hint: Use filter() (and map() / forEach() as needed).
     */
   //Perishable - короткий термін зберігання
    public void filterPerishableItemsWithLowQuantity(int threshold) {
        // TODO: реалізувати
    }

    /**
     * 2. Find Longest Stored Non-Perishable Item
     * Hint: Use filter() and max().
     */
    public Optional<Supply> findLongestStoredNonPerishableItem() {
        // TODO: реалізувати
        return Optional.empty();
    }

    /**
     * 3. Total Quantity of Weaponry Supplies
     * Hint: Use filter(), mapToInt(), and sum().
     */
    public int totalQuantityOfWeaponrySupplies() {
        // TODO: реалізувати
        return 0;
    }

    /**
     * 4. Average Storage Days for Medical Supplies
     * Hint: Use filter(), mapToInt(), and average().
     */
    public double averageStorageDaysForMedicalSupplies() {
        // TODO: реалізувати
        return 0.0;
    }

    /**
     * 5. Group Supplies by Type (або вивід за конкретним типом)
     * Hint: Use Collectors.groupingBy() or filter().
     */
    public void getSuppliesByType(SupplyType type) {
        // TODO: реалізувати
    }

    /**
     * 6. Summary of Perishable Supplies by Type
     * Hint: Use filter(), collect(), Collectors.groupingBy(), and Collectors.summingInt().
     */
    public void summaryOfPerishableSuppliesByType() {
        // TODO: реалізувати
    }

    public static void main(String[] args) {
        MilitaryInventoryManagement inventory = new MilitaryInventoryManagement();

        // Тестові дані згідно з Expected Results
        inventory.addSupply(new Supply(SupplyType.AMMUNITION, "5.56mm Bullets", 1000, 30));
        inventory.addSupply(new Supply(SupplyType.FOOD, "MRE Packs", 500, 10));
        inventory.addSupply(new Supply(SupplyType.MEDICAL, "First Aid Kits", 50, 15));
        inventory.addSupply(new Supply(SupplyType.FUEL, "Diesel", 2000, 5));
        inventory.addSupply(new Supply(SupplyType.EQUIPMENT, "Tents", 30, 45));
        inventory.addSupply(new Supply(SupplyType.FOOD, "Canned Beans", 200, 20));
        inventory.addSupply(new Supply(SupplyType.MEDICAL, "Antiseptic", 100, 60));

        System.out.println("Current Supplies:");
        inventory.displaySupplies();

        System.out.println("Supplies of type FOOD:");
        inventory.getSuppliesByType(SupplyType.FOOD);

        System.out.println("Summary of Perishable Supplies by Type:");
        inventory.summaryOfPerishableSuppliesByType();

        System.out.println("Total Quantity of Weaponry Supplies: " + inventory.totalQuantityOfWeaponrySupplies());
        System.out.println("Average Storage Days for Medical Supplies: " + inventory.averageStorageDaysForMedicalSupplies());

        inventory.findLongestStoredNonPerishableItem()
                .ifPresent(item -> System.out.println("Longest Stored Non-Perishable Item: " + item));

        System.out.println("Perishable items with quantity less than 100:");
        inventory.filterPerishableItemsWithLowQuantity(100);
    }
}
```

### Очікуваний результат (Task 1)

```text
Current Supplies:
Supply{type=AMMUNITION, name='5.56mm Bullets', quantity=1000, storageDays=30}
Supply{type=FOOD, name='MRE Packs', quantity=500, storageDays=10}
Supply{type=MEDICAL, name='First Aid Kits', quantity=50, storageDays=15}
Supply{type=FUEL, name='Diesel', quantity=2000, storageDays=5}
Supply{type=EQUIPMENT, name='Tents', quantity=30, storageDays=45}
Supply{type=FOOD, name='Canned Beans', quantity=200, storageDays=20}
Supply{type=MEDICAL, name='Antiseptic', quantity=100, storageDays=60}
Supplies of type FOOD:
Supply{type=FOOD, name='MRE Packs', quantity=500, storageDays=10}
Supply{type=FOOD, name='Canned Beans', quantity=200, storageDays=20}
Summary of Perishable Supplies by Type:
FOOD: 700
MEDICAL: 150
Total Quantity of Weaponry Supplies: 1000
Average Storage Days for Medical Supplies: 37.5
Longest Stored Non-Perishable Item: Supply{type=EQUIPMENT, name='Tents', quantity=30, storageDays=45}
Perishable items with quantity less than 100:
Supply{type=MEDICAL, name='First Aid Kits', quantity=50, storageDays=15}
```

---

## Task 2: UAV Fleet Analysis (Аналіз флоту БПЛА) 3 бали

### Умова завдання та методи для реалізації

1. **Список ID боєздатних ударних БПЛА (`listOperationalCombatUAVs`)**
   - **Опис:** Повернути список ідентифікаторів (`id`) усіх боєздатних (`operational == true`) БПЛА типу `COMBAT`.
   - **Пояснення:** Фільтрує оперативні БПЛА типу `COMBAT`, перетворює їх на `id` та збирає у `List<String>`.
   - **Підказка:** Використовуйте `filter()` та `map()`.

2. **Виведення БПЛА з найбільшою кількістю місій (`displayUAVWithMostMissions`)**
   - **Опис:** Вивести інформацію про БПЛА з найбільшою кількістю виконаних місій (`missionsCompleted`) або повідомлення, якщо таких немає.
   - **Пояснення:** Знаходить БПЛА з максимумом місій і друкує його за допомогою `ifPresentOrElse()` для обробки порожнього списку.
   - **Підказка:** Використовуйте `max()` разом із `ifPresentOrElse()`.

3. **Загальний наліт годин для розвідувальних БПЛА (`totalFlightHoursForReconUAVs`)**
   - **Опис:** Обчислити загальну кількість годин польоту для всіх БПЛА типу `RECON`.
   - **Пояснення:** Фільтрує БПЛА типу `RECON`, дістає `hoursFlown` та підсумовує їх.
   - **Підказка:** Використовуйте `filter()`, `mapToInt()` та `sum()`.

4. **Середня кількість місій боєздатних БПЛА (`averageMissionsOfOperationalUAVs`)**
   - **Опис:** Обчислити середню кількість виконаних місій серед боєздатних БПЛА, використовуючи `orElse` для випадку відсутності даних.
   - **Пояснення:** Фільтрує оперативні БПЛА, дістає `missionsCompleted` і рахує середнє; якщо жодного немає — повертає `0.0`.
   - **Підказка:** Використовуйте `filter()`, `mapToInt()` та `average()` з `orElse()`.

5. **Групування БПЛА за типом (`groupUAVsByType`)**
   - **Опис:** Згрупувати всі БПЛА за їхнім типом (`UAVType`).
   - **Пояснення:** Повертає `Map<UAVType, List<UAV>>`, де ключ — тип БПЛА, значення — список БПЛА цього типу.
   - **Підказка:** Використовуйте `Collectors.groupingBy()`.

6. **Підсумок неробочих БПЛА за типом (`summaryOfNonOperationalUAVsByType`)**
   - **Опис:** Сформувати зведення загальної кількості годин польоту (`hoursFlown`) для кожного типу неробочих (`operational == false`) БПЛА.
   - **Пояснення:** Фільтрує неробочі БПЛА, групує їх за типом і підсумовує `hoursFlown` для кожного типу.
   - **Підказка:** Використовуйте `filter()`, `collect()`, `Collectors.groupingBy()` та `Collectors.summingInt()`.

### `UAVType.java`

```java
public enum UAVType {
    COMBAT,
    RECON,
    TRANSPORT
}
```

### `UAV.java`

```java
public class UAV {
    private final String id;
    private final UAVType type;
    private final int hoursFlown;
    private final int missionsCompleted;
    private final boolean operational;

    public UAV(String id, UAVType type, int hoursFlown, int missionsCompleted, boolean operational) {
        this.id = id;
        this.type = type;
        this.hoursFlown = hoursFlown;
        this.missionsCompleted = missionsCompleted;
        this.operational = operational;
    }

    public String id() {
        return id;
    }

    public UAVType type() {
        return type;
    }

    public int hoursFlown() {
        return hoursFlown;
    }

    public int missionsCompleted() {
        return missionsCompleted;
    }

    public boolean operational() {
        return operational;
    }

    @Override
    public String toString() {
        return "UAV{id='" + id + '\'' +
                ", type=" + type +
                ", hoursFlown=" + hoursFlown +
                ", missionsCompleted=" + missionsCompleted +
                ", operational=" + operational + '}';
    }
}
```

### `UAVFleetAnalysis.java`

```java
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class UAVFleetAnalysis {

    /**
     * 1. List IDs of Operational Combat UAVs
     * Hint: Use filter() and map().
     */
    public static List<String> listOperationalCombatUAVs(List<UAV> uavs) {
        // TODO: реалізувати
        return Collections.emptyList();
    }

    /**
     * 2. Display UAV with Most Missions
     * Hint: Use max() with ifPresentOrElse().
     */
    public static void displayUAVWithMostMissions(List<UAV> uavs) {
        // TODO: реалізувати
    }

    /**
     * 3. Total Flight Hours for Recon UAVs
     * Hint: Use filter(), mapToInt(), and sum().
     */
    public static int totalFlightHoursForReconUAVs(List<UAV> uavs) {
        // TODO: реалізувати
        return 0;
    }

    /**
     * 4. Average Missions of Operational UAVs
     * Hint: Use filter(), mapToInt(), and average() with orElse().
     */
    public static double averageMissionsOfOperationalUAVs(List<UAV> uavs) {
        // TODO: реалізувати
        return 0.0;
    }

    /**
     * 5. Group UAVs by Type
     * Hint: Use Collectors.groupingBy().
     */
    public static Map<UAVType, List<UAV>> groupUAVsByType(List<UAV> uavs) {
        // TODO: реалізувати
        return Collections.emptyMap();
    }

    /**
     * 6. Summary of Non-Operational UAVs by Type
     * Hint: Use filter(), collect(), Collectors.groupingBy(), and Collectors.summingInt().
     */
    public static Map<UAVType, Integer> summaryOfNonOperationalUAVsByType(List<UAV> uavs) {
        // TODO: реалізувати
        return Collections.emptyMap();
    }

    public static void main(String[] args) {
        // Тестові дані згідно з Expected Results
        List<UAV> fleet = List.of(
                new UAV("UAV001", UAVType.RECON, 120, 15, true),
                new UAV("UAV002", UAVType.COMBAT, 250, 20, true),
                new UAV("UAV003", UAVType.TRANSPORT, 300, 25, false),
                new UAV("UAV004", UAVType.COMBAT, 180, 30, true),
                new UAV("UAV005", UAVType.RECON, 100, 12, false)
        );

        System.out.println("1. Operational Combat UAVs: " + listOperationalCombatUAVs(fleet));

        System.out.println("2. UAV with Most Missions:");
        displayUAVWithMostMissions(fleet);

        System.out.println("3. Total Flight Hours for Recon UAVs: " + totalFlightHoursForReconUAVs(fleet));
        System.out.println("4. Average Missions of Operational UAVs: " + averageMissionsOfOperationalUAVs(fleet));

        System.out.println("5. Grouped UAVs by Type:");
        Map<UAVType, List<UAV>> grouped = groupUAVsByType(fleet);
        grouped.forEach((type, list) -> {
            System.out.println(type + ":");
            list.forEach(uav -> System.out.println("- " + uav));
            System.out.println();
        });

        System.out.println("6. Summary of Non-Operational UAVs by Type: " + summaryOfNonOperationalUAVsByType(fleet));
    }
}
```

### Очікуваний результат (Task 2)

```text
1. Operational Combat UAVs: [UAV002, UAV004]
2. UAV with Most Missions:
UAV with most missions: UAV{id='UAV004', type=COMBAT, hoursFlown=180, missionsCompleted=30, operational=true}
3. Total Flight Hours for Recon UAVs: 220
4. Average Missions of Operational UAVs: 21.666666666666668
5. Grouped UAVs by Type:
COMBAT:
- UAV{id='UAV002', type=COMBAT, hoursFlown=250, missionsCompleted=20, operational=true}
- UAV{id='UAV004', type=COMBAT, hoursFlown=180, missionsCompleted=30, operational=true}

TRANSPORT:
- UAV{id='UAV003', type=TRANSPORT, hoursFlown=300, missionsCompleted=25, operational=false}

RECON:
- UAV{id='UAV001', type=RECON, hoursFlown=120, missionsCompleted=15, operational=true}
- UAV{id='UAV005', type=RECON, hoursFlown=100, missionsCompleted=12, operational=false}

6. Summary of Non-Operational UAVs by Type: {TRANSPORT=300, RECON=100}
```