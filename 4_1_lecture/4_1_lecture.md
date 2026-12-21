# Лекція 4/1: Анонімні класи, функціональні інтерфейси, лямбда-вирази та посилання на методи

---

## 1. Анонімні класи та анонімні об'єкти

### 1.1. Динамічний поліморфізм

Класичний спосіб передати поведінку (реалізацію інтерфейсу або абстрактного класу) в Java складається з 3 кроків:

1. Оголосити **інтерфейс** або **абстрактний клас**.
2. Створити **конкретний клас**, який його реалізує (`implements`) або розширює (`extends`).
3. Створити екземпляр цього класу і передати туди, де очікується базовий тип.

```java
//крок 1
interface Workable {

    void work();
}

//крок 2
//Tiler - плиточник
class Tiler implements Workable {

    @Override
    public void work() {
        System.out.println("I need a rubber hammer");
    }
}

//крок 3
public class Test {

    public static void main(String[] args) {
        Tiler john = new Tiler();
        doSomeJob(john);
    }

    public static void doSomeJob(Workable workable) {
        workable.work();
    }
}
```

**Анонімний клас** прибирає крок 2: дозволяє **оголосити клас і створити його екземпляр одночасно** безпосередньо в тому місці, де він
потрібен. Це доцільно, коли реалізація потрібна лише **один раз** (throw-away implementation).

```java
public class Test {

    public static void main(String[] args) {
        Workable tiler = new Workable() {
            @Override
            public void work() {
                System.out.println("I need a rubber hammer");
            }
        };
        doSomeJob(tiler);
    }

    public static void doSomeJob(Workable workable) {
        workable.work();
    }
}
```

### 1.2. Синтаксис анонімного класу

Оскільки визначення анонімного класу є **виразом (expression)**, після закриваючої фігурної дужки `}` обов'язково ставиться крапка з комою
`;`.

Вираз складається з:

1. Оператора `new`.
2. Імені **батьківського класу** (який розширюється) або **інтерфейсу** (який реалізується).
3. Круглих дужок `(...)`:
    * для класу — аргументи конструктора батьківського класу;
    * для інтерфейсу — порожні `()` (інтерфейс не має конструктора).
4. Тіла класу `{ ... }` з реалізацією/перевизначенням методів.

```java
// Розширення класу (абстрактного або звичайного)
new ParentClass(constructorArgs) {
    // реалізація/перевизначення методів
}

;

// Реалізація інтерфейсу
new

InterfaceName() {
    // реалізація методів
}

;
```

### 1.3. Анонімний об'єкт vs анонімний клас

* **Анонімний об'єкт** — об'єкт без посилання (імені). До нього можна звернутися лише один раз (для виклику одного методу):
  ```java
  new Worker().doSomeJob();
  Product product = new Worker().create();
  ```
* **Анонімний клас від абстрактного класу**:
  ```java
  public abstract class Worker {
      public abstract void doSomeJob();
  }

  Worker worker = new Worker() {
      @Override
      public void doSomeJob() {
          System.out.println("Inheritor of worker class");
      }
  };
  worker.doSomeJob();
  ```
* **Анонімний клас з кількома методами інтерфейсу**:
  ```java
  interface Workable {
      void doWork();
      void doAnotherWork();
  }

  Workable worker = new Workable() {
      @Override
      public void doWork() {
          System.out.println("do work");
      }

      @Override
      public void doAnotherWork() {
          System.out.println("do another work");
      }
  };
  worker.doWork();
  worker.doAnotherWork();
  ```
* **Анонімний клас + анонімний об'єкт** (виклик методу одразу після створення):
  ```java
  new Workable() {
      @Override
      public void doSomeJob() {
          System.out.println("do some job");
      }
  }.doSomeJob();
  ```

### 1.4. Практичний приклад: сортування `List<Person>` через `Comparator`

```java
List<Person> people = new ArrayList<>(List.of(
        new Person(30, "John", "Doe"),
        new Person(25, "Jane", "Doe"),
        new Person(42, "Adam", "Smith"),
        new Person(87, "Barbara", "Jacobson"),
        new Person(13, "Brittany", "Clarkson")
));

people.

sort(new Comparator<>() {
    @Override
    public int compare (Person o1, Person o2){
        return Integer.compare(o1.getAge(), o2.getAge());
    }
});
```

