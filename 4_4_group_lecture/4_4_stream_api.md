# Групове заняття № 4/4: Обробка наборів даних засобами Stream API

**Дисципліна:** Кросплатформне програмування  
**Змістовий модуль № 4:** Реалізація Stream API

**Навчальні питання:**

1. Загальні поняття потокового API
2. Способи створення потоків
3. Проміжні та термінальні операції

---

## Частина 1. Загальні поняття Stream API

**Потік (stream)** — це послідовність об’єктів, яка підтримує різні послідовні та паралельні агрегатні операції. Це **не** колекція чи
структура даних, де можна зберігати дані, а **конвеєр**, який складається з:

1. **Джерело потоку (stream source)** — об’єкт типу `Stream`, який містить початкову інформацію.
2. **Проміжні операції (intermediate operations)** — виконують дії над даними та повертають інший потік. Вони **ліниві (lazy evaluation)**:
   не виконуються, поки не викличеться термінальна операція.
3. **Термінальні операції (terminal operations)** — генерують фінальний результат після виконання всіх проміжних операцій.
4. Стрім у Java **запускається лише термінальною операцією** через ліниві обчислення (lazy evaluation): проміжні операції (filter, map,
   sorted,
   peek) не обробляють дані одразу, а лише будують ланцюжок (конвеєр) перетворень і повертають новий Stream. Реальне виконання стартує
   тільки тоді, коли викликається термінальна операція (collect, count, findFirst, forEach, reduce тощо), яка вимагає конкретний результат.

```java
List<Integer> list = Stream.of(1, 2, 3, 4, 5) // Stream source
        .filter(x -> x % 2 == 0)              // Intermediate operation
        .collect(Collectors.toList());        // Terminal operation
```

![img.png](img.png)

### Java 7 vs Stream API

**Java 7:**

```java
//GROCERY - продукти
List<Transaction> groceryTransactions = new ArrayList<>();
for(Transaction t :transactions){
        if(t.getType() ==Transaction.GROCERY){
        groceryTransactions.add(t);
    }
}
Collections.sort(groceryTransactions, new Comparator<Transaction>() {
    public int compare (Transaction t1, Transaction t2){
        return t2.getValue().compareTo(t1.getValue());
    }
});
List<Integer> transactionIds = new ArrayList<>();
for(Transaction t :groceryTransactions){
        transactionIds.add(t.getId());
}
```

**Stream API:**

```java
List<Integer> transactionsIds =
        transactions.stream()
                .filter(t -> t.getType() == Transaction.GROCERY)
                .sorted(comparing(Transaction::getValue).reversed())
                .map(Transaction::getId)
                .collect(toList());
```

---

## Частина 2. Способи створення потоків (Different Ways to Create Streams)

### `Stream.empty()`

Створює пустий потік без жодних значень. Дозволяє уникнути `NullPointerException`, коли викликаються відповідні методи.

**Syntax:**

```java
Stream<T> stream = Stream.empty();
```

**Example:**

```java
Stream<Integer> stream = Stream.empty();
System.out.println(stream.count()); // 0
```

---

### `Stream.builder()`

Повертає `builder` (патерн проєктування для покрокового конструювання об’єктів). Об’єкти додаються через `add()`, а виклик `build()` створює
об’єкт `Stream`.

**Syntax:**

```java
Stream.Builder<T> builder = Stream.builder();
Stream<T> stream = builder.build();
```

**Example:**

```java
Stream.Builder<String> builder = Stream.builder();
builder.add("Duncan Macleod")
        .add("Renegade")
        .add("Chuck Norris");

Stream<String> stream = builder.build();
stream.forEach(System.out::println);
```

---

### `Stream.of()`

Створює потік з визначеними значеннями. Може приймати одне або кілька значень.

**Syntax:**

```java
// Single value
Stream<T> stream = Stream.of(T value);

// Multiple values
Stream<T> stream = Stream.of(T...values);
```

**Example:**

```java
Stream<Integer> stream1 = Stream.of(1);
System.out.println("Size of Stream1: "+stream1.count()); // 1

Stream<Integer> stream2 = Stream.of(1, 2, 3);
System.out.println("Size of Stream2: "+stream2.count()); // 3
```

---

### `Arrays.stream()`

Створює об’єкт потоку з існуючого масиву. Результуючий потік містить усі елементи масиву.

**Syntax:**

