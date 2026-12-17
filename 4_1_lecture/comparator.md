# `Comparator<T>` у Java: принципи роботи, методи та реальні сценарії

`Comparator<T>` — функціональний інтерфейс у пакеті `java.util`, який задає зовнішнє правило порівняння двох об'єктів.

---

## 1. Контракт методу `compare`

Інтерфейс має один абстрактний метод:
```java
int compare(T o1, T o2);
```

Алгоритм сортування (`List.sort`, `Collections.sort`, `TreeSet`, `PriorityQueue`) передає два елементи у `compare` і перевіряє лише **знак** результату:
* **`< 0` (від'ємне)** — `o1` йде **перед** `o2` (`o1 < o2`)
* **`0`** — об'єкти вважаються **рівними** для сортування
* **`> 0` (додатне)** — `o1` йде **після** `o2` (`o1 > o2`)

### Чому не можна писати `o1.age - o2.age`
Через переповнення `int` (*Integer Overflow*). Якщо `o1 = -2_000_000_000` і `o2 = 2_000_000_000`, віднімання дасть додатне число замість від'ємного, і сортування зламається.

Використовуйте безпечні методи:
* `Integer.compare(a, b)`
* `Double.compare(a, b)`
* `Long.compare(a, b)`
* `String.compareTo(...)` / `String.compareToIgnoreCase(...)`

---

## 2. `Comparable` vs `Comparator`

| Критерій | `Comparable<T>` | `Comparator<T>` |
| :--- | :--- | :--- |
| Метод | `int compareTo(T other)` | `int compare(T o1, T o2)` |
| Де реалізується | Всередині самого класу | В окремому класі або лямбда-виразі |
| Кількість правил сортування | Лише **одне** (*natural ordering*) | **Скільки завгодно** (за ціною, датою, іменем тощо) |
| Коли використовувати | Якщо клас має очевидний основний порядок (`String`, `Integer`, `LocalDate`) | Коли потрібні різні варіанти сортування або немає доступу до коду класу |

---

## 3. Вбудовані методи (Java 8+)

Статичні та `default`-методи інтерфейсу дозволяють будувати правила сортування без громіздких анонімних класів:

```java
// Сортування за числовим полем (без boxing)
list.sort(Comparator.comparingInt(Person::getAge));

// Зворотний порядок
list.sort(Comparator.comparingInt(Person::getAge).reversed());

// Ланцюжок правил (багаторівневе сортування)
list.sort(
    Comparator.comparing(Person::getLastName)
              .thenComparing(Person::getName)
              .thenComparingInt(Person::getAge)
);

// Безпечна обробка null (уникнення NullPointerException)
list.sort(Comparator.comparing(
    Person::getLastName,
    Comparator.nullsLast(String::compareToIgnoreCase)
));
```

---

## 4. Реальне застосування в проєктах

### 4.1. Каталоги та інтернет-магазини (динамічне сортування з UI)
Користувач обирає фільтр: «від дешевих до дорогих», «за рейтингом», «новинки». Потрібний `Comparator` підставляється через `Map`:

```java
Map<String, Comparator<Product>> sorters = Map.of(
    "price_asc",  Comparator.comparing(Product::getPrice),
    "price_desc", Comparator.comparing(Product::getPrice).reversed(),
    "rating",     Comparator.comparingDouble(Product::getRating).reversed()
);
products.sort(sorters.getOrDefault(sortParam, sorters.get("price_asc")));
```

### 4.2. Сортування за кількома полями (таблиці, звіти, таблиця лідерів)
Наприклад, турнірна таблиця: спочатку за очками (спадання), при рівності — за різницею голів (спадання), при рівності — за алфавітом:

```java
Comparator<Team> leaderboard = Comparator
    .comparingInt(Team::getPoints).reversed()
    .thenComparingInt(Team::getGoalDiff).reversed()
    .thenComparing(Team::getName);
```

### 4.3. Черги з пріоритетами (`PriorityQueue`)
Обробка задач, де критичні (`HIGH`) виконуються раніше за звичайні (`LOW`), а всередині одного пріоритету — за часом надходження:

```java
Queue<Task> queue = new PriorityQueue<>(
    Comparator.comparingInt(Task::getPriority).reversed()
              .thenComparing(Task::getCreatedAt)
);
```

### 4.4. `TreeSet` та `TreeMap` (завжди відсортовані структури)
Зберігання даних у відсортованому вигляді без повторного виклику `sort()` після кожного додавання.

> **Важливо:** `TreeSet` та `TreeMap` визначають **унікальність** елемента через `compare() == 0`, а не через `equals()`. Якщо передати `Comparator.comparingInt(Person::getAge)`, то двох різних людей з однаковим віком `TreeSet` вважатиме дублікатами і другого не додасть.

---

## 5. Типові помилки

1. **Порушення транзитивності / симетрії:** `compare(a, b)` має бути протилежним за знаком до `compare(b, a)`. Якщо умова написана некоректно (наприклад, відсутня гілка `return 0`), TimSort викине `IllegalArgumentException: Comparison method violates its general contract!`.
2. **Плутанина з `reversed()` у ланцюжку:**
   ```java
   // НЕПРАВИЛЬНО: reversed() розверне ВЕСЬ попередній ланцюжок (і lastName, і age)
   Comparator.comparing(Person::getLastName)
             .thenComparingInt(Person::getAge)
             .reversed();

   // ПРАВИЛЬНО: передавати Comparator.reverseOrder() для конкретного поля
   Comparator.comparing(Person::getLastName)
             .thenComparing(Person::getAge, Comparator.reverseOrder());
   ```
3. **Забутий `null`:** якщо поле може містити `null`, `Comparator.comparing(Person::getName)` впаде з `NullPointerException`. Використовуйте `Comparator.nullsFirst(...)` або `Comparator.nullsLast(...)`.