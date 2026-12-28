# Багатопотоковість в Java
---

## 1. Процеси, потоки, ядра процесора та типи навантаження

### Що таке процес?
**Процес (Process)** — це окрема запущена програма: браузер, IntelliJ IDEA або ваш `.jar`. Процес — **ізоляція**. 
ОС дає кожному процесу власну область пам'яті, і один процес *не бачить* пам'ять іншого. 
Тому якщо впаде браузер, IntelliJ продовжить працювати.

### Що таке потік?
**Потік (Thread)** — це найменша одиниця виконання коду *всередині* процесу.

> **Аналогія.** Процес — це група студентів (будівля з обладнанням). Потоки — це студенти в групі. Усі студенти користуються спільним обладнанням (принтер, кухня — це **Heap/Купа**), але кожен має власний робочий стіл із ноутбуком (**Stack/Стек** — локальні змінні та виклики методів).

* Потоки **ділять Heap** → можуть передавати одне одному об'єкти. Це зручно, але саме звідси беруться всі проблеми синхронізації даних між потоками.
* Кожен потік має **власний Stack** і **Program Counter** (лічильник: яку інструкцію виконувати наступною). Тому локальні змінні — завжди безпечні.
* Потік може мати приватну пам'ять — **Thread-Local Storage (TLS)**.

### Чому не можна виконувати все одразу: перемикання контексту
В один момент часу **одне фізичне ядро CPU виконує лише один потік**. Якщо потоків більше, ніж ядер, планувальник ОС (OS Scheduler) дає кожному крихітний «квант часу», а потім перемикається на наступний — так швидко, що нам *здається*, ніби все працює одночасно.

Щоб поставити потік на паузу й пізніше повернутись до нього з того ж місця, ОС зберігає його стан у структуру 
**Process Control Block (PCB)**:
* **PID** — унікальний номер;
* **Process State** — виконується / готовий / очікує;
* **Program Counter** — адреса наступної інструкції;
* **CPU Scheduling info** — пріоритет і місце в черзі;
* **Memory info** — дані про виділену пам'ять;
* **I/O Status info** — відкриті файли й пристрої.

> **Чому перемикання контексту (Context Switch) — це дорого?** 
> Поки процесор зберігає PCB старого потоку й завантажує PCB нового, він **не робить корисної роботи**. 
> До того ж «застигають» кеші CPU. 
> *Більше потоків ≠ швидше*. 
> Якщо потоків набагато більше, ніж ядер, процесор витрачає час на перемикання замість обчислень.

### Базова термінологія
* **Multiprogramming** — кілька програм запущено одночасно (Excel і Chrome).
* **Multitasking** — кілька задач ділять один ресурс (одне ядро через швидке перемикання).
* **Multiprocessing** — комп'ютер використовує більше ніж одне фізичне ядро.
* **Multithreading** — одна програма (процес) складається з кількох потоків.

### Concurrency vs Parallelism — у чому різниця?
* **Concurrency (Конкурентність)** — *структура*: ти вмієш працювати над багатьма задачами, перемикаючись між ними. 
* Може бути навіть на 1 ядрі.
* **Parallelism (Паралелізм)** — *виконання*: багато задач фізично крутяться в одну й ту саму мить на різних ядрах.

> Відома фраза Роба Пайка: *«Concurrency — це про роботу з багатьма речами одночасно; 
> Parallelism — про виконання багатьох речей одночасно»*. 
> Можна мати конкурентність без паралелізму (1 ядро, перемикання) і паралелізм без явної конкурентності (розпаралелений цикл).

### Типи навантаження: CPU-Bound vs I/O-Bound
Від цього залежить, скільки потоків взагалі має сенс створювати:
* **CPU-Bound** — задача майже весь час *рахує* (рендеринг відео, криптографія, стискання). Тут оптимумальність ≈ **кількість ядер**: більше потоків не допоможе, вони лише битимуться за ті самі ядра.
* **I/O-Bound** — задача майже весь час *чекає* на диск, мережу чи БД (вебсервер, HTTP-запити). Тут потоків може бути **набагато більше за кількість ядер**, бо поки один чекає відповіді, ядро вільне для інших.