```java
Stream<T> stream = Arrays.stream(T[]array);
```

**Example:**

```java
Integer[] array = new Integer[]{1, 2, 3, 4, 5};
Stream<Integer> stream = Arrays.stream(array);
System.out.println("Size: "+stream.count()); // Size: 5
```

---

### `Stream.concat()`

З’єднує два існуючих потоки в один. Результуючий потік складається з усіх елементів першого потоку, за якими йдуть усі елементи другого.

**Syntax:**

```java
Stream<T> stream = Stream.concat(Stream < T > stream1, Stream < T > stream2);
```

![concat demo](./assets/concat.gif)

**Example:**

```java
Stream<Integer> stream1 = Stream.of(1, 2, 3);
Stream<Integer> stream2 = Stream.of(4, 5);
Stream<Integer> stream3 = Stream.concat(stream1, stream2);
System.out.println("Elements of concatenated stream");
stream3.forEach(System.out::println);
```

---

### `Stream.generate()`

Повертає безкінечний послідовний невпорядкований потік, значення якого генеруються наданим постачальником (`Supplier`). Корисний для
генерації випадкових чисел, `UUID` тощо. Обов'язково обмежуйте кількість елементів через `limit()`.

* **Infinite (безкінечний)** — кількість можливих значень потоку необмежена.
* **Unordered (невпорядкований)** — повторне виконання може дати інші результати.
* **Supplier (постачальник)** — функціональний інтерфейс, який не приймає аргументів, але повертає результат.

**Syntax:**

```java
//Supplier - постачальник
Stream<T> stream = Stream.generate(Supplier < T > supplier);
```

![generate demo](./assets/generate.gif)
**Example:**

```java
List<UUID> uuids = Stream.generate(UUID::randomUUID)
        .limit(3)
        .collect(Collectors.toList());
uuids.forEach(System.out::println);
```

**Output:**

```text
7f39f844-c04a-4cc7-a5df-5504a09d8b79
f3dba81f-67d3-47a1-9dcf-2db4db042895
56361591-f256-496f-9f01-58e991ea9e33
```

---

### `Stream.iterate()`

Повертає безкінечний послідовний впорядкований потік, значення якого генеруються визначеним способом (`UnaryOperator`). Приймає початкове
значення (`seed`) та унарний оператор. Першим елементом буде `seed`, кожен наступний обчислюється з попереднього.

* **Ordered (впорядкований)** — повторне виконання генерує одні й ті ж результати.
* **UnaryOperator** — приймає один аргумент і повертає результат того ж типу.

**Syntax:**

```java
Stream<T> stream = Stream.iterate(T seed, UnaryOperator < T > unaryOperator);
```

![iterate demo](assets/iterate.gif)

**Example:**

```java
List<Integer> values = Stream.iterate(1, n -> n * 2)
        .limit(5)
        .collect(Collectors.toList());
values.forEach(System.out::println);
```

**Output:**

```text
1
2
4
8
16
```

---

## Частина 3. Проміжні операції (Intermediate Operations)

![img_2.png](img_2.png)

![example_1_explained demo](assets/example_1_explained.gif)

### `filter()`

Повертає потік з елементами, які задовольняють деяку умову (`Predicate`). Предикат — функціональний інтерфейс, який приймає один аргумент і
повертає `boolean`.

![filter demo](assets/filter.gif)

**Example:**

```java
List<Integer> list = new ArrayList<>(Arrays.asList(1, 2, 3, 4, 5));

list.stream()
        .filter(x ->x %2==0)
        .forEach(System.out::println); // 2, 4

list.stream()
        .filter(x ->x >3)
        .forEach(x ->System.out.print(x +" ")); // 4 5
```

---

### `map()`

Повертає потік з результуючими елементами після застосування деякої функції до кожного з них. Може використовуватись для зміни типу
елементів.

![map demo](assets/map.gif)

**Example:**

```java
Stream.of("3","4","5")
        .map(Integer::parseInt)
        .map(x ->x +10)
        .forEach(System.out::println); // 13 14 15

Stream.of("10","11","111")
        .map(x ->Integer.parseInt(x, 2))
        .forEach(System.out::println); // 2 3 7

Stream.of("Glory","to","Ukraine")
        .map(String::length)
        .forEach(System.out::println); // 5 2 7
```

---

### `sorted()`

Повертає потік елементів, відсортованих у натуральному порядку або відповідно до наданого `Comparator`.