* **Плюс:** не збільшується класовий простір окремим класом для одноразового порівняння.
* **Мінус:** такий компаратор не можна перевикористати в іншому місці.

---

## 2. Функціональні інтерфейси (SAM - Single Abstract Method)

### 2.1. Визначення

**Функціональний інтерфейс** (також *SAM — Single Abstract Method Interface*) — це інтерфейс, який містить **рівно один абстрактний метод**.

Він **може** додатково містити:

* будь-яку кількість `default` методів;
* будь-яку кількість `static` методів;
* будь-яку кількість `private` методів;
* константи (`public static final`);
* оголошення методів класу `Object` (наприклад, `boolean equals(Object obj);`, `String toString();`).

Приклад стандартного функціонального інтерфейсу `Comparator<T>`:

```java

@FunctionalInterface
public interface Comparator<T> {

    int compare(T o1, T o2); // єдиний абстрактний метод

    boolean equals(Object obj); // метод Object — не рахується

    default Comparator<T> reversed() { ...}

    public static <T extends Comparable<? super T>> Comparator<T> naturalOrder() { ...}
}
```

Інтерфейс із **0** або **2+** абстрактними методами не є функціональним.

# `Comparator<T>` принципи роботи, методи, зстосування

`Comparator<T>` — функціональний інтерфейс у пакеті `java.util`, який задає зовнішнє правило порівняння двох об'єктів.

---

## 1. Контракт методу `compare`

Інтерфейс має один абстрактний метод:

```java
int compare(T o1, T o2);
```

Алгоритм сортування
(`List.sort`, `Collections.sort`, `TreeSet`, `PriorityQueue`) передає два елементи у `compare` і перевіряє лише **знак** результату:

* **`< 0` (від'ємне)** — `o1` йде **перед** `o2` (`o1 < o2`)
* **`0`** — об'єкти вважаються **рівними** для сортування
* **`> 0` (додатне)** — `o1` йде **після** `o2` (`o1 > o2`)

### Чому не можна писати `o1.age - o2.age`

Через переповнення `int` (*Integer Overflow*). Якщо `o1 = -2_000_000_000` і `o2 = 2_000_000_000`, віднімання дасть додатне число замість
від'ємного, і сортування зламається.

Використовуйте безпечні методи:

* `Integer.compare(a, b)`
* `Double.compare(a, b)`
* `Long.compare(a, b)`
* `String.compareTo(...)` / `String.compareToIgnoreCase(...)`

---

## 2. `Comparable` vs `Comparator`

| Критерій                    | `Comparable<T>`                                                             | `Comparator<T>`                                                         |
|:----------------------------|:----------------------------------------------------------------------------|:------------------------------------------------------------------------|
| Метод                       | `int compareTo(T other)`                                                    | `int compare(T o1, T o2)`                                               |
| Де реалізується             | Всередині самого класу                                                      | В окремому класі або лямбда-виразі                                      |
| Кількість правил сортування | Лише **одне** (*natural ordering*)                                          | **Скільки завгодно** (за ціною, датою, іменем тощо)                     |
| Коли використовувати        | Якщо клас має очевидний основний порядок (`String`, `Integer`, `LocalDate`) | Коли потрібні різні варіанти сортування або немає доступу до коду класу |

---

## 3. Вбудовані методи (Java 8+)

Статичні та `default`-методи інтерфейсу дозволяють будувати правила сортування без громіздких анонімних класів:

```java
// Сортування за числовим полем (без boxing)
list.sort(Comparator.comparingInt(Person::getAge));

// Зворотний порядок
        list.

sort(Comparator.comparingInt(Person::getAge).

reversed());

// Ланцюжок правил (багаторівневе сортування)
        list.

sort(
        Comparator.comparing(Person::getLastName)
              .

thenComparing(Person::getName)
              .

thenComparingInt(Person::getAge)
);

// Безпечна обробка null (уникнення NullPointerException)
        list.

sort(Comparator.comparing(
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
        "price_asc", Comparator.comparing(Product::getPrice),
        "price_desc", Comparator.comparing(Product::getPrice).reversed(),
        "rating", Comparator.comparingDouble(Product::getRating).reversed()
);
products.

sort(sorters.getOrDefault(sortParam, sorters.get("price_asc")));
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

> **Важливо:** `TreeSet` та `TreeMap` визначають **унікальність** елемента через `compare() == 0`, а не через `equals()`. Якщо передати
`Comparator.comparingInt(Person::getAge)`, то двох різних людей з однаковим віком `TreeSet` вважатиме дублікатами і другого не додасть.

---

## 5. Типові помилки

1. **Порушення транзитивності / симетрії:** `compare(a, b)` має бути протилежним за знаком до `compare(b, a)`. Якщо умова написана
   некоректно (наприклад, відсутня гілка `return 0`), TimSort викине
   `IllegalArgumentException: Comparison method violates its general contract!`.
2. **Плутанина з `reversed()` у ланцюгу викликів:**
   ```java
   // НЕПРАВИЛЬНО: reversed() розверне ВЕСЬ попередній ланцюжок (і lastName, і age)
   Comparator.comparing(Person::getLastName)
             .thenComparingInt(Person::getAge)
             .reversed();

   // ПРАВИЛЬНО: передавати Comparator.reverseOrder() для конкретного поля
   Comparator.comparing(Person::getLastName)
             .thenComparing(Person::getAge, Comparator.reverseOrder());
   ```
3. **Забутий `null`:** якщо поле може містити `null`, `Comparator.comparing(Person::getName)` впаде з `NullPointerException`. Використовуйте
   `Comparator.nullsFirst(...)` або `Comparator.nullsLast(...)`.

### 2.2. Анотація `@FunctionalInterface`

* Це інструкція компілятору перевірити, що в інтерфейсі рівно один абстрактний метод.
* Захищає від випадкового додавання другого абстрактного методу в майбутньому.
* Чітко документує намір для інших розробників.

```java

@FunctionalInterface
public interface Sumable<T extends Number> {

    T sum(T t1, T t2);
    // T dif(T t1, T t2); // Помилка компіляції: Sumable<T> is not a functional interface
}
```

### 2.3. Узагальнені функціональні інтерфейси (Generic)

```java

@FunctionalInterface
interface Adder<T> {

    T add(T t1, T t2);
}

static <T> T sumOfTwo(T t1, T t2, Adder<T> adder) {
    return adder.add(t1, t2);
}

int num = sumOfTwo(1, 2, (a, b) -> a + b); // 3
String str = sumOfTwo("hello ", "world", (a, b) -> a.concat(b)); // "hello world"
```

### 2.4. Стандартні функціональні інтерфейси (`java.util.function`)

| Інтерфейс                    | Абстрактний метод     | Опис                                         |
|:-----------------------------|:----------------------|:---------------------------------------------|
| `UnaryOperator<T>`           | `T apply(T t)`        | Виконує операцію над `T`, повертає `T`       |
| `BinaryOperator<T>`          | `T apply(T t1, T t2)` | Виконує операцію над двома `T`, повертає `T` |
| `Consumer<T>`(cпоживач)      | `void accept(T t)`    | Приймає `T`, нічого не повертає              |
| `Supplier<T>` (постачальник) | `T get()`             | Нічого не приймає, повертає `T`              |
| `Function<T, R>`             | `R apply(T t)`        | Приймає `T`, повертає `R`                    |
| `Predicate<T>`               | `boolean test(T t)`   | Перевіряє умову для `T`                      |

### 2.5. Чотири способи передати реалізацію функціонального інтерфейсу

Розглянемо метод `removeIf(Predicate<? super E> filter)` інтерфейсу `Collection`.

1. **PredicateImpl клас**, що реалізує `Predicate<Person>`:
   ```java
   class PredicateImpl implements Predicate<Person> {
       @Override
       public boolean test(Person person) {
           return person.getName().startsWith("B");
       }
   }
   people.removeIf(new PredicateImpl());
   ```
2. **Анонімний клас**:
   ```java
   people.removeIf(new Predicate<Person>() {
       @Override
       public boolean test(Person person) {
           return person.getName().startsWith("B");
       }
   });
   ```
3. **Посилання на метод** (з сумісною сигнатурою `Person -> boolean`):
   ```java
   people.removeIf(Test::checkIfStartWithB);

   static boolean checkIfStartWithB(Person person) {
       return person.getName().startsWith("B");
   }
   ```
4. **Лямбда-вираз**:
   ```java
   people.removeIf(person -> person.getName().startsWith("B"));
   ```

> Ці 4 способи універсальні й працюють для **усіх** функціональних інтерфейсів у Java.

---

## 3. Лямбда-вирази

### 3.1. Призначення та синтаксис

**Лямбда-вираз** — це лаконічний inline-запис реалізації єдиного абстрактного методу функціонального інтерфейсу. Дозволяє передавати **код (
поведінку) як аргумент методу** або як дані.

```java
(parameters)->

expression
        (parameters) ->{statements; }
```

Складається з трьох частин:

1. **Argument List** — список параметрів `(int x, int y)`
2. **Arrow Token** — стрілка `->`
3. **Body** — тіло виразу `x + y` або блок `{ ... }`

### 3.2. Як перетворити звичайний метод на лямбда-вираз

1. Видалити назву методу.
2. Видалити тип значення, що повертається.
3. Видалити всі модифікатори (`public`, `static` тощо).
4. Додати `->` між списком параметрів та тілом методу.

```java
// Було:
public static void sayHello() {
    System.out.println("hello!");
}

// Стало:
()->{
        System.out.

println("hello!");
}
```

### 3.3. Правила синтаксису та спрощення запису

* Параметрів може бути 0 або більше. Якщо **0 параметрів** — порожні дужки `()` обов'язкові.
* Якщо параметр **1** і тип не вказано — дужки можна опустити: `s -> s.length()`.
* **Типи параметрів** можна опускати — компілятор виведе їх автоматично (*Type Inference*).
* Якщо в тілі **одна інструкція** — фігурні дужки `{}` можна опустити.
* Якщо тіло **в блоці `{}`** і метод має повертати значення — слово `return` **обов'язкове**.
* Якщо тіло **без `{}`** (один вираз) — `return` **не пишеться**.

```java
// Анонімний клас
Comparator<Person> c0 = new Comparator<Person>() {
            @Override
            public int compare(Person o1, Person o2) {
                return Integer.compare(o1.getAge(), o2.getAge());
            }
        };

// Лямбда (повний запис)
Comparator<Person> c1 = (Person o1, Person o2) -> {
    return Integer.compare(o1.getAge(), o2.getAge());
};

// Лямбда (скорочений запис)
Comparator<Person> c2 = (o1, o2) -> Integer.compare(o1.getAge(), o2.getAge());
```

### 3.4. Типові сценарії використання

| Use case                  | Приклад лямбди                                                     |
|:--------------------------|:-------------------------------------------------------------------|
| Boolean expression        | `(List<String> list) -> list.isEmpty()`                            |
| Створення об'єкта         | `() -> new Apple(10)`                                              |
| Споживання (Consumer)     | `(Apple a) -> { System.out.println(a.getWeight()); }`              |
| Витягнення значення       | `(String s) -> s.length()`                                         |
| Комбінування двох значень | `(int a, int b) -> a * b`                                          |
| Порівняння двох об'єктів  | `(Apple a1, Apple a2) -> a1.getWeight().compareTo(a2.getWeight())` |

### 3.5. Область видимості та змінні оточення

* Лямбда-вираз може використовувати локальні змінні зовнішнього методу лише за умови, що вони **`final`** або **`effectively final`**.
* **`Effectively final`** у Java — це локальна змінна або параметр методу, які не мають явного модифікатора final, але після ініціалізації ні разу
  не переприсвоюються.
  ```java
  int bar = 1;
  Consumer<Integer> consumer = x -> System.out.println(bar + x);
  consumer.accept(5); // 6
  ```
* Лямбда-вираз **не створює окремої області видимості** (на відміну від анонімного класу). **Перекриття (shadowing)** змінних оточення
  заборонене:
  ```java
  int bar = 1;
  Consumer<Integer> consumer = x -> {
      // int bar = 2; // Помилка: Variable 'bar' is already defined in the scope
      System.out.println(bar + x);
  };
  ```

### 3.6. Виключення (Exceptions) у лямбдах

* **Unchecked** (`RuntimeException`) можна генерувати в тілі лямбди без змін в інтерфейсі.
* **Checked** (`Exception`) — у сигнатурі абстрактного методу функціонального інтерфейсу **обов'язково** має бути сумісне `throws`.

```java

@FunctionalInterface
public interface Some<T> {

    T doSome(T t) throws Exception;
}

Some<String> some = s -> {
    if (s.length() == 1) {
        throw new Exception();
    }
    return s;
};
```

### 3.7. Передача поведінки в метод (Passing Behavior)

```java

@FunctionalInterface
interface Calculable<T> {

    T calculate(T t1, T t2);
}

class Calculator<T> {

    T operation(T t1, T t2, Calculable<T> c) {
        return c.calculate(t1, t2);
    }
}

Calculator<Integer> calculator = new Calculator<>();
System.out.println(calculator.operation(3, 3,(x, y) ->x +y)); // 6
System.out.println(calculator.operation(3, 3,(x, y) ->x -y)); // 0
System.out.println(calculator.operation(3, 3,(x, y) ->x *y)); // 9
System.out.println(calculator.operation(3, 3,(x, y) ->x /y)); // 1
```

---

## 4. Посилання на методи та конструктори (Method References)

**Method Reference** (`::`) — скорочена форма запису лямбда-виразу, коли все, що робить лямбда, це викликає існуючий метод із тими самими
параметрами.

### 4.1. Чотири види посилань

| Вид                                        | Лямбда-вираз                        | Method Reference      |
|:-------------------------------------------|:------------------------------------|:----------------------|
| **A.** Статичний метод                     | `(String s) -> Integer.parseInt(s)` | `Integer::parseInt`   |
| **B.** Метод екземпляра існуючого об'єкта  | `() -> john.getName()`              | `john::getName`       |
| **C.** Метод екземпляра довільного об'єкта | `(String s) -> s.toLowerCase()`     | `String::toLowerCase` |
| **D.** Посилання на конструктор            | `() -> new Person()`                | `Person::new`         |

```java
// A. Статичний метод
Function<String, Integer> f1 = Integer::parseInt;
System.out.println(f1.apply("12"));

// B. Метод існуючого об'єкта
Person john = new Person(30, "John", "Doe");
Supplier<String> s1 = john::getName;
System.out.println(s1.get());

// C. Метод довільного об'єкта
Function<String, String> f2 = String::toLowerCase;
System.out.println(f2.apply("JAVA"));

// D. Конструктор (без параметрів)
Supplier<Person> s2 = Person::new;
Person p = s2.get();
```

### 4.2. Приклади зі списками та сортуванням

```java
Collections.sort(people, ComparisonProvider::compareByAge);
Collections.sort(people, (x, y) ->Integer.compare(x.getAge(),y.getAge()));
people.sort(Comparator.comparingInt(Person::getAge));
people.sort(Test::comparator);
```

---

## 5. Питання та розбір відповідей

### Питання 1: Вибір перевантаженого методу

```java
public interface Runnable {

    void run();
}

public interface Callable<V> {

    V call();
}

void invoke(Runnable r) {
    r.run();
}

<T> T invoke(Callable<T> c) {
    return c.call();
}

String s = invoke(() -> "done");
```

**Відповідь:** `invoke(Callable<T>)`. Лямбда `() -> "done"` повертає значення (`String`), а `Runnable.run()` має тип повернення `void`.

### Питання 2: Які інтерфейси є функціональними?

```java
public interface Adder {

    int add(int a, int b);
}

public interface SmartAdder extends Adder {

    int add(double a, double b);
}

public interface Nothing {

}
```

**Відповідь:** лише `Adder`. `SmartAdder` має 2 абстрактні методи, `Nothing` — 0.

### Питання 3: Які лямбда-вирази невалідні?

1. `() -> {};` — **валідна**.
2. `() -> "Raoul";` — **валідна**.
3. `() -> { return "Mario"; };` — **валідна**.
4. `(Integer i) -> return "Alan" + i;` — **невалідна** (`return` потребує `{}`).
5. `(String s) -> { "Iron Man"; };` — **невалідна** (потрібно або прибрати `{}`, або додати `return`).

---

## 6. Підсумки та Q&A

* Анонімні класи зручні для одноразових реалізацій, але громіздкі.
* Функціональний інтерфейс (SAM) має рівно 1 абстрактний метод — це база для лямбд.
* Лямбди дозволяють передавати поведінку компактно.
* Method References (`::`) ще більше спрощують виклики існуючих методів.