**Приклад:** [`s01_cpu_io/CpuVsIoBenchmark.java`](src/main/java/com/ua/s01_cpu_io/CpuVsIoBenchmark.java)
```java
public class CpuVsIoBenchmark {

    public static void main(String[] args) {
        // 1. Чиста CPU-робота: 500 млн порожніх ітерацій.
        long start = System.nanoTime();
        long sum = 0;
        for (int i = 0; i < 500_000_000; i++) {
            sum += i; // щоб JIT не викинув цикл як "мертвий код"
        }
        long cpuMs = (System.nanoTime() - start) / 1_000_000;
        System.out.println("CPU-робота (500 млн ітерацій): " + cpuMs + " ms (sum=" + sum + ")");

        // 2. Та сама логіка, але з I/O (друк у консоль) — лише 100 тис. ітерацій,
        //    бо навіть їх достатньо, щоб відчути різницю на порядки.
        start = System.nanoTime();
        for (int i = 0; i < 100_000; i++) {
            System.out.println("i = " + i);
        }
        long ioMs = (System.nanoTime() - start) / 1_000_000;

        System.out.println("---");
        System.out.println("I/O-робота (100 тис. друків): " + ioMs + " ms");
    }
}
```
На реальному ПК - 500 млн арифметичних операцій виконуються за **пару сотень мілісекунд**, а лише 100 тис. рядків у консоль — порівнянний або більший час. Тобто **один `System.out.println` коштує в тисячі разів дорожче за одну арифметичну операцію**: він синхронно пише в потік виводу ОС. Саме тому друк у гарячому циклі — класична причина «гальм».

---

## 2. Як створюється потік в Java?

Потік представлений класом `java.lang.Thread`. Коли стартує `main`, JVM уже створила перший потік — **main thread**. Щоб запустити ще один, треба дати йому **завдання** (код методу `run`) і покликати `start()`.

### Спосіб 1: Наслідування `Thread` *(не рекомендовано)*
### Спосіб 2: Реалізація `Runnable` *(best practice)*

Різниця концептуальна: у першому способі ми **змішуємо** завдання (*що робити*) з механізмом (*хто виконує*); у другому — **розділяємо** їх. 
`Runnable` — це просто «коробка з кодом», яку можна віддати будь-кому: новому потоку, пулу потоків, виконати пізніше.

> **Чому `extends Thread` — погано?**
> 1. **Жорстка зв'язаність**: задача є частиною механізму виконання.
> 2. У Java **немає множинного наслідування** — зайнявши `extends Thread`, ви вже не успадкуєте інший корисний клас.
> 3. Такий об'єкт складно віддати в `ExecutorService`, який працює з `Runnable`/`Callable`.

> **Чому `start()`, а не `run()`?** Якщо покликати `run()` напряму — це звичайний виклик методу, код виконається **синхронно в поточному потоці** (`main`), жодного нового потоку не буде. 
> `start()` же звертається до ОС, просить виділити ресурси під **новий** потік, і вже *там* викликає `run()`.

**Приклад:** [`s02_creation/ThreadCreationDemo.java`](src/main/java/com/ua/s02_creation/ThreadCreationDemo.java)
```java
public class ThreadCreationDemo {

    // Спосіб 1 (не рекомендовано): наслідування Thread.
    static class MyThread extends Thread {
        @Override
        public void run() {
            System.out.println("extends Thread  -> " + Thread.currentThread().getName());
        }
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println("main працює в потоці: " + Thread.currentThread().getName());

        // Спосіб 1: наслідування Thread.
        MyThread t1 = new MyThread();
        t1.start(); // start(), а не run()! run() виконався б прямо тут, у main.

        // Спосіб 2 (best practice): Runnable через лямбду.
        Runnable task = () -> System.out.println("Runnable лямбда  -> " + Thread.currentThread().getName());
        Thread t2 = new Thread(task, "Робітник-лямбда");
        t2.start();

        // Спосіб 3: Method Reference.
        Thread t3 = new Thread(ThreadCreationDemo::printMessage, "Робітник-метод");
        t3.start();

        t1.join();
        t2.join();
        t3.join();
    }

    static void printMessage() {
        System.out.println("Method reference -> " + Thread.currentThread().getName());
    }
}
```

### Пріоритети потоків
Пріоритет від `1` до `10` (за замовчуванням `5`) — це лише **підказка** планувальнику, а **не гарантія**:
є лише рекомендацією для планувальника операційної системи, який сам вирішує, коли і якому потоку виділити процесорний час.
* `Thread.MIN_PRIORITY` = `1`, `Thread.NORM_PRIORITY` = `5`, `Thread.MAX_PRIORITY` = `10`.

```java
Thread important = new Thread(() -> System.out.println("Задача з MAX пріоритетом"));
important.setPriority(Thread.MAX_PRIORITY); // 10
important.start();
```
> **Не покладайтесь на пріоритети для логіки!** Різні ОС трактують їх по-різному (а деякі майже ігнорують). Якщо порядок виконання важливий — керуйте ним явно (`join()`, черги, `CountDownLatch`), а не пріоритетами.