**Example 1:**

```java
List<Integer> list = Stream.of(-2, 3, 15, 0, 6)
        .sorted()
        .collect(Collectors.toList());
list.forEach(System.out::println); // -2 0 3 6 15
```

**Example 2 (з об'єктами та компаратором):**

```java
Stream.Builder<Person> builder = Stream.builder();
builder.add(new Person(76, "John","Doe"));
        builder.add(new Person(25, "Jane","Doe"));
        builder.add(new Person(42, "Adam","Smith"));

Stream<Person> people = builder.build();
people.sorted(Comparator.comparingInt(Person::getAge))
        .forEach(System.out::println);
```

**Output:**

```text
Person(age=25, name=Jane, lastName=Doe)
Person(age=42, name=Adam, lastName=Smith)
Person(age=76, name=John, lastName=Doe)
```

**Example 3 (зворотний порядок + `limit` та `filter`):**

```java
Stream.of('a','c','b','x','z','y')
        .sorted(Comparator.reverseOrder())
        .limit(3)
        .forEach(System.out::println); // z y x

List<String> fruits = Stream.of("banana", "apple", "watermelon", "kiwi")
        .filter(x -> x.length() > 4)
        .sorted()
        .collect(Collectors.toList());
System.out.println(fruits); // [apple, banana, watermelon]
```

---

### `distinct()`

Повертає потік елементів, у якому видалені всі дублікати (для об'єктів використовуються `equals` та `hashCode`).

**Example:**

```java
final List<Integer> list = new ArrayList<>(Arrays.asList(1, 1, 2, 2, 3));
final List<Integer> ans = list.stream()
        .distinct()
        .collect(Collectors.toList());
System.out.println(ans); // [1, 2, 3]

long unique = Stream.of(
                new Person(10, "Duke", "Lambert"),
                new Person(37, "Lisa", "Dark"),
                new Person(28, "Steve", "Harris"),
                new Person(28, "Steve", "Harris"))
        .distinct()
        .count();
System.out.println(unique); // 3
```

---

### `peek()`

Повертає потік, який складається з тих самих елементів після застосування деякої дії над кожним елементом. Корисно для налагодження (
наприклад, роздрукувати значення між проміжними операціями).

**Example 1:**

```java
final List<Integer> list = new ArrayList<>(Arrays.asList(1, 2, 3, 4, 5));
final List<Integer> ans = list.stream()
        .filter(value -> value % 2 == 0)
        .peek(value -> System.out.println("Filtered " + value))
        .map(value -> value * 10)
        .collect(Collectors.toList());
System.out.println(Arrays.toString(ans.toArray()));
```

**Output:**

```text
Filtered 2
Filtered 4
[20, 40]
```

**Example 2 (демонстрація поелементного проходження конвеєра):**

```java
//%d — специфікатор формату для цілого числа (decimal integer): підставляє поточне значення x (наприклад, 0, 3, 5).
Stream.of(0,3,0,0,5)
        .peek(x ->System.out.format("before distinct: %d%n",x))
        .distinct()
        .peek(x ->System.out.format("after distinct: %d%n",x))
        .map(x ->x *x)
        .forEach(x ->System.out.format("after map: %d%n",x));
```

**Output:**

```text
before distinct: 0
after distinct: 0
after map: 0
before distinct: 3
after distinct: 3
after map: 9
before distinct: 0
before distinct: 0
before distinct: 5
after distinct: 5
after map: 25
```

---

### `limit()`

Повертає потік з елементами, кількість яких обмежена наданим значенням розміру.

**Example:**

```java
Random random = new Random();
List<Integer> result = Stream.generate(() -> random.nextInt(20))
        .limit(4)
        .collect(Collectors.toList());
```

---

### `takeWhile()` *(Java 9+)*

Повертає елементи до тих пір, поки вони задовольняють умову (`Predicate` повертає `true`). Схожий на `limit()`, але працює не з числом, а з
умовою.

![takewhile demo](assets/takewhile.gif)

**Example:**

```java
Stream.of(1,2,3,4,2,5)
        .takeWhile(x ->x< 3)
        .forEach(System.out::println); // 1 2
```

---

### `skip()`

Повертає потік, який складається з елементів, перші `N` з яких пропускаються.

**Example:**

```java
List<Integer> list = new ArrayList<>(Arrays.asList(1, 2, 3, 4, 5));
List<Integer> ans = list.stream()
        .skip(2)
        .collect(Collectors.toList());
System.out.println(ans); // [3, 4, 5]
```

---

### `dropWhile()` *(Java 9+)*

Пропускає елементи до тих пір, поки вони задовольняють умову, потім повертає частину потоку, яка залишилась. Якщо для першого елемента
предикат повернув `false`, жодного елемента пропущено не буде.

![dropwhile demo](assets/dropwhile.gif)

**Example:**

```java
Stream.of(1,2,3,4,2,5)
        .dropWhile(x ->x< 3)
        .forEach(System.out::println); // 3 4 2 5
```

---

## Частина 4. Термінальні операції (Terminal Operations)

### `forEach()`

Виконує перебір елементів потоку і застосовує до них певну дію. Для паралельних потоків **не гарантує** збереження порядку елементів.

**Example:**

```java
List<Integer> list = new ArrayList<>(Arrays.asList(1, 2, 3, 4));
list.stream().forEach(System.out::println); // 1 2 3 4
```

---

### `forEachOrdered()`

Схожий за принципом роботи на `forEach()`, але для паралельних потоків **гарантує** збереження порядку елементів.

**Example:**

```java
Stream.of("A","B","C")
        .parallel()
        .forEach(x ->System.out.println("forEach: "+x));

        Stream.of("A","B","C")
        .parallel()
        .forEachOrdered(x ->System.out.println("forEachOrdered: "+x));
```

**Output:**

```text
forEach: C
forEach: B
forEach: A
forEachOrdered: A
forEachOrdered: B
forEachOrdered: C
```

---

### `count()`

Повертає загальну кількість елементів потоку (`long`).

**Example:**

```java
long count = Stream.of(1, 6, 7, 9, 14, 5)
        .filter(x -> x > 3)
        .count();
System.out.println("Count: "+count); // Count: 5
```

---

### `reduce()`

Дозволяє перетворити всі елементи потоку в один об’єкт (наприклад, порахувати суму). Спочатку береться `identity` і перший елемент,
застосовується `accumulator`, і `identity` стає результатом. Далі процес повторюється для решти елементів.

![reduce.gif](assets/reduce.gif)

**Example:**

```java
int sum = Stream.of(1, 2, 3, 4, 5)
        .reduce(0, (acc, x) -> acc + x); // sum = 15

int result = Stream.of(
                new Person(12, "Petro", "Petrenko"),
                new Person(64, "Ivan", "Ivanenko"),
                new Person(27, "Maria", "Romashka"))
        .reduce(0, (acc, pers) -> acc + pers.getAge(), Integer::sum);
System.out.println(result); // 103
```

---

### `toArray()`

Повертає масив, який містить усі елементи потоку.

**Example 1:**

```java
String lines = "I Love Java 8 Stream!";
String[] result = Arrays.stream(lines.split("\\s+"))
        .map(String::toUpperCase)
        .toArray(String[]::new);

for(String s :result){
        System.out.println(s);
}
```

**Output:**

```text
I
LOVE
JAVA
8
STREAM!
```

**Example 2 (примітивні масиви):**

```java
// IntStream -> int[]
int[] stream1 = IntStream.rangeClosed(1, 5).toArray();
System.out.println(Arrays.toString(stream1)); // [1, 2, 3, 4, 5]

// Stream<Integer> -> int[]
Stream<Integer> stream2 = Stream.of(1, 2, 3, 4, 5);
int[] result = stream2.mapToInt(x -> x).toArray();

int[] arr = IntStream.iterate(1, x -> x + 2)
        .limit(5)
        .toArray();
System.out.println(Arrays.toString(arr)); // [1, 3, 5, 7, 9]
```

---

### `min()` and `max()`

Пошук мінімального / максимального елемента залежно від компаратора. Повертають `Optional`.

**Example:**

```java
Stream<Integer> stream = Stream.of(1, 2, 3, 4, 5);
int minimum = stream.min((a, b) -> Integer.compare(a, b)).get();
System.out.println("Minimum: "+minimum); // 1

stream =Stream.of(1,2,3,4,5);

int maximum = stream.max(Integer::compare).get();
System.out.println("Maximum: "+maximum); // 5
```

---

### `findFirst()` & `findAny()`

Повертають `Optional`, який містить перший або будь-який елемент відповідно. При паралельному виконанні `findAny()` дійсно може повернути
будь-який елемент і зробить це швидше, ніж `findFirst()`.

**Example 1:**

```java
int anySeq = IntStream.range(4, 65536).findAny().getAsInt();           // 4
int firstSeq = IntStream.range(4, 65536).findFirst().getAsInt();       // 4
int anyParallel = IntStream.range(4, 65536).parallel().findAny().getAsInt();     // 32770 (наприклад)
int firstParallel = IntStream.range(4, 65536).parallel().findFirst().getAsInt(); // 4
```

**Example 2:**

```java
List<Integer> list = new ArrayList<>(Arrays.asList(1, 2, 3, 4, 5));
Optional<Integer> ans = list.stream().findFirst();
ans.ifPresent(value ->System.out.println("First Value: "+value)); // 1

Optional<Integer> ans2 = list.stream().findAny();
ans2.ifPresent(value ->System.out.println("Any Value: "+value));  // 1
```

---

### `allMatch()`

Повертає `true`, якщо **всі** елементи потоку задовольняють умову (`Predicate`). Якщо зустрічається елемент, для якого предикат повертає
`false`, оператор одразу припиняє перевірку і повертає `false`.

![allmatch_1 demo](assets/allmatch_1.gif)

**Example:**

```java
boolean result1 = Stream.of(1, 2, 3, 4, 5).allMatch(x -> x <= 7); // true
boolean result2 = Stream.of(1, 2, 3, 4, 5).allMatch(x -> x < 3);  // false
```

---

### `average()` *(тільки для примітивних потоків)*

Повертає `OptionalDouble` — середнє арифметичне всіх елементів, або порожній `OptionalDouble`, якщо потік пустий.

**Example:**

```java
double result = IntStream.range(2, 16)
        .average()
        .getAsDouble(); // 8.5
```

---

### `sum()` *(тільки для примітивних потоків)*

Повертає суму елементів примітивного потоку. Для `IntStream` — `int`, для `LongStream` — `long`, для `DoubleStream` — `double`.

**Example:**

```java
int result = IntStream.range(2, 16).sum();
System.out.println(result); // 119

double result2 = LongStream.range(2, 16).sum();
System.out.println(result2); // 119.0
```

---

### `summaryStatistics()` *(тільки для примітивних потоків)*

Дозволяє зібрати статистику про числову послідовність потоку: кількість елементів, їх суму, середнє арифметичне, мінімальний і максимальний
елементи.

**Example:**

```java
LongSummaryStatistics stats = LongStream.range(2, 16)
        .summaryStatistics();

System.out.format("  count: %d%n",stats.getCount());     // 14
System.out.format("    sum: %d%n",stats.getSum());       // 119
System.out.format("average: %.1f%n",stats.getAverage()); // 8,5
System.out.format("    min: %d%n",stats.getMin());       // 2
System.out.format("    max: %d%n",stats.getMax());       // 15
```

---

## Частина 5. Summary (підсумковий приклад зі слайда)

```java
Optional<Employee> op = Stream.of(
                new Employee("Borys", 47, 5300, 23),
                new Employee("Oleg", 54, 4200.5, 36),
                new Employee("Nazar", 19, 650.6, 1),
                new Employee("Anna", 25, 1800, 4),
                new Employee("Sofia", 33, 4000, 12))
        .filter(p -> p.getSalary() > 2000)
        .sorted(Comparator.comparingInt(Employee::getAge))
        .dropWhile(p -> p.getAge() < 30)
        .findFirst();

Employee res = op.get();
System.out.println(res);
```

**Output:**

```text
Employee(name=Sofia, age=33, salary=4000.0, workExperience=12)
```

---

## Частина 5. Ознайомлення з `Collectors`

`collect()` — це термінальна операція, яка збирає елементи потоку в конкретну структуру даних (`List`, `Set`, `Map`), рядок або агреговане
значення. Утилітний клас `Collectors` містить готові фабричні методи для найпоширеніших сценаріїв.

### `Collectors.toList()` та `Collectors.toSet()`

Збирають елементи потоку у список (`List`) або множину (`Set` — автоматично прибирає дублікати).

**Example:**

```java
List<String> list = Stream.of("Java", "Spring", "Java", "Stream")
        .collect(Collectors.toList());
System.out.println(list); // [Java, Spring, Java, Stream]

Set<String> set = Stream.of("Java", "Spring", "Java", "Stream")
        .collect(Collectors.toSet());
System.out.println(set); // [Java, Spring, Stream] (порядок не гарантується)
```

---
Collectors.joining()
Об'єднує елементи Stream<String> в один рядок. Можна вказати роздільник, префікс і суфікс.

```java
String result = Stream.of("Java", "Stream", "API")
        .collect(Collectors.joining(", ", "[", "]"));
System.out.println(result); // [Java, Stream, API]
```

---
Collectors.toMap()
Перетворює потік на Map<K, V>, де перший аргумент визначає ключ, а другий — значення.

```java
List<Employee> employees = List.of(
        new Employee("Borys", 47, 5300, 23),
        new Employee("Anna", 25, 1800, 4),
        new Employee("Sofia", 33, 4000, 12)
);

Map<String, Double> salariesByName = employees.stream()
        .collect(Collectors.toMap(
                Employee::getName,
                Employee::getSalary
        ));
System.out.println(salariesByName); // {Borys=5300.0, Anna=1800.0, Sofia=4000.0}
```

Важливо: якщо в потоці трапляться однакові ключі, toMap() кине IllegalStateException. Щоб цього уникнути, передають третій аргумент — функцію злиття (merge function), наприклад (existing, replacement) -> existing.

```java
List<Employee> employees = List.of(
        new Employee("Borys", 47, 5300, 23),
        new Employee("Anna", 25, 1800, 4),
        new Employee("Anna", 31, 2600, 7),
        new Employee("Sofia", 33, 4000, 12)
);

// 1. Без merge function — впаде з IllegalStateException: Duplicate key Anna
Map<String, Double> broken = employees.stream()
        .collect(Collectors.toMap(
                Employee::getName,
                Employee::getSalary
        ));

// 2. Залишаємо перше (вже наявне) значення: existing
Map<String, Double> keepFirst = employees.stream()
        .collect(Collectors.toMap(
                Employee::getName,
                Employee::getSalary,
                (existing, replacement) -> existing
        ));
// {Borys=5300.0, Anna=1800.0, Sofia=4000.0}

// 3. Перезаписуємо новим значенням: replacement
Map<String, Double> keepLast = employees.stream()
        .collect(Collectors.toMap(
                Employee::getName,
                Employee::getSalary,
                (existing, replacement) -> replacement
        ));
// {Borys=5300.0, Anna=2600.0, Sofia=4000.0}

// 4. Агрегуємо (наприклад, беремо більшу зарплату або сумуємо)
Map<String, Double> maxSalary = employees.stream()
        .collect(Collectors.toMap(
                Employee::getName,
                Employee::getSalary,
                Double::max
        ));
// {Borys=5300.0, Anna=2600.0, Sofia=4000.0}
```

---
Collectors.groupingBy()
Групує елементи потоку за певною ознакою у Map<K, List<T>>.

```java
Map<String, List<String>> byFirstLetter = Stream.of("Anna", "Borys", "Andrii", "Sofia")
        .collect(Collectors.groupingBy(name -> name.substring(0, 1)));
System.out.println(byFirstLetter); // {A=[Anna, Andrii], B=[Borys], S=[Sofia]}
```

Можна комбінувати з іншими колекторами (downstream collector), наприклад порахувати кількість елементів у кожній групі:
```java
Map<String, Long> countByFirstLetter = Stream.of("Anna", "Borys", "Andrii", "Sofia")
        .collect(Collectors.groupingBy(
                name -> name.substring(0, 1),
                Collectors.counting()
        ));
System.out.println(countByFirstLetter); // {A=2, B=1, S=1}
```
Collectors.partitioningBy()
Окремий випадок групування за булевою умовою (Predicate). Завжди повертає Map<Boolean, List<T>> із двома ключами: true і false.

```java
Map<Boolean, List<Integer>> partitioned = Stream.of(1, 2, 3, 4, 5, 6)
        .collect(Collectors.partitioningBy(n -> n % 2 == 0));
System.out.println(partitioned); // {false=[1, 3, 5], true=[2, 4, 6]}
```
---
Підсумкові колектори: counting(), summingInt(), averagingDouble()
Дозволяють отримати агреговані значення напряму через collect().

```java
long total = employees.stream().collect(Collectors.counting());
double avgSalary = employees.stream()
        .collect(Collectors.averagingDouble(Employee::getSalary));

System.out.println("Кількість: " + total);       // 3
System.out.println("Середня ЗП: " + avgSalary);  // 3700.0
```