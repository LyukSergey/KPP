# Практичне заняття № 5/3: Організація міжпотокової взаємодії (6 балів)

> **Змістовий модуль № 5.** Багатопотокове програмування в Java.
>
> **Навчальні питання:**
> 1. Реалізація Producer/Consumer Pattern.
> 2. Застосування високорівневих механізмів міжпотокової взаємодії.

Проєкт на **Java 21**. Кожне завдання рекомендується розмістити в окремому пакеті
(`task1`, `task2`, `task3`) та запускати власним класом із методом `main`.

---

## Task 1: Producer/Consumer — сервер друку (2 бали)

### Умова

Реалізувати патерн **Producer/Consumer** за наступним сценарієм:

- **Користувачі (Producers)** додають завдання до черги на друк — кожен користувач
  працює в **окремому потоці**. Кількість завдань у кожного користувача —
  **випадкове число N у діапазоні `2 < N < 6`** (тобто 3, 4 або 5).
- **Принтери (Consumers)** також працюють в **окремих потоках**: беруть завдання
  з черги, «друкують» його та повідомляють користувача про виконане завдання.
- Клас **`PrintServer`** агрегує завдання на друк від усіх користувачів, але
  **одночасно в черзі може перебувати не більше 10 завдань** (обмежений буфер).

> ⚠️ **Головне обмеження:** при реалізації координації потоків використовувати
> **лише** методи `wait()`, `notify()` / `notifyAll()`.
> **Заборонено** `BlockingQueue`, `Semaphore`, `Lock` та інші високорівневі примітиви
> з `java.util.concurrent` — у цьому завданні їх треба відтворити «руками».

### Вимоги до реалізації

1. **Клас `PrintJob`** — модель завдання на друк.
   - **Опис:** містить назву документа (`documentName`) та ім'я власника/користувача
     (`owner`), який створив завдання.
   - **Підказка:** зручно зробити `record` або звичайний клас з полями та `toString()`.

2. **Клас `PrintServer` — спільний обмежений буфер.**
   - **`void submit(PrintJob job)`** (викликають користувачі):
     - **Опис:** додає завдання в чергу. Якщо в черзі вже **10** завдань — потік має
       **чекати** (`wait()`), доки звільниться місце.
     - **Підказка:** цикл `while (queue.size() == CAPACITY) wait();`, далі `queue.add(job)`
       і `notifyAll()`. Весь блок — усередині `synchronized`.
   - **`PrintJob take()`** (викликають принтери):
     - **Опис:** забирає завдання з черги. Якщо черга **порожня** — потік **чекає**
       (`wait()`), доки з'явиться завдання.
     - **Підказка:** цикл `while (queue.isEmpty()) wait();`, далі `queue.poll()`
       і `notifyAll()`.
   - **Підказка щодо завершення:** передбачте спосіб коректно зупинити принтери, коли
     всі користувачі додали свої завдання і черга спорожніла (наприклад, лічильник
     ще не доданих завдань або «отруєна пігулка» — спеціальне завдання-маркер кінця).

3. **Клас `User implements Runnable` (Producer).**
   - **Опис:** генерує випадкову кількість завдань `N` (`2 < N < 6`) і по черзі
     викликає `server.submit(...)`.
   - **Підказка:** `int n = 3 + ThreadLocalRandom.current().nextInt(3); // 3..5`.

4. **Клас `Printer implements Runnable` (Consumer).**
   - **Опис:** у циклі бере завдання через `server.take()`, імітує друк
     (`Thread.sleep(...)`) і друкує повідомлення на кшталт
     `"Printer-1 виконав '<документ>' користувача <owner>"`.

5. **Клас `Main`** — створює `PrintServer`, запускає кількох користувачів і принтерів,
   дочікується завершення через `join()`.

### Чому саме `while`, а не `if` навколо `wait()`

`wait()` може завершитися через *spurious wakeup* (хибне пробудження), а `notifyAll()`
будить **усі** потоки одразу. Тому після пробудження умову треба **перевірити повторно**
— інакше принтер може викликати `poll()` на порожній черзі. Завжди `while (умова) wait();`.

### Заготовка: `PrintJob.java`

```java
package task1;

public record PrintJob(String documentName, String owner) {
    @Override
    public String toString() {
        return "'" + documentName + "' (" + owner + ")";
    }
}
```

### Заготовка: `PrintServer.java`

```java
package task1;

import java.util.LinkedList;
import java.util.Queue;

/**
 * Спільний обмежений буфер. Координація ТІЛЬКИ через wait()/notifyAll().
 */
public class PrintServer {

    private static final int CAPACITY = 10;
    private final Queue<PrintJob> queue = new LinkedList<>();

    // Викликають користувачі (Producer).
    public synchronized void submit(PrintJob job) throws InterruptedException {
        // TODO: поки queue.size() == CAPACITY — wait();
        // TODO: додати job у queue
        // TODO: notifyAll();
    }

    // Викликають принтери (Consumer).
    public synchronized PrintJob take() throws InterruptedException {
        // TODO: поки queue.isEmpty() — wait();
        // TODO: забрати job з queue (poll)
        // TODO: notifyAll();
        // TODO: повернути job
        return null;
    }

    public synchronized int size() {
        return queue.size();
    }
}
```

### Заготовка: `User.java`

```java
package task1;

import java.util.concurrent.ThreadLocalRandom;

public class User implements Runnable {

    private final String name;
    private final PrintServer server;

    public User(String name, PrintServer server) {
        this.name = name;
        this.server = server;
    }

    @Override
    public void run() {
        int n = 3 + ThreadLocalRandom.current().nextInt(3); // 3..5 (2 < N < 6)
        // TODO: у циклі від 1 до n створити PrintJob і викликати server.submit(...)
        // TODO: обробити InterruptedException
    }
}
```

### Заготовка: `Printer.java`

```java
package task1;

public class Printer implements Runnable {

    private final String name;
    private final PrintServer server;

    public Printer(String name, PrintServer server) {
        this.name = name;
        this.server = server;
    }

    @Override
    public void run() {
        // TODO: у циклі брати завдання через server.take(), "друкувати" (Thread.sleep)
        //       і виводити повідомлення про виконання завдання.
        // TODO: передбачити коректне завершення потоку.
    }
}
```

### Заготовка: `Main.java`

```java
package task1;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        PrintServer server = new PrintServer();

        // TODO: створити й запустити кілька User-потоків (Producers)
        // TODO: створити й запустити кілька Printer-потоків (Consumers)
        // TODO: дочекатися завершення користувачів через join()
        // TODO: коректно зупинити принтери
    }
}
```

### Очікуваний результат (приклад, порядок може відрізнятися)

```text
Користувач Alice додав у чергу '1' (Alice)
Користувач Bob додав у чергу '1' (Bob)
Printer-1 виконав '1' (Alice)
Користувач Alice додав у чергу '2' (Alice)
Printer-2 виконав '1' (Bob)
...
Усі завдання надруковано.
```

---

## Task 2: Власний thread-safe стек (2 бали)

### Умова

Реалізуйте **власний thread-safe клас-стек** із відповідними методами.
Продемонструйте його роботу з **трьома потоками**:

- **1 потік (`adder`)**, який додає до стеку:
  - **10 чисел** — *парний* варіант;
  - **10 символів** (`A`, `B`, `C`, …) — *непарний* варіант;
- **2 потоки (`extractor-1`, `extractor-2`)**, які **синхронізовано** читають елементи
  **з видаленням** — **по 5 елементів кожен**.

> **Ємність стеку = 4.** Тобто стек обмежений: якщо він заповнений (4 елементи),
> `adder` має чекати, доки екстрактори щось заберуть; якщо порожній — екстрактори
> чекають, доки `adder` щось додасть.

### Вимоги до реалізації

1. **Клас `BoundedStack<T>` — потокобезпечний стек обмеженої ємності.**
   - **`void push(T item)`**:
     - **Опис:** кладе елемент на вершину. Якщо стек повний (`size == capacity`) —
       потік чекає.
     - **Підказка:** `while (size == capacity) wait();` → додати → `notifyAll()`.
   - **`T pop()`**:
     - **Опис:** знімає й повертає елемент з вершини (LIFO). Якщо стек порожній — чекає.
     - **Підказка:** `while (isEmpty()) wait();` → зняти з вершини → `notifyAll()`.
   - **Підказка щодо структури:** всередині можна використати `java.util.Deque` /
     масив + індекс вершини. Усі методи — `synchronized`.

2. **Потік `adder`.**
   - **Опис:** у циклі `push`-ить 10 елементів (числа для парного варіанта / символи
     для непарного), друкуючи, наприклад:
     `"A was added to the stack by adder"`.

3. **Потоки `extractor-1` та `extractor-2`.**
   - **Опис:** кожен робить **5** викликів `pop()` і друкує:
     `"A was extracted from the stack by extractor-2"`.

4. **Клас `Main`** — створює стек ємності 4, запускає `adder` та два екстрактори,
   викликає `join()`.

### LIFO — важливий нюанс

Стек працює за принципом **LIFO** (Last In, First Out): `pop()` повертає останній
доданий елемент. Через обмежену ємність і паралельні екстрактори фактичний порядок
виводу буде **чергуватися** між додаванням і вилученням (див. очікуваний результат).

### Заготовка: `BoundedStack.java`

```java
package task2;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Потокобезпечний стек обмеженої ємності.
 * Координація через wait()/notifyAll().
 */
public class BoundedStack<T> {

    private final Deque<T> stack = new ArrayDeque<>();
    private final int capacity;

    public BoundedStack(int capacity) {
        this.capacity = capacity;
    }

    public synchronized void push(T item) throws InterruptedException {
        // TODO: поки stack.size() == capacity — wait();
        // TODO: покласти item на вершину (push)
        // TODO: notifyAll();
    }

    public synchronized T pop() throws InterruptedException {
        // TODO: поки stack.isEmpty() — wait();
        // TODO: зняти елемент з вершини (pop)
        // TODO: notifyAll();
        // TODO: повернути елемент
        return null;
    }
}
```

### Заготовка: `Main.java`

```java
package task2;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        BoundedStack<Character> stack = new BoundedStack<>(4); // ємність = 4

        Thread adder = new Thread(() -> {
            // TODO: додати 10 елементів (символи A..J для непарного варіанта
            //       або 10 чисел для парного), друкуючи "<x> was added ... by adder"
        }, "adder");

        Runnable extractTask = () -> {
            // TODO: 5 разів викликати stack.pop() і друкувати
            //       "<x> was extracted from the stack by " + Thread.currentThread().getName()
        };

        Thread extractor1 = new Thread(extractTask, "extractor-1");
        Thread extractor2 = new Thread(extractTask, "extractor-2");

        // TODO: запустити потоки та дочекатися їх через join()
    }
}
```

### Очікуваний результат (приклад, може відрізнятися)

```text
A was added to the stack by adder
B was added to the stack by adder
C was added to the stack by adder
D was added to the stack by adder
E was added to the stack by adder
F was added to the stack by adder
A was extracted from the stack by extractor-2
F was extracted from the stack by extractor-2
G was added to the stack by adder
H was added to the stack by adder
C was extracted from the stack by extractor-1
G was extracted from the stack by extractor-2
H was extracted from the stack by extractor-1
E was extracted from the stack by extractor-1
D was extracted from the stack by extractor-1
B was extracted from the stack by extractor-1
I was added to the stack by adder
J was added to the stack by adder
I was extracted from the stack by extractor-2
J was extracted from the stack by extractor-2
```

---

## Task 3: Демонстрація всіх станів потоку (2 бали)

### Умова

Продемонструвати **всі можливі стани потоку**, визначені в енумі **`Thread.State`**,
шляхом реалізації відповідних сценаріїв взаємодії між потоками та організації доступу
до спільних ресурсів.

Для кожного стану потрібно побудувати сценарій, у якому інший («спостерігач») потік
викликає `thread.getState()` саме в той момент, коли цільовий потік перебуває у
відповідному стані, і вивести результат у консоль.

### Шість станів `Thread.State` та як їх відтворити

| Стан | Як потрапити в цей стан (сценарій) |
| :--- | :--- |
| **`NEW`** | Створити `Thread`, але **не викликати** `start()`. Одразу `getState()`. |
| **`RUNNABLE`** | Потік виконує «гарячий» цикл (напр. порожній `while (true)` або обчислення). |
| **`BLOCKED`** | Потік намагається увійти в `synchronized`-блок, монітор якого вже утримує інший потік. |
| **`WAITING`** | Потік викликав `wait()` (без таймауту) або `join()` без таймауту. |
| **`TIMED_WAITING`** | Потік у `Thread.sleep(ms)`, `wait(ms)` або `join(ms)`. |
| **`TERMINATED`** | Потік завершив `run()`. Викликати `getState()` після `join()`. |

### Вимоги до реалізації

1. **Клас `ThreadStatesDemo`** з методом `main`, що по черзі демонструє всі 6 станів.
2. Для станів, що потребують «ловити момент» (`RUNNABLE`, `BLOCKED`, `WAITING`,
   `TIMED_WAITING`), головний потік робить коротку паузу (`Thread.sleep`), щоб цільовий
   потік гарантовано дійшов до потрібного стану, а потім друкує `getState()`.
3. Кожен вивід супроводжувати підписом, який стан демонструється.

### Підказки

- **`BLOCKED`:** потрібні **два** потоки та **один** спільний `synchronized`-монітор.
  Перший потік заходить у `synchronized(lock)` і надовго засинає всередині; другий
  намагається зайти в той самий `synchronized(lock)` — і зависає в `BLOCKED`.
- **`WAITING`:** потік усередині `synchronized(lock)` викликає `lock.wait()` — він
  відпускає монітор і переходить у `WAITING`.
- **Різниця `WAITING` / `TIMED_WAITING`:** `wait()` / `join()` без аргументу → `WAITING`;
  ті самі методи з таймаутом (або `sleep(ms)`) → `TIMED_WAITING`.
- Пам'ятайте: `sleep()` **не звільняє** монітор, а `wait()` — звільняє.

### Заготовка: `ThreadStatesDemo.java`

```java
package task3;

public class ThreadStatesDemo {

    public static void main(String[] args) throws InterruptedException {
        demoNew();
        demoTerminated();
        demoTimedWaiting();
        demoWaiting();
        demoBlocked();
        demoRunnable();
    }

    // 1. NEW — створений, але не запущений.
    private static void demoNew() {
        Thread t = new Thread(() -> {});
        // TODO: вивести t.getState() -> очікуємо NEW
    }

    // 2. TERMINATED — після завершення run() і join().
    private static void demoTerminated() throws InterruptedException {
        Thread t = new Thread(() -> {});
        // TODO: t.start(); t.join(); вивести t.getState() -> TERMINATED
    }

    // 3. TIMED_WAITING — потік у Thread.sleep(...).
    private static void demoTimedWaiting() throws InterruptedException {
        Thread t = new Thread(() -> {
            // TODO: Thread.sleep(500)
        });
        // TODO: t.start(); коротка пауза; вивести t.getState() -> TIMED_WAITING
    }

    // 4. WAITING — потік у lock.wait() без таймауту.
    private static void demoWaiting() throws InterruptedException {
        final Object lock = new Object();
        Thread t = new Thread(() -> {
            // TODO: synchronized(lock) { lock.wait(); }
        });
        // TODO: t.start(); коротка пауза; вивести t.getState() -> WAITING
    }

    // 5. BLOCKED — другий потік не може увійти в зайнятий монітор.
    private static void demoBlocked() throws InterruptedException {
        final Object lock = new Object();
        Thread holder = new Thread(() -> {
            // TODO: synchronized(lock) { Thread.sleep(500); } — тримає монітор
        });
        Thread blocked = new Thread(() -> {
            // TODO: synchronized(lock) { } — спробує зайти й зависне
        });
        // TODO: запустити holder, дати йому захопити монітор,
        //       запустити blocked, пауза, вивести blocked.getState() -> BLOCKED
    }

    // 6. RUNNABLE — потік активно виконує роботу.
    private static void demoRunnable() throws InterruptedException {
        Thread t = new Thread(() -> {
            // TODO: "гаряча" робота, напр. while(true){} або довгий підрахунок
        });
        // TODO: t.start(); коротка пауза; вивести t.getState() -> RUNNABLE
        // TODO: коректно зупинити потік (interrupt / прапорець), щоб програма завершилась
    }
}
```

### Очікуваний результат (приклад)

```text
NEW:           NEW
TERMINATED:    TERMINATED
TIMED_WAITING: TIMED_WAITING
WAITING:       WAITING
BLOCKED:       BLOCKED
RUNNABLE:      RUNNABLE
```

---

## Критерії оцінювання

| Завдання | Бали | Ключова умова зарахування |
| :--- | :--- | :--- |
| **Task 1** | 2 | Коректний Producer/Consumer з буфером ≤10, N у `2<N<6`, координація **лише** `wait()`/`notify()`/`notifyAll()`. |
| **Task 2** | 2 | Потокобезпечний стек ємності 4, 1 adder (10 елем.) + 2 extractor-и (по 5), без втрати/дублювання елементів. |
| **Task 3** | 2 | Продемонстровано **всі 6** станів `Thread.State` із коректним виводом. |
| **Разом** | **6** | |

### Загальні вимоги

- Правильне захоплення/звільнення моніторів; **жодних** порожніх `catch (InterruptedException)`.
- Умови очікування перевіряти в циклі `while`, а не `if`.
- Програма має **коректно завершуватися** (усі потоки зупинені, `join()` виконано).
- Варіант (парний/непарний) — за номером у журналі (впливає на Task 2: числа vs символи).