---

## 3. Daemon Threads vs User Threads (Потоки-демони)

* **User Threads** — основні потоки програми. JVM **чекає**, доки всі вони завершаться, і лише тоді гасне.
* **Daemon Threads** — фонові «слуги» (наприклад, збирач сміття GC). Коли завершились усі User-потоки, JVM **не чекає** на демонів — вона просто обриває їх і вимикається.

> **Аналогія.** User-потоки — це гості на вечірці. Demon-потоки — це музика на фоні. Коли пішов останній гість (останній User-потік), музику просто вимикають посеред треку — ніхто на неї не чекає.

| Характеристика | User Thread | Daemon Thread |
| :--- | :--- | :--- |
| **Чи чекає JVM?** | Так | Ні |
| **Життєвий цикл** | Незалежний | Залежить від User-потоків |
| **Призначення** | Основна бізнес-логіка | Фонові сервіси (GC, логування, моніторинг) |

**Приклад:** [`s03_daemon/DaemonDemo.java`](src/main/java/com/ua/s03_daemon/DaemonDemo.java)
```java
public class DaemonDemo {

    public static void main(String[] args) throws InterruptedException {
        Thread daemon = new Thread(() -> {
            while (true) {
                System.out.println("Демон працює у фоні...");
                try {
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                    break;
                }
            }
        });

        // ВАЖЛИВО: setDaemon(true) треба викликати ДО start().
        daemon.setDaemon(true);
        daemon.start();

        Thread.sleep(1500); // main "працює" 1.5 секунди
        System.out.println("main завершився — JVM вимкнеться разом із демоном!");
    }
}
```
Демон має нескінченний цикл, та щойно `main` завершився, JVM гасне й обриває його. **Приберіть `setDaemon(true)` — і програма зависне назавжди**, бо нескінченний User-цикл не дасть JVM вийти. Так наочно видно різницю.

---

## 4. Життєвий цикл потоку (Thread Lifecycle)

Стан потоку описує енум `Thread.State` (6 станів):

```text
   [ NEW ]
      |  start()
      v
[ RUNNABLE ] <------------------------+
      |                               |
      +--- чекає монітор ---------> [ BLOCKED ]
      |                               ^ (монітор звільнено)
      |                               |
      +--- wait() / join() -------> [ WAITING ]
      |                               ^ (notify() / завершення)
      |                               |
      +--- sleep(ms)/wait(ms) ----> [ TIMED_WAITING ]
      |                               ^ (час вийшов)
      v
[ TERMINATED ] (run() завершився або впав з помилкою)
```

1. **`NEW`** — об'єкт створено, `start()` ще не кликали.
2. **`RUNNABLE`** — потік або працює на ядрі, або готовий і чекає свого кванта. (Java не розрізняє «готовий» і «виконується» — обидва це `RUNNABLE`.)
3. **`BLOCKED`** — чекає, доки звільниться монітор `synchronized`.
4. **`WAITING`** — безстрокове очікування сигналу (`wait()`, `join()` без таймауту).
5. **`TIMED_WAITING`** — очікування з таймаутом (`sleep(ms)`, `join(ms)`, `wait(ms)`).
6. **`TERMINATED`** — потік завершився. Повторний `start()` → `IllegalThreadStateException`.

**Приклад:** [`s04_lifecycle/LifecycleDemo.java`](src/main/java/com/ua/s04_lifecycle/LifecycleDemo.java)
```java
public class LifecycleDemo {

    public static void main(String[] args) throws InterruptedException {
        Thread worker = new Thread(() -> {
            try {
                Thread.sleep(300); // тут потік буде у стані TIMED_WAITING
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        System.out.println("Після new:        " + worker.getState());   // NEW
        worker.start();
        System.out.println("Після start():    " + worker.getState());   // RUNNABLE
        Thread.sleep(100);                                              // даємо worker увійти в sleep
        System.out.println("Під час sleep():  " + worker.getState());   // TIMED_WAITING
        worker.join();
        System.out.println("Після завершення: " + worker.getState());   // TERMINATED

        try {
            worker.start(); // повторний start() заборонено
        } catch (IllegalThreadStateException e) {
            System.out.println("Повторний start() -> IllegalThreadStateException");
        }
    }
}
```
Цей приклад друкує стан потоку в чотирьох ключових точках — ви буквально бачите, як потік рухається `NEW → RUNNABLE → TIMED_WAITING → TERMINATED`.

---

## 5. Основні методи управління потоками

* **`Thread.sleep(ms)`** — присипляє *поточний* потік (`TIMED_WAITING`). Звільняє ядро CPU, але **НЕ звільняє захоплені монітори**! Якщо заснути всередині `synchronized`, усі інші так і чекатимуть.
* **`thread.join()`** — змушує *поточний* потік зачекати, доки `thread` повністю завершиться. Це головний інструмент, щоб **дочекатись результату**.
* **`Thread.yield()`** — підказка планувальнику «я готовий поступитись квантом». Чисто рекомендаційна, часто ігнорується.
* **`thread.interrupt()`** — ввічливо *просить* потік зупинитись (ставить прапорець або будить зі сну з `InterruptedException`). Нікого не вбиває силою.

**Приклад — навіщо `join()`:** [`s05_control/JoinDemo.java`](src/main/java/com/ua/s05_control/JoinDemo.java)
```java
public class JoinDemo {

    private static long result;

    public static void main(String[] args) throws InterruptedException {
        Thread worker = new Thread(() -> {
            long sum = 0;
            for (int i = 1; i <= 1_000_000; i++) {
                sum += i;
            }
            result = sum;
            System.out.println("worker порахував суму");
        });

        worker.start();
        worker.join(); // приберіть цей рядок -> main прочитає result=0
        System.out.println("Результат готовий: " + result);
    }
}
```
> **Чому це важливо.** Без `join()` потоки виконуються **незалежно**: `main` не зупиняється й одразу читає `result`, доки `worker` ще рахує. Приберіть `join()` — і майже завжди побачите `0`. `join()` вибудовує чіткий порядок «спочатку порахуй — потім читай».

---

## 6. Як правильно зупиняти потік

Метод `thread.stop()` **застарів** (`@Deprecated`) і небезпечний: він обриває потік посеред роботи, лишаючи об'єкти в напів-зміненому, «зламаному» стані (наприклад, зняв гроші з одного рахунку, але не встиг додати на інший). Правильний підхід — **кооперативна зупинка**: ми *просимо* потік зупинитись, а він сам у зручний момент охайно завершується.

Механізм: `interrupt()` ставить потоку «прапорець переривання». Потік періодично перевіряє його через `isInterrupted()` і, побачивши, виходить із циклу — встигнувши звільнити ресурси.

**Приклад:** [`s06_stopping/ProperStopDemo.java`](src/main/java/com/ua/s06_stopping/ProperStopDemo.java)
```java
public class ProperStopDemo {

    public static void main(String[] args) throws InterruptedException {
        Thread worker = new Thread(() -> {
            while (!Thread.currentThread().isInterrupted()) {
                System.out.println("Виконую завдання...");
                try {
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                    // sleep/wait при InterruptedException скидають прапорець у false,
                    // тому відновлюємо його (або просто break), щоб цикл зупинився.
                    System.out.println("Отримано сигнал зупинки під час сну!");
                    Thread.currentThread().interrupt();
                    break;
                }
            }
            System.out.println("Ресурси очищено. Потік коректно завершено.");
        });

        worker.start();
        Thread.sleep(1600);
        worker.interrupt(); // ввічливо просимо зупинитись
        worker.join();
    }
}
```
> **Пастка, яку всі проходять.** Коли потік спить і його переривають, `sleep()` кидає `InterruptedException` **і скидає прапорець назад у `false`**. Якщо просто проковтнути виняток порожнім `catch`, цикл продовжиться, ніби нічого не сталось. Тому: або `break`, або **відновіть прапорець** через `Thread.currentThread().interrupt()`.
>
> **Золоте правило:** ніколи не лишайте `catch (InterruptedException e)` порожнім.

---

## 7. Кеші CPU (L1, L2, L3) та ключове слово `volatile`

Кожне ядро CPU має власні надшвидкі кеші **L1** і **L2**; кеш **L3** та оперативна пам'ять **RAM** — спільні. Коли потік читає змінну, процесор для швидкості переміщує її в кеш свого ядра й далі працює з копією.

**Звідси проблема видимості (visibility):** потік А на ядрі 1 змінив значення у *своєму* кеші, а потік Б на ядрі 2 продовжує читати **стару копію** зі *свого* кешу — зміни «не видно».

### Як `volatile` це лагодить
* Кожне **читання** `volatile`-змінної йде напряму з **RAM** (не з кешу ядра).
* Кожен **запис** одразу скидається в **RAM**.
* `volatile` можна ставити **лише на поля класу** (не на локальні змінні) і **не можна поєднувати з `final`**.

> **Важливе уточнення.** `volatile` гарантує *видимість* (усі бачать останнє значення), але **НЕ гарантує атомарність**. Тобто `volatile int count; count++` — усе одно race condition (секція 8), бо `count++` — це три окремі кроки. `volatile` годиться для **прапорців** (`boolean running`), а для лічильників потрібні `synchronized` або `Atomic*`.

**Приклад — «мікрохвильовка і чайник»:** [`s07_volatile/VolatileTest.java`](src/main/java/com/ua/s07_volatile/VolatileTest.java)
```java
public class VolatileTest {

    // Прибери слово volatile — і потік чайника може зависнути назавжди.
    private volatile boolean isShortCircuit = false;

    public void homeAppliancesOn() throws InterruptedException {
        Runnable microwave = () -> {
            try {
                Thread.sleep(2000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            isShortCircuit = true; // запис -> одразу летить у RAM
            System.out.println("Мікрохвильовку вимкнено (коротке замикання)");
        };

        Runnable kettle = () -> {
            // читання volatile -> завжди напряму з RAM, не з кешу ядра
            while (!isShortCircuit) {
                // активне очікування
            }
            System.out.println("Чайник побачив замикання й вимкнувся");
        };

        Thread m = new Thread(microwave);
        Thread k = new Thread(kettle);
        m.start();
        k.start();
        m.join();
        k.join();
    }

    public static void main(String[] args) throws InterruptedException {
        new VolatileTest().homeAppliancesOn();
    }
}
```
> **Аналогія.** Мікрохвильовка і чайник — на одному подовжувачі. Мікрохвильовка спричиняє коротке замикання (ставить `isShortCircuit = true`), і чайник має це «побачити» й вимкнутись. Без `volatile` чайник може намертво закешувати `false` у кеші свого ядра й крутитись у циклі вічно. Приберіть `volatile` і запустіть на реальному залізі — з великою ймовірністю чайник зависне.

---

## 8. Race Condition та два види синхронізації

Рядок `count++;` виглядає як один крок, але для процесора це **три інструкції**:

| Крок | Що відбувається |
| :--- | :--- |
| 1. Read  | `register = count;`      (прочитати з пам'яті) |
| 2. Modify| `register = register + 1;` (додати в регістрі) |
| 3. Write | `count = register;`      (записати назад) |

Якщо два потоки виконують ці кроки **з перекриттям**, стається біда:

```
Потік A: read count=100
Потік B: read count=100   <- теж бачить 100!
Потік A: +1 -> 101, write count=101
Потік B: +1 -> 101, write count=101   <- перезаписав! Один інкремент загублено.
```

Це і є **Race Condition** — результат залежить від того, хто коли встиг. Ділянка коду, що працює зі спільними даними, називається **критичною секцією**.

**Приклад — бачимо, як губляться інкременти:** [`s08_race/RaceConditionDemo.java`](src/main/java/com/ua/s08_race/RaceConditionDemo.java)
```java
public class RaceConditionDemo {

    static class UnsafeCounter {
        int count = 0;
        void increment() {
            count++; // НЕ атомарно: read -> +1 -> write
        }
    }

    public static void main(String[] args) throws InterruptedException {
        UnsafeCounter counter = new UnsafeCounter();
        int perThread = 100_000;

        Runnable job = () -> {
            for (int i = 0; i < perThread; i++) {
                counter.increment();
            }
        };

        Thread t1 = new Thread(job);
        Thread t2 = new Thread(job);
        t1.start();
        t2.start();
        t1.join();
        t2.join();

        System.out.println("Очікували: " + (2 * perThread));
        System.out.println("Отримали:  " + counter.count + "  <- майже завжди менше!");
    }
}
```
Очікуємо `200000`, а отримаємо щось на кшталт `107387` — і щоразу **інше число**. Це найнаочніший доказ: без синхронізації спільний стан псується.

### Два види синхронізації
1. **Mutual Exclusion (взаємне виключення)** — у критичну секцію пускаємо лише один потік (`synchronized`, `ReentrantLock` — секція 9).
2. **Conditional Synchronization (умовна синхронізація)** — потоки *координуються*: один чекає умову, інший її створює й сигналить. Класика — **Producer-Consumer** через `wait()`/`notify()`.

**Приклад Producer-Consumer:** [`s08_race/ProducerConsumerDemo.java`](src/main/java/com/ua/s08_race/ProducerConsumerDemo.java)
```java
public class ProducerConsumerDemo {

    private final Queue<Integer> queue = new LinkedList<>();
    private final int capacity = 3;
    private final Object lock = new Object();

    public void produce() throws InterruptedException {
        int value = 0;
        while (value < 10) {
            synchronized (lock) {
                while (queue.size() == capacity) {
                    lock.wait(); // черга повна -> спимо й звільняємо монітор
                }
                queue.add(value);
                System.out.println("Виробив: " + value + " (у черзі " + queue.size() + ")");
                value++;
                lock.notifyAll(); // будимо споживача
            }
            Thread.sleep(50);
        }
    }

    public void consume() throws InterruptedException {
        int consumed = 0;
        while (consumed < 10) {
            synchronized (lock) {
                while (queue.isEmpty()) {
                    lock.wait(); // черга порожня -> чекаємо виробника
                }
                int value = queue.poll();
                System.out.println("   Спожив: " + value);
                consumed++;
                lock.notifyAll(); // будимо виробника
            }
            Thread.sleep(120);
        }
    }
    // ... запуск двох потоків у main — див. файл
}
```
> **Ключова відмінність `wait()` від `sleep()`:** `wait()` **звільняє монітор**, доки спить, тож інший потік може зайти в `synchronized`-блок. `sleep()` монітор **тримає**. Саме тому Producer-Consumer будується на `wait()/notify()`, а не на `sleep()`.
>
> **Чому `while`, а не `if` навколо `wait()`?** Через «хибні пробудження» (spurious wakeups) і те, що після `notifyAll()` прокидається кілька потоків. Перевіряти умову треба повторно — тому `while`.

---

## 9. Блокування (Locks) та їх порівняння

Під капотом блокування спирається на атомарні інструкції CPU (**CAS — Compare-And-Swap**), **бар'єри пам'яті** (синхронізують кеші L1/L2/L3) і «паркування» потоку засобами ОС, якщо замок зайнятий.

> **Що таке CAS простими словами.** «Порівняй-і-заміни»: *«якщо значення досі `100`, зміни його на `101`; якщо хтось уже змінив — спробуй знову»*. Одна **атомарна** інструкція CPU, без блокувань ОС. На ній побудовані всі `Atomic*`-класи.

| Характеристика | `synchronized` | `ReentrantLock` | `ReentrantReadWriteLock` | `Atomic*` |
| :--- | :--- | :--- | :--- | :--- |
| **Тип** | Ключове слово (JVM) | Клас | Клас | Lock-free (CAS) |
| **Звільнення замку** | Автоматичне | Вручну (у `finally`!) | Вручну (у `finally`!) | Не потрібне |
| **Спроба без очікування** | Ні | Так (`tryLock`) | Так | Так |
| **Переривання очікування** | Ні | Так (`lockInterruptibly`) | Так | — |
| **Читачі** | 1 | 1 | Багато одночасно | Багато |
| **Коли?** | Проста синхронізація | Таймаути, гнучкість | Багато читань / мало записів | Лічильники, прапорці |

**Приклад — усі чотири способи дають рівно 200000:** [`s09_locks/LocksDemo.java`](src/main/java/com/ua/s09_locks/LocksDemo.java)
```java
// 1) synchronized — замок звільняється автоматично на виході з методу.
static class SyncCounter {
    private int count = 0;
    synchronized void increment() { count++; }
    int get() { return count; }
}

// 2) ReentrantLock — замок звільняємо вручну, ОБОВ'ЯЗКОВО у finally.
static class LockCounter {
    private int count = 0;
    private final Lock lock = new ReentrantLock();
    void increment() {
        lock.lock();
        try {
            count++;
        } finally {
            lock.unlock();
        }
    }
    int get() { return count; }
}

// 3) ReentrantReadWriteLock — багато читачів одночасно, 1 письменник.
static class RwCounter {
    private int count = 0;
    private final ReadWriteLock rw = new ReentrantReadWriteLock();
    void increment() {
        rw.writeLock().lock();
        try { count++; } finally { rw.writeLock().unlock(); }
    }
    int get() {
        rw.readLock().lock();
        try { return count; } finally { rw.readLock().unlock(); }
    }
}

// 4) AtomicInteger — lock-free через CAS, без блокувань ОС.
static class AtomicCounter {
    private final AtomicInteger count = new AtomicInteger(0);
    void increment() { count.incrementAndGet(); }
    int get() { return count.get(); }
}
```
> **Чому `unlock()` завжди в `finally`?** Якщо між `lock()` і `unlock()` вилетить виняток, а `unlock()` стоїть не в `finally`, замок **ніколи не звільниться** — решта потоків зависне назавжди. `synchronized` цієї проблеми не має (JVM звільняє монітор автоматично), і це його головна перевага для простих випадків.
>
> **Коли брати `ReadWriteLock`:** коли читань *набагато* більше за записи (кеш, конфіг). Багато потоків читають паралельно й не заважають одне одному; ексклюзивний доступ потрібен лише на запис.

---

## 10. Взаємне блокування (Deadlock)

**Deadlock** — Потік 1 тримає `lockA` і чекає `lockB`, а Потік 2 тримає `lockB` і чекає `lockA`. Кожен тримає те, що потрібно іншому → обидва навічно в `BLOCKED`.

> **Аналогія.** Двоє зустрілись у вузькому коридорі. Кожен чемно каже: «пройдіть першим», відмовляючись рухатись, доки не рушить інший. Обидва стоять вічно.

**Приклад (навмисно зламаний — зависне):** [`s10_deadlock/DeadlockDemo.java`](src/main/java/com/ua/s10_deadlock/DeadlockDemo.java)
```java
public class DeadlockDemo {

    private static final Object lockA = new Object();
    private static final Object lockB = new Object();

    public static void main(String[] args) {
        Thread t1 = new Thread(() -> {
            synchronized (lockA) {
                System.out.println("Потік 1 взяв lockA, хоче lockB");
                sleep(100);
                synchronized (lockB) {
                    System.out.println("Потік 1 отримав обидва замки");
                }
            }
        });

        Thread t2 = new Thread(() -> {
            synchronized (lockB) {               // <-- зворотний порядок = deadlock
                System.out.println("Потік 2 взяв lockB, хоче lockA");
                sleep(100);
                synchronized (lockA) {
                    System.out.println("Потік 2 отримав обидва замки");
                }
            }
        });

        t1.start();
        t2.start();
    }
    // sleep(...) — обгортка над Thread.sleep, див. файл
}
```
Запустіть — побачите два рядки «взяв … хоче …» і **тиша**: жоден не надрукує «отримав обидва замки». Програма висить, доведеться зупинити вручну.

**Як уникнути:**
1. **Єдиний порядок захоплення.** Якщо *усі* потоки завжди беруть замки в однаковому порядку (спершу `lockA`, потім `lockB`), цикл очікування неможливий — deadlock зникає. Це найпростіший і найнадійніший спосіб.
2. **`tryLock(timeout)`** замість вічного очікування: не взяв замок за N секунд — відпустив усе й спробував пізніше.

---

## 11. Пул потоків (Thread Pool / ExecutorService)

Створювати тисячі «сирих» потоків дорого: кожен бере стек (~1 МБ) і навантажує ОС. Якщо потоків набагато більше за ядра, процесор лише й робить, що перемикає контексти (секція 1).

Рішення — **Thread Pool**: фіксована кількість потоків бере завдання зі спільної черги (`BlockingQueue`) і **перевикористовується**. Створив пул один раз — кидаєш у нього тисячі дрібних завдань.

> **Аналогія.** Замість того щоб наймати нового кур'єра під кожну посилку й звільняти його після доставки, ви тримаєте бригаду з 3 кур'єрів. Посилки складаєте в чергу, кур'єр звільнився — бере наступну.

**Приклад:** [`s11_pool/ThreadPoolDemo.java`](src/main/java/com/ua/s11_pool/ThreadPoolDemo.java)
```java
public class ThreadPoolDemo {

    public static void main(String[] args) throws InterruptedException {
        ExecutorService executor = Executors.newFixedThreadPool(3);

        for (int i = 1; i <= 10; i++) {
            final int taskId = i;
            executor.submit(() -> {
                System.out.println("Завдання " + taskId + " -> " + Thread.currentThread().getName());
                try {
                    Thread.sleep(300);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
        }

        executor.shutdown(); // не приймати нові завдання, але доробити наявні
        boolean done = executor.awaitTermination(10, TimeUnit.SECONDS);
        System.out.println("Усі завдання завершено: " + done);
    }
}
```
У виводі побачите, що 10 завдань обробляють лише **три** потоки `pool-1-thread-1..3` — вони перевикористовуються.
> **Не забувайте `shutdown()`!** Пул тримає живі потоки, і якщо його не закрити, програма може не завершитись. `shutdown()` = «нових завдань не беремо, старі доробимо»; `awaitTermination()` = «почекай, доки доробляться».

---

## 12. Virtual Threads (Віртуальні потоки — Java 21+)

У класичній моделі кожен потік (**Platform Thread**) прив'язаний **1:1 до потоку ОС**. На Linux x64 його стек за замовчуванням ~**1 МБ**, тож **1000 потоків ≈ 1 ГБ** пам'яті. Для I/O-Bound задач (потік просто чекає на БД чи мережу) це страшне марнування: дорогий ресурс ОС стоїть і нічого не робить.

**Virtual Threads** — надлегкі потоки, якими керує **JVM**, а не ОС:
* Їхній стек динамічний і живе в **Java Heap** — можна створити **мільйон** віртуальних потоків.
* Коли віртуальний потік упирається в блокуючу операцію (`sleep`, I/O), JVM робить **parking**: від'єднує його від реального потоку ОС (**carrier thread**), звільняючи ядро для інших. Коли дані готові — **unparking**, потік продовжує.

> **Аналогія.** Platform Thread — це коли під кожного відвідувача ресторану ви ставите окремого офіціанта, і той стоїть біля столика, навіть поки гість читає меню. Virtual Thread — офіціант відходить обслуговувати інших, щойно гість «задумався» (чекає I/O), і повертається, коли гість готовий замовити. Тих самих офіціантів вистачає на в рази більше столиків.

**Приклад — 100 000 потоків без проблем:** [`s12_virtual/VirtualThreadsDemo.java`](src/main/java/com/ua/s12_virtual/VirtualThreadsDemo.java)
```java
public class VirtualThreadsDemo {

    public static void main(String[] args) throws InterruptedException {
        // 1. Найпростіший запуск одного віртуального потоку.
        Thread v = Thread.ofVirtual().start(() ->
                System.out.println("Привіт з віртуального потоку: " + Thread.currentThread())
        );
        v.join();

        // 2. Масштаб: 100 000 потоків, кожен спить 1с (I/O-імітація).
        AtomicInteger done = new AtomicInteger();
        long start = System.nanoTime();

        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 0; i < 100_000; i++) {
                executor.submit(() -> {
                    try {
                        Thread.sleep(Duration.ofSeconds(1)); // parking: ядро звільняється
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                    done.incrementAndGet();
                });
            }
        } // close() чекає завершення всіх завдань

        long ms = (System.nanoTime() - start) / 1_000_000;
        System.out.println("Завершено потоків: " + done.get());
        System.out.println("Загальний час: ~" + ms + " ms (а не 100 000 секунд!)");
    }
}
```
100 000 потоків, кожен «чекає» 1 секунду, завершуються сумарно приблизно за **1 секунду** (а не за 100 000!), бо поки один припаркований, ядро працює на інших. З платформними потоками така кількість просто не створилася б (~100 ГБ стеків).
> **Коли використовувати:** Virtual Threads — для **I/O-Bound** задач (багато очікування). Для **CPU-Bound** вони виграшу не дадуть — там вузьке місце саме ядра, а не кількість потоків.

---

## Підсумок:

| Поняття | Пояснення                                                        |
| :--- |:-----------------------------------------------------------------|
| **Процес** | Запущена програма зі своєю ізольованою пам'яттю.                 |
| **Потік (Thread)** | «Працівник» усередині процесу: власний Stack, спільний Heap.     |
| **PCB / Context Switch** | «Паспорт» потоку; перемикання між потоками коштує часу.          |
| **CPU-Bound vs I/O-Bound** | Рахує проти чекає — визначає оптимальну кількість потоків.       |
| **Concurrency vs Parallelism** | Структура (перемикаюсь) проти виконання (фізично одночасно).     |
| **`start()` vs `run()`** | `start()` — новий потік; `run()` — звичайний виклик у поточному. |
| **Daemon Thread** | Фоновий потік; JVM на нього не чекає.                            |
| **`join()`** | Дочекатись завершення іншого потоку.                             |
| **`interrupt()`** | Ввічливо попросити зупинитись (кооперативна зупинка).            |
| **`volatile`** | Видимість змін через RAM; але **не** атомарність.                |
| **Race Condition** | Поломка через неатомарний read-modify-write у спільних даних.    |
| **`synchronized` / Lock** | Замок критичної секції (взаємне виключення).                     |
| **CAS / `Atomic*`** | Lock-free «порівняй-і-заміни»; ідеально для лічильників.         |
| **Deadlock** | Взаємне блокування; лікується єдиним порядком захоплення замків. |
| **Thread Pool** | Пул готових потоків + черга завдань.                             |
| **Virtual Thread** | Легкий потік JVM (Java 21+), ідеальний для I/O-задач.            |

---
