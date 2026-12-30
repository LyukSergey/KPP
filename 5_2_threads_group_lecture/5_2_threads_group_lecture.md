# Заняття 2.1. Способи створення потоків у Java
---

## 1. Успадкування класу Thread

Найпростіший, але найменш гнучкий спосіб створити потік — успадкувати клас Thread і перевизначити метод run(). Оскільки в Java немає множинного успадкування класів, такий підхід блокує можливість розширювати інший базовий клас предметної області. Це порушує принцип розділення відповідальності, змішуючи логіку задачі з механізмом її виконання. Зазвичай цей спосіб використовують лише для швидких експериментів або простих навчальних прикладів.

**Анатомія успадкування Thread**
*Задача та потік жорстко зв'язані в одному класі*

| Елемент | Роль | Пояснення |
| :--- | :--- | :--- |
| `class WorkerThread` | **Підклас** | логіка задачі |
| `extends Thread` | **Успадкування** | блокує інші класи |
| `public void run()` | **Тіло потоку ★** | точка входу задачі |
| `worker.start()` | **Запуск JVM** | новий потік ОС |

> Виклик worker.start() реєструє потік у планувальнику ОС, який згодом викличе run().

**Код:**
```java
class WorkerThread extends Thread {
    @Override
    public void run() {
        // Код, який виконається в окремому потоці
        System.out.println("Thread: " + Thread.currentThread().getName());
    }
}

public class Main {
    public static void main(String[] args) {
        WorkerThread worker = new WorkerThread();
        worker.start(); // Створює новий потік ОС і викликає run()
    }
}
```

---

## 2. Типова помилка: виклик run() замість start()

Якщо помилково викликати worker.run() напряму замість worker.start(), новий потік взагалі не буде створено. Метод run() відпрацює як звичайний синхронний метод у поточному стеку викликів потоку main. У результаті код не виконуватиметься паралельно, а головний потік буде заблоковано до завершення задачі. Це одна з найпоширеніших помилок початківців у багатопотоковому програмуванні Java.

**Call Stack при помилковому worker.run()** (LIFO (Усе в одному потоці main!))
```text
[ worker.run() ] — НЕ новий потік — той самий стек! <-- TOP
[ main() ] — викликає worker.run() напряму
```
**Console Output:** `Running in: main`

**Код:**
```java
class WorkerThread extends Thread {
    @Override
    public void run() {
        // Виведе 'main', а не 'Thread-0'!
        System.out.println("Running in: " + Thread.currentThread().getName());
    }
}

public class Main {
    public static void main(String[] args) {
        WorkerThread worker = new WorkerThread();
        worker.run(); // ПОМИЛКА: синхронний виклик у потоці main
    }
}
```

---

## 3. Як виправити: правильний запуск через start()

Щоб код дійсно виконувався паралельно, завжди викликайте метод worker.start(). Він звертається до JVM, щоб виділити окремий стек викликів і зареєструвати потік у планувальнику операційної системи. Важливо пам'ятати, що викликати start() на одному й тому самому екземплярі Thread можна лише один раз — повторний виклик кине IllegalThreadStateException.

* **Thread: main**: worker.start(); йде далі одразу
* **JVM / OS Scheduler**: виділяє новий стек; створює Thread-0
* **Thread-0**: викликає run(); працює паралельно

**Код:**
```java
class WorkerThread extends Thread {
    @Override
    public void run() {
        // Виведе 'Thread-0' — окремий стек викликів
        System.out.println("Running in: " + Thread.currentThread().getName());
    }
}

public class Main {
    public static void main(String[] args) {
        WorkerThread worker = new WorkerThread();
        worker.start(); // OK: запускає новий потік ОС
        // Повторний worker.start() кине IllegalThreadStateException!
    }
}
```

---

## 4. Реалізація інтерфейсу Runnable

Рекомендований класичний підхід — відокремити задачу (Runnable) від механізму її виконання (Thread). Клас реалізує інтерфейс Runnable, що залишає можливість успадковувати інший базовий клас і спрощує тестування. Один і той самий екземпляр задачі можна безпечно передавати в різні потоки або у пули потоків (ExecutorService).

**Відокремлення задачі (Runnable) від потоку (Thread)**
*Композиція замість успадкування — гнучкий та чистий дизайн*

| Елемент | Роль | Пояснення |
| :--- | :--- | :--- |
| `implements Runnable` | **Контракт задачі** | не блокує extends |
| `new EmailTask(...)` | **Задача** | можна перевикористовувати |
| `new Thread(task, "...")` | **Виконавець** | потік зі зрозумілим ім'ям |
| `thread.start()` | **Старт** | асинхронне виконання |

> Завжди задавайте осмислені імена потокам — це суттєво спрощує дебаг та читання логів.

**Код:**
```java
class EmailTask implements Runnable {
    private final String recipient;
    EmailTask(String recipient) { this.recipient = recipient; }

    @Override
    public void run() {
        System.out.println("Sending to " + recipient + " in " + Thread.currentThread().getName());
    }
}

public class Main {
    public static void main(String[] args) {
        Runnable task = new EmailTask("user@example.com");
        Thread thread = new Thread(task, "email-worker-1"); // Задаємо зрозуміле ім'я
        thread.start();
    }
}
```

---

## 5. Лямбда-вираз (Java 8+)

Оскільки Runnable є функціональним інтерфейсом (має лише один абстрактний метод run()), у Java 8+ його можна передати у вигляді лямбда-виразу. Це прибирає шаблонний код окремого класу для коротких задач і робить програму лаконічнішою. Важливо пам'ятати, що змінні із зовнішньої області видимості, які використовуються всередині лямбди, мають бути final або effectively final.

**Runnable як лямбда-вираз**
*Мінімум бойлерплейту для коротких фонових задач*

| Елемент | Роль | Пояснення |
| :--- | :--- | :--- |
| `new Thread(` | **Конструктор** | приймає Runnable |
| `() -> { ... }` | **Лямбда ★** | реалізація run() |
| `"report-thread"` | **Ім'я потоку** | для логів і профайлера |

> Зовнішня змінна reportName має залишатися незмінною (effectively final).

**Код:**
```java
public class Main {
    public static void main(String[] args) {
        String reportName = "Q4-Sales"; // effectively final

        Thread worker = new Thread(() -> {
            System.out.println("Generating " + reportName);
            System.out.println("Worker: " + Thread.currentThread().getName());
        }, "report-thread");

        worker.start();
    }
}
```

---

## 6. Callable та Future: повернення результату

Інтерфейс Runnable не може повернути значення і не дозволяє кидати checked-винятки. Коли потрібно отримати результат обчислення з іншого потоку, використовують Callable<V> разом із ExecutorService та Future<V>. Метод submit() одразу повертає об'єкт Future, а виклик future.get() блокує поточний потік до готовності результату.

* **main()**: submit(sumTask); future.get() (wait)
* **ExecutorService**: пул потоків; повертає Future
* **Callable<Integer>**: sleep(200); return 42

**Код:**
```java
import java.util.concurrent.*;

public class Main {
    public static void main(String[] args) throws Exception {
        ExecutorService pool = Executors.newSingleThreadExecutor();
        Callable<Integer> sumTask = () -> {
            Thread.sleep(200); // Імітація важкої роботи
            return 40 + 2;
        };

        Future<Integer> future = pool.submit(sumTask);
        Integer result = future.get(); // Блокує main, поки результат не готовий
        System.out.println("Result: " + result);
        pool.shutdown(); // Обов'язково завершуємо пул потоків!
    }
}
```

---

## 7. Типова помилка: забули pool.shutdown()

Якщо створити ExecutorService і не викликати shutdown(), робочі потоки всередині пулу залишаються живими як non-daemon потоки. Через це JVM не зможе завершити роботу програми навіть після того, як метод main() повністю відпрацював. У продакшені це призводить до витоку потоків і зависання застосунку при зупинці.

* **main()**: завершився
* **pool-1-thread-1**: non-daemon; чекає нових задач!
* **JVM Process**: НЕ зупиняється ❌

**Код:**
```java
import java.util.concurrent.*;

public class Main {
    public static void main(String[] args) throws Exception {
        ExecutorService pool = Executors.newSingleThreadExecutor();
        Future<Integer> future = pool.submit(() -> 42);
        System.out.println("Result: " + future.get());
        // ПОМИЛКА: pool.shutdown() відсутній!
        // Програма НЕ завершиться і висітиме в пам'яті
    }
}
```

---

## 8. Як виправити: try-with-resources (Java 19+)

Починаючи з Java 19, інтерфейс ExecutorService реалізує AutoCloseable, тому пул можна безпечно обгорнути у блок try-with-resources. При виході з блоку метод close() автоматично викличе shutdown() і дочекається завершення запущених задач. Це гарантує відсутність витоків ресурсів навіть у разі виникнення винятку.

**Автоматичне завершення ExecutorService** (try-with-resources (Java 19+))
```text
[ pool.close() ] — автоматично закриває потоки <-- TOP
[ future.get() ] — повертає 42
[ try (ExecutorService pool) ] — створює пул
```
**Console Output:** `Result: 42 | (JVM завершилась коректно)`

**Код:**
```java
import java.util.concurrent.*;

public class Main {
    public static void main(String[] args) throws Exception {
        // Java 19+: автоматично закриє пул і дочекається задач
        try (ExecutorService pool = Executors.newSingleThreadExecutor()) {
            Future<Integer> future = pool.submit(() -> 42);
            System.out.println("Result: " + future.get());
        } // тут неявно викликається pool.close()
    }
}
```

---

## 9. Порівняння всіх способів створення потоків

Для швидкого тесту підійде Thread або лямбда-вираз Runnable, але в реальних проєктах майже завжди використовують ExecutorService з Runnable або Callable. Починаючи з Java 21, для великої кількості I/O-задач варто обирати віртуальні потоки (Thread.ofVirtual() або Executors.newVirtualThreadPerTaskExecutor()), які споживають у рази менше пам'яті.

**Порівняння способів створення потоків у Java**
| Спосіб | Повертає результат? | Checked exceptions | Коли обирати |
| :--- | :--- | :--- | :--- |
| extends Thread | Ні (void) | Ні | Лише для демо / навчання |
| implements Runnable | Ні (void) | Ні | Задачі без результату, пули |
| Callable<V> + Future | Так (V) | Так (throws Exception) | Обчислення з результатом |
| Virtual Thread (Java 21) | Через Executor | Залежить від задачі | Масовий I/O (HTTP, БД) |

**Код:**
```java
// Короткий орієнтир вибору в сучасній Java:
// 1. Швидкий тест:         new Thread(() -> doWork()).start();
// 2. Повернення значення:  executor.submit(() -> compute());
// 3. Багато I/O (Java 21): Thread.ofVirtual().start(() -> fetch());
```

---

## Підсумок:

| № | Розділ | Короткий опис |
| :--- | :--- | :--- |
| 1 | **Успадкування класу Thread** | Найпростіший, але найменш гнучкий спосіб створити потік — успадкувати клас Thread і перевизначити метод run(). Оскільки … |
| 2 | **Типова помилка: виклик run() замість start()** | Якщо помилково викликати worker.run() напряму замість worker.start(), новий потік взагалі не буде створено. Метод run() … |
| 3 | **Як виправити: правильний запуск через start()** | Щоб код дійсно виконувався паралельно, завжди викликайте метод worker.start(). Він звертається до JVM, щоб виділити окре… |
| 4 | **Реалізація інтерфейсу Runnable** | Рекомендований класичний підхід — відокремити задачу (Runnable) від механізму її виконання (Thread). Клас реалізує інтер… |
| 5 | **Лямбда-вираз (Java 8+)** | Оскільки Runnable є функціональним інтерфейсом (має лише один абстрактний метод run()), у Java 8+ його можна передати у … |
| 6 | **Callable та Future: повернення результату** | Інтерфейс Runnable не може повернути значення і не дозволяє кидати checked-винятки. Коли потрібно отримати результат обч… |
| 7 | **Типова помилка: забули pool.shutdown()** | Якщо створити ExecutorService і не викликати shutdown(), робочі потоки всередині пулу залишаються живими як non-daemon п… |
| 8 | **Як виправити: try-with-resources (Java 19+)** | Починаючи з Java 19, інтерфейс ExecutorService реалізує AutoCloseable, тому пул можна безпечно обгорнути у блок try-with… |
| 9 | **Порівняння всіх способів створення потоків** | Для швидкого тесту підійде Thread або лямбда-вираз Runnable, але в реальних проєктах майже завжди використовують Executo… |

---


# Заняття 2.2. Синхронізація доступу до критичних секцій у Java: race condition, synchronized, ReentrantLock, блок finally та типова помилка deadlock
---

## 1. Що таке критична секція та Race Condition

Критична секція — це фрагмент коду, який звертається до спільного змінного стану (наприклад, лічильника або балансу рахунку) з кількох потоків одночасно. Операція balance -= amount виглядає як один рядок, але на рівні JVM і CPU вона розбивається на три окремі дії: прочитати значення, змінити його та записати назад. Коли два потоки виконують ці дії впереміш, виникає стан гонитви (race condition) і дані втрачаються.

**Атомарність ілюзорна: 3 кроки замість 1**
*Чому несинхронізована операція запису ламається у багатопоточності*

| Елемент | Роль | Пояснення |
| :--- | :--- | :--- |
| `current = balance` | **1. READ** | читання з Heap |
| `current - amount` | **2. MODIFY** | локальна зміна |
| `balance = updated` | **3. WRITE** | запис у Heap |

> Якщо між READ і WRITE вклиниться інший потік, він перезапише або прочитає застаріле значення.

**Код:**
```java
public class BankAccount {
    private int balance = 1000; // спільний стан у Heap

    public void withdraw(int amount) {
        // Критична секція БЕЗ синхронізації:
        int current = balance;          // 1. READ
        int updated = current - amount; // 2. MODIFY
        balance = updated;              // 3. WRITE
    }
}
```

---

## 2. Типова помилка: втрачене оновлення (Lost Update)

Якщо два потоки одночасно намагаються зняти по 400 з рахунку, де є 1000, обидва можуть прочитати значення 1000 до того, як хтось встигне записати 600. У результаті обидва потоки обчислять 1000 - 400 = 600 і перезапишуть баланс одним і тим самим числом. Банк втратив 400 одиниць через відсутність взаємного виключення (mutual exclusion).

* **HEAP: BankAccount**: balance = 1000; після гонитви: 600 ❌
* **Thread T1**: read 1000; write 600
* **Thread T2**: read 1000; overwrite 600

**Код:**
```java
public class RaceDemo {
    public static void main(String[] args) throws InterruptedException {
        BankAccount acc = new BankAccount();
        Thread t1 = new Thread(() -> acc.withdraw(400), "T1");
        Thread t2 = new Thread(() -> acc.withdraw(400), "T2");
        t1.start();
        t2.start();
        t1.join();
        t2.join();
        // Очікуємо 200, але через race condition можемо отримати 600!
        System.out.println("Balance: " + acc.getBalance());
    }
}
```

---

## 3. Як виправити: synchronized-метод та монітор об'єкта

Ключове слово synchronized гарантує, що у критичну секцію одночасно увійде лише один потік, а всі інші чекатимуть на звільнення монітора (intrinsic lock). Для нестатичного методу монітором виступає сам об'єкт this. Окрім взаємного виключення, synchronized забезпечує видимість змін (happens-before): усе, що змінив перший потік перед виходом із блоку, гарантовано побачить наступний потік.

* **Thread T1**: тримає monitor(this); 1000 → 600
* **Thread T2**: BLOCKED; чекає звільнення
* **Monitor (this)**: лише 1 потік всередині; balance = 200 ✅

**Код:**
```java
public class SafeBankAccount {
    private int balance = 1000;

    // Монітор — сам екземпляр цього об'єкта (this)
    public synchronized void withdraw(int amount) {
        if (balance >= amount) {
            balance -= amount;
        }
    }

    public synchronized int getBalance() {
        return balance; // гарантує актуальне значення
    }
}
```

---

## 4. Блок synchronized на приватному lock-об'єкті

Синхронізація всього методу може тримати монітор занадто довго, наприклад під час логування чи підготовки даних. Краща практика — обгорнути у synchronized лише мінімальну критичну секцію та використовувати приватний фінальний об'єкт-замок (private final Object lock). Так зовнішній код не зможе випадково заблокувати ваш монітор, викликавши synchronized(account).

**Анатомія synchronized-блоку**
*Мінімізуємо критичну секцію та ізолюємо замок*

| Елемент | Роль | Пояснення |
| :--- | :--- | :--- |
| `private final Object lock` | **Ізольований монітор** | недоступний ззовні |
| `println(...)` | **Поза замком** | працює паралельно |
| `synchronized (lock)` | **Критична секція** | тільки спільний стан |

> Lock-об'єкт обов'язково має бути final, щоб посилання на нього ніколи не змінилося.

**Код:**
```java
public class AccountWithPrivateLock {
    private final Object lock = new Object(); // приватний монітор
    private int balance = 1000;

    public void withdraw(int amount) {
        System.out.println("Перевірка запиту..."); // поза замком!
        synchronized (lock) {
            if (balance >= amount) {
                balance -= amount;
            }
        }
    }
}
```

---

## 5. ReentrantLock: навіщо потрібна явна альтернатива

Вбудований synchronized простий і надійний, але він не дозволяє перевірити, чи замок вільний, або задати таймаут очікування. Клас ReentrantLock із пакета java.util.concurrent.locks дає розширений контроль: методи tryLock(), lockInterruptibly() та підтримку «чесної» черги (fairness). Слово Reentrant означає, що потік, який уже володіє замком, може повторно зайти в нього без самоблокування.

**Порівняння synchronized та ReentrantLock**
| Можливість | synchronized | ReentrantLock |
| :--- | :--- | :--- |
| Автоматичне звільнення при винятку | Так (JVM) | Ні (потрібен finally) |
| Спроба захопити без блокування (tryLock) | Ні | Так |
| Таймаут очікування та переривання | Ні | Так |
| Чесна черга (fair = true) | Ні | Так |

**Код:**
```java
import java.util.concurrent.locks.ReentrantLock;

public class ReentrantDemo {
    private final ReentrantLock lock = new ReentrantLock(true); // fair
    private int count = 0;

    public void safeIncrement() {
        lock.lock(); // явне захоплення замка
        try {
            count++;
        } finally {
            lock.unlock(); // обов'язкове звільнення!
        }
    }
}
```

---

## 6. Типова помилка: lock.unlock() без блоку finally

На відміну від synchronized, замок ReentrantLock не звільняється автоматично при виході з методу через виняток. Якщо викликати lock.unlock() у кінці методу без try/finally і всередині станеться помилка (наприклад, IllegalArgumentException), замок залишиться захопленим назавжди. Усі інші потоки зависнуть у вічному очікуванні, і сервіс просто перестане відповідати.

**Аварійний вихід без звільнення замка** (LIFO (Last In, First Out))
```text
[ throw IllegalArgumentException ] — пропускає рядок 8 (unlock) <-- TOP
[ lock.lock() ] — holdCount = 1 (НЕ звільнено!)
[ main() ] — перехоплює виняток
```
**Console Output:** `Exception: Сума має бути > 0 | Інші потоки назавжди BLOCKED`

**Код:**
```java
public void brokenTransfer(int amount) {
    lock.lock();
    // ПОМИЛКА: якщо кинеться виняток, unlock() ніколи не виконається!
    if (amount <= 0) {
        throw new IllegalArgumentException("Сума має бути > 0");
    }
    balance -= amount;
    lock.unlock(); // недосяжний рядок при помилці!
}
```

---

## 7. Як виправити: try / finally одразу після lock()

Правило для ReentrantLock просте й непорушне: викликайте lock.lock() безпосередньо перед блоком try, а lock.unlock() — усередині finally. Блок finally гарантовано виконається навіть при return або неперехопленому винятку. Не кладіть lock.lock() всередину try, бо якщо сама спроба захоплення впаде (наприклад, через interrupt), у finally ви отримаєте IllegalMonitorStateException.

**Безпечний вихід через finally** (LIFO (Last In, First Out))
```text
[ finally { lock.unlock(); } ] — holdCount = 0 — замок вільний! <-- TOP
[ try { ... } ] — виникає виняток
```
**Console Output:** `Замок успішно звільнено | Наступний потік може працювати`

**Код:**
```java
public void safeTransfer(int amount) {
    lock.lock(); // ЗАВЖДИ перед try
    try {
        if (amount <= 0) {
            throw new IllegalArgumentException("Сума має бути > 0");
        }
        balance -= amount;
    } finally {
        lock.unlock(); // гарантовано звільнить замок!
    }
}
```

---

## 8. Типова помилка: Deadlock (взаємне блокування)

Deadlock виникає, коли два потоки захоплюють два спільних замки у різному порядку: потік T1 тримає lockA і чекає на lockB, а потік T2 тримає lockB і чекає на lockA. Жоден із них не може просунутися далі й не відпустить свій замок. Програма не падає з помилкою, вона просто назавжди завмирає, що робить deadlock однією з найпідступніших проблем.

* **Thread T1**: тримає Lock(A); чекає Lock(B)
* **Thread T2**: тримає Lock(B); чекає Lock(A)

**Код:**
```java
public void transferDeadlock(Account from, Account to, int amount) {
    // T1 викликає transfer(A, B), а T2 одночасно — transfer(B, A)
    synchronized (from) {
        System.out.println(Thread.currentThread().getName() + " locked from");
        synchronized (to) { // ВЗАЄМНЕ ОЧІКУВАННЯ!
            from.debit(amount);
            to.credit(amount);
        }
    }
}
```

---

## 9. Як виправити Deadlock: глобальний порядок блокування

Найнадійніший спосіб запобігти deadlock — завжди захоплювати замки у строго визначеному однаковому порядку (Lock Ordering). Для банківських рахунків ми можемо порівнювати їхні унікальні id: спочатку блокуємо рахунок із меншим id, а потім — із більшим. Тоді і transfer(A, B), і transfer(B, A) спробують спершу захопити один і той самий замок, тому циклічне очікування стає неможливим.

* **Lock Ordering**: first = min(id); second = max(id)
* **T1 і T2**: обидва хочуть first; цикл неможливий ✅

**Код:**
```java
public void safeTransferOrdered(Account from, Account to, int amount) {
    // Визначаємо єдиний глобальний порядок за id:
    Account first = from.getId() < to.getId() ? from : to;
    Account second = from.getId() < to.getId() ? to : from;

    synchronized (first) {      // завжди спочатку менший id
        synchronized (second) { // потім більший id
            from.debit(amount);
            to.credit(amount);
        }
    }
}
```

---

## 10. Підсумок: що обирати на практиці

Для простих критичних секцій у більшості випадків достатньо synchronized на приватному final-об'єкті — він лаконічний і сам звільняє замок при помилках. Переходьте на ReentrantLock, коли потрібні tryLock() із таймаутом, переривання очікування або чесна черга. А для роботи з кількома ресурсами завжди фіксуйте єдиний порядок захоплення замків, щоб виключити deadlock.

**Шпаргалка вибору механізму синхронізації**
| Сценарій | Що обрати | Ключове правило |
| :--- | :--- | :--- |
| Звичайна критична секція | synchronized (lock) | Приватний final об'єкт |
| Потрібен таймаут / tryLock | ReentrantLock | Завжди unlock() у finally |
| Блокування 2+ об'єктів | Lock Ordering | Один порядок для всіх потоків |

**Код:**
```java
// 1. Простий випадок: synchronized на приватному lock
// 2. Потрібен tryLock / таймаут / fairness: ReentrantLock + finally
// 3. Кілька ресурсів: глобальний порядок блокування (Lock Ordering)
boolean acquired = false;
try {
    acquired = lock.tryLock(100, java.util.concurrent.TimeUnit.MILLISECONDS);
    if (acquired) {
        // безпечна робота з критичною секцією
    }
} finally {
    if (acquired) lock.unlock();
}
```

---

## Підсумок:

| № | Розділ | Короткий опис |
| :--- | :--- | :--- |
| 1 | **Що таке критична секція та Race Condition** | Критична секція — це фрагмент коду, який звертається до спільного змінного стану (наприклад, лічильника або балансу раху… |
| 2 | **Типова помилка: втрачене оновлення (Lost Update)** | Якщо два потоки одночасно намагаються зняти по 400 з рахунку, де є 1000, обидва можуть прочитати значення 1000 до того, … |
| 3 | **Як виправити: synchronized-метод та монітор об'єкта** | Ключове слово synchronized гарантує, що у критичну секцію одночасно увійде лише один потік, а всі інші чекатимуть на зві… |
| 4 | **Блок synchronized на приватному lock-об'єкті** | Синхронізація всього методу може тримати монітор занадто довго, наприклад під час логування чи підготовки даних. Краща п… |
| 5 | **ReentrantLock: навіщо потрібна явна альтернатива** | Вбудований synchronized простий і надійний, але він не дозволяє перевірити, чи замок вільний, або задати таймаут очікува… |
| 6 | **Типова помилка: lock.unlock() без блоку finally** | На відміну від synchronized, замок ReentrantLock не звільняється автоматично при виході з методу через виняток. Якщо вик… |
| 7 | **Як виправити: try / finally одразу після lock()** | Правило для ReentrantLock просте й непорушне: викликайте lock.lock() безпосередньо перед блоком try, а lock.unlock() — у… |
| 8 | **Типова помилка: Deadlock (взаємне блокування)** | Deadlock виникає, коли два потоки захоплюють два спільних замки у різному порядку: потік T1 тримає lockA і чекає на lock… |
| 9 | **Як виправити Deadlock: глобальний порядок блокування** | Найнадійніший спосіб запобігти deadlock — завжди захоплювати замки у строго визначеному однаковому порядку (Lock Orderin… |
| 10 | **Підсумок: що обирати на практиці** | Для простих критичних секцій у більшості випадків достатньо synchronized на приватному final-об'єкті — він лаконічний і … |

---


# Заняття 2.2. Синхронізація доступу до критичних секцій у Java: race condition, synchronized, ReentrantLock, блок finally та deadlock
---

## 1. Що таке критична секція та Race Condition

Критична секція — це фрагмент коду, який звертається до спільного змінного стану (наприклад, лічильника або балансу рахунку) з кількох потоків одночасно. Операція balance -= amount виглядає як один рядок, але на рівні JVM і CPU вона розбивається на три окремі дії: прочитати значення, змінити його та записати назад. Коли два потоки виконують ці дії впереміш, виникає стан гонитви (race condition) і дані втрачаються.

**Атомарність ілюзорна: 3 кроки замість 1**
*Чому несинхронізована операція запису ламається у багатопоточності*

| Елемент | Роль | Пояснення |
| :--- | :--- | :--- |
| `current = balance` | **1. READ** | читання з Heap |
| `current - amount` | **2. MODIFY** | локальна зміна |
| `balance = updated` | **3. WRITE** | запис у Heap |

> Якщо між READ і WRITE вклиниться інший потік, він перезапише або прочитає застаріле значення.

**Код:**
```java
public class BankAccount {
    private int balance = 1000; // спільний стан у Heap

    public void withdraw(int amount) {
        // Критична секція БЕЗ синхронізації:
        int current = balance;       // 1. READ
        int updated = current - amount; // 2. MODIFY
        balance = updated;           // 3. WRITE
    }
}
```

---

## 2. Типова помилка: втрачене оновлення (Lost Update)

Якщо два потоки одночасно намагаються зняти по 400 з рахунку, де є 1000, обидва можуть прочитати значення 1000 до того, як хтось встигне записати 600. У результаті обидва потоки обчислять 1000 - 400 = 600 і перезапишуть баланс одним і тим самим числом. Банк втратив 400 одиниць через відсутність взаємного виключення (mutual exclusion).

* **HEAP: BankAccount**: balance = 1000; після гонитви: 600 ❌
* **Thread T1**: read 1000; write 600
* **Thread T2**: read 1000; overwrite 600

**Код:**
```java
public class RaceDemo {
    public static void main(String[] args) throws InterruptedException {
        BankAccount acc = new BankAccount();
        Thread t1 = new Thread(() -> acc.withdraw(400), "T1");
        Thread t2 = new Thread(() -> acc.withdraw(400), "T2");
        t1.start();
        t2.start();
        t1.join();
        t2.join();
        // Очікуємо 200, але через race condition можемо отримати 600!
        System.out.println("Balance: " + acc.getBalance());
    }
}
```

---

## 3. Як виправити: synchronized-метод та монітор об'єкта

Ключове слово synchronized гарантує, що у критичну секцію одночасно увійде лише один потік, а всі інші чекатимуть на звільнення монітора (intrinsic lock). Для нестатичного методу монітором виступає сам об'єкт this. Окрім взаємного виключення, synchronized забезпечує видимість змін (happens-before): усе, що змінив перший потік перед виходом із блоку, гарантовано побачить наступний потік.

* **Thread T1**: тримає monitor(this); 1000 → 600
* **Thread T2**: BLOCKED; чекає звільнення
* **Monitor (this)**: лише 1 потік всередині; balance = 200 ✅

**Код:**
```java
public class SafeBankAccount {
    private int balance = 1000;

    // Монітор — сам екземпляр цього об'єкта (this)
    public synchronized void withdraw(int amount) {
        if (balance >= amount) {
            balance -= amount;
        }
    }

    public synchronized int getBalance() {
        return balance; // гарантує актуальне значення
    }
}
```

---

## 4. Блок synchronized на приватному lock-об'єкті

Синхронізація всього методу може тримати монітор занадто довго, наприклад під час логування чи підготовки даних. Краща практика — обгорнути у synchronized лише мінімальну критичну секцію та використовувати приватний фінальний об'єкт-замок (private final Object lock). Так зовнішній код не зможе випадково заблокувати ваш монітор, викликавши synchronized(account).

**Анатомія synchronized-блоку**
*Мінімізуємо критичну секцію та ізолюємо замок*

| Елемент | Роль | Пояснення |
| :--- | :--- | :--- |
| `private final Object lock` | **Ізольований монітор** | недоступний ззовні |
| `println(...)` | **Поза замком** | працює паралельно |
| `synchronized (lock)` | **Критична секція** | тільки спільний стан |

> Lock-об'єкт обов'язково має бути final, щоб посилання на нього ніколи не змінилося.

**Код:**
```java
public class AccountWithPrivateLock {
    private final Object lock = new Object(); // приватний монітор
    private int balance = 1000;

    public void withdraw(int amount) {
        System.out.println("Перевірка запиту..."); // поза замком!
        synchronized (lock) {
            if (balance >= amount) {
                balance -= amount;
            }
        }
    }
}
```

---

## 5. ReentrantLock: навіщо потрібна явна альтернатива

Вбудований synchronized простий і надійний, але він не дозволяє перевірити, чи замок вільний, або задати таймаут очікування. Клас ReentrantLock із пакета java.util.concurrent.locks дає розширений контроль: методи tryLock(), lockInterruptibly() та підтримку «чесної» черги (fairness). Слово Reentrant означає, що потік, який уже володіє замком, може повторно зайти в нього без самоблокування.

**Порівняння synchronized та ReentrantLock**
| Можливість | synchronized | ReentrantLock |
| :--- | :--- | :--- |
| Автоматичне звільнення при винятку | Так (JVM) | Ні (потрібен finally) |
| Спроба захопити без блокування (tryLock) | Ні | Так |
| Таймаут очікування та переривання | Ні | Так |
| Чесна черга (fair = true) | Ні | Так |

**Код:**
```java
import java.util.concurrent.locks.ReentrantLock;

public class ReentrantDemo {
    private final ReentrantLock lock = new ReentrantLock(true); // fair
    private int count = 0;

    public void safeIncrement() {
        lock.lock(); // явне захоплення замка
        try {
            count++;
        } finally {
            lock.unlock(); // обов'язкове звільнення!
        }
    }
}
```

---

## 6. Типова помилка: lock.unlock() без блоку finally

На відміну від synchronized, замок ReentrantLock не звільняється автоматично при виході з методу через виняток. Якщо викликати lock.unlock() у кінці методу без try/finally і всередині станеться помилка (наприклад, IllegalArgumentException), замок залишиться захопленим назавжди. Усі інші потоки зависнуть у вічному очікуванні, і сервіс просто перестане відповідати.

**Аварійний вихід без звільнення замка** (LIFO (Замок лишається зайнятим!))
```text
[ throw IllegalArgumentException ] — пропускає рядок 8 (unlock) <-- TOP
[ lock.lock() ] — holdCount = 1 (НЕ звільнено!)
[ main() ] — перехоплює виняток
```
**Console Output:** `Exception: Сума має бути > 0 | Інші потоки назавжди BLOCKED`

**Код:**
```java
public void brokenTransfer(int amount) {
    lock.lock();
    // ПОМИЛКА: якщо кинеться виняток, unlock() ніколи не виконається!
    if (amount <= 0) {
        throw new IllegalArgumentException("Сума має бути > 0");
    }
    balance -= amount;
    lock.unlock(); // недосяжний рядок при помилці!
}
```

---

## 7. Як виправити: try / finally одразу після lock()

Правило для ReentrantLock просте й непорушне: викликайте lock.lock() безпосередньо перед блоком try, а lock.unlock() — усередині finally. Блок finally гарантовано виконається навіть при return або неперехопленому винятку. Не кладіть lock.lock() всередину try, бо якщо сама спроба захоплення впаде (наприклад, через interrupt), у finally ви отримаєте IllegalMonitorStateException.

**Безпечний вихід через finally** (LIFO (Замок гарантовано звільнено))
```text
[ finally { lock.unlock(); } ] — holdCount = 0 — замок вільний! <-- TOP
[ try { ... } ] — виникає виняток
```
**Console Output:** `Замок успішно звільнено | Наступний потік може працювати`

**Код:**
```java
public void safeTransfer(int amount) {
    lock.lock(); // ЗАВЖДИ перед try
    try {
        if (amount <= 0) {
            throw new IllegalArgumentException("Сума має бути > 0");
        }
        balance -= amount;
    } finally {
        lock.unlock(); // гарантовано звільнить замок!
    }
}
```

---

## 8. Типова помилка: Deadlock (взаємне блокування)

Deadlock виникає, коли два потоки захоплюють два спільних замки у різному порядку: потік T1 тримає lockA і чекає на lockB, а потік T2 тримає lockB і чекає на lockA. Жоден із них не може просунутися далі й не відпустить свій замок. Програма не падає з помилкою, вона просто назавжди завмирає, що робить deadlock однією з найпідступніших проблем.

* **Thread T1**: тримає Lock(A); чекає Lock(B)
* **Thread T2**: тримає Lock(B); чекає Lock(A)

**Код:**
```java
public void transferDeadlock(Account from, Account to, int amount) {
    // T1 викликає transfer(A, B), а T2 одночасно — transfer(B, A)
    synchronized (from) {
        System.out.println(Thread.currentThread().getName() + " locked from");
        synchronized (to) { // ВЗАЄМНЕ ОЧІКУВАННЯ!
            from.debit(amount);
            to.credit(amount);
        }
    }
}
```

---

## 9. Як виправити Deadlock: глобальний порядок блокування

Найнадійніший спосіб запобігти deadlock — завжди захоплювати замки у строго визначеному однаковому порядку (Lock Ordering). Для банківських рахунків ми можемо порівнювати їхні унікальні id: спочатку блокуємо рахунок із меншим id, а потім — із більшим. Тоді і transfer(A, B), і transfer(B, A) спробують спершу захопити один і той самий замок, тому циклічне очікування стає неможливим.

* **Lock Ordering**: first = min(id); second = max(id)
* **T1 і T2**: обидва хочуть first; цикл неможливий ✅

**Код:**
```java
public void safeTransferOrdered(Account from, Account to, int amount) {
    // Визначаємо єдиний глобальний порядок за id:
    Account first = from.getId() < to.getId() ? from : to;
    Account second = from.getId() < to.getId() ? to : from;

    synchronized (first) {      // завжди спочатку менший id
        synchronized (second) { // потім більший id
            from.debit(amount);
            to.credit(amount);
        }
    }
}
```

---

## 10. Підсумок: що обирати на практиці

Для простих критичних секцій у більшості випадків достатньо synchronized на приватному final-об'єкті — він лаконічний і сам звільняє замок при помилках. Переходьте на ReentrantLock, коли потрібні tryLock() із таймаутом, переривання очікування або чесна черга. А для роботи з кількома ресурсами завжди фіксуйте єдиний порядок захоплення замків, щоб виключити deadlock.

**Шпаргалка вибору механізму синхронізації**
| Сценарій | Що обрати | Ключове правило |
| :--- | :--- | :--- |
| Звичайна критична секція | synchronized (lock) | Приватний final об'єкт |
| Потрібен таймаут / tryLock | ReentrantLock | Завжди unlock() у finally |
| Блокування 2+ об'єктів | Lock Ordering | Один порядок для всіх потоків |

**Код:**
```java
// 1. Простий випадок: synchronized на приватному lock
// 2. Потрібен tryLock / таймаут / fairness: ReentrantLock + finally
// 3. Кілька ресурсів: глобальний порядок блокування (Lock Ordering)
boolean acquired = false;
try {
    acquired = lock.tryLock(100, java.util.concurrent.TimeUnit.MILLISECONDS);
    if (acquired) {
        // безпечна робота з критичною секцією
    }
} finally {
    if (acquired) lock.unlock();
}
```

---

## Підсумок:

| № | Розділ | Короткий опис |
| :--- | :--- | :--- |
| 1 | **Що таке критична секція та Race Condition** | Критична секція — це фрагмент коду, який звертається до спільного змінного стану (наприклад, лічильника або балансу раху… |
| 2 | **Типова помилка: втрачене оновлення (Lost Update)** | Якщо два потоки одночасно намагаються зняти по 400 з рахунку, де є 1000, обидва можуть прочитати значення 1000 до того, … |
| 3 | **Як виправити: synchronized-метод та монітор об'єкта** | Ключове слово synchronized гарантує, що у критичну секцію одночасно увійде лише один потік, а всі інші чекатимуть на зві… |
| 4 | **Блок synchronized на приватному lock-об'єкті** | Синхронізація всього методу може тримати монітор занадто довго, наприклад під час логування чи підготовки даних. Краща п… |
| 5 | **ReentrantLock: навіщо потрібна явна альтернатива** | Вбудований synchronized простий і надійний, але він не дозволяє перевірити, чи замок вільний, або задати таймаут очікува… |
| 6 | **Типова помилка: lock.unlock() без блоку finally** | На відміну від synchronized, замок ReentrantLock не звільняється автоматично при виході з методу через виняток. Якщо вик… |
| 7 | **Як виправити: try / finally одразу після lock()** | Правило для ReentrantLock просте й непорушне: викликайте lock.lock() безпосередньо перед блоком try, а lock.unlock() — у… |
| 8 | **Типова помилка: Deadlock (взаємне блокування)** | Deadlock виникає, коли два потоки захоплюють два спільних замки у різному порядку: потік T1 тримає lockA і чекає на lock… |
| 9 | **Як виправити Deadlock: глобальний порядок блокування** | Найнадійніший спосіб запобігти deadlock — завжди захоплювати замки у строго визначеному однаковому порядку (Lock Orderin… |
| 10 | **Підсумок: що обирати на практиці** | Для простих критичних секцій у більшості випадків достатньо synchronized на приватному final-об'єкті — він лаконічний і … |

---


# Заняття 2.3. Реалізація патерну Producer/Consumer у Java: wait()/notifyAll(), BlockingQueue та основні методи класу Thread
---

## 1. Ідея патерну Producer / Consumer

Патерн Producer/Consumer розділяє виробників даних (Producer) і споживачів (Consumer) за допомогою спільного буфера обмеженого розміру. Якщо буфер повний, Producer має зупинитися й зачекати, доки з'явиться вільне місце. Якщо буфер порожній, Consumer чекає на появу нового елемента. Такий підхід вирівнює швидкість роботи потоків і захищає пам'ять від переповнення.

* **Producer**: створює дані; чекає якщо FULL
* **SharedBuffer**: Queue<T>; capacity = N
* **Consumer**: обробляє дані; чекає якщо EMPTY

**Код:**
```java
import java.util.LinkedList;
import java.util.Queue;

public class SharedBuffer<T> {
    private final Queue<T> queue = new LinkedList<>(); // спільний буфер
    private final int capacity; // максимальний розмір

    public SharedBuffer(int capacity) {
        this.capacity = capacity;
    }
}
```

---

## 2. Як працюють wait() та notifyAll() на моніторі

Методи wait(), notify() і notifyAll() належать класу Object і можуть викликатися лише всередині synchronized-блоку на тому самому об'єкті-моніторі. Коли потік викликає wait(), він миттєво відпускає монітор і переходить у стан WAITING у черзі очікування (wait set). Інший потік, змінивши стан буфера, викликає notifyAll(), щоб розбудити всі потоки, які чекають, аби вони знову поборолися за монітор.

**Анатомія wait() та notifyAll()**
*Координація потоків через один монітор*

| Елемент | Роль | Пояснення |
| :--- | :--- | :--- |
| `synchronized` | **Обов'язковий замок ★** | без нього — IllegalMonitorStateException |
| `wait()` | **Відпустити і спати** | потік іде у wait set |
| `notifyAll()` | **Розбудити всіх** | безпечніше за notify() |

> notify() будить лише один випадковий потік, що при кількох Producer/Consumer може спричинити deadlock.

**Код:**
```java
public synchronized void put(T item) throws InterruptedException {
    while (queue.size() == capacity) {
        wait(); // відпускає монітор (this) і засинає
    }
    queue.add(item);
    notifyAll(); // будить усі потоки у wait set
}

public synchronized T take() throws InterruptedException {
    while (queue.isEmpty()) {
        wait(); // чекаємо, поки Producer додасть елемент
    }
    T item = queue.remove();
    notifyAll(); // сигналізуємо, що з'явилося місце
    return item;
}
```

---

## 3. Типова помилка: if замість while (spurious wakeup)

Потік може прокинутися з wait() навіть тоді, коли ніхто не викликав notifyAll() — це називається хибним пробудженням (spurious wakeup) на рівні ОС і JVM. Крім того, якщо прокинулися два споживачі одночасно, перший забере останній елемент із черги, а другий, перевіривши умову через if лише один раз, викличе queue.remove() на порожній черзі й отримає NoSuchElementException.

* **Consumer 2**: прокинувся (spurious); НЕ перевірив isEmpty()
* **queue.remove()**: черга вже порожня!; NoSuchElementException ❌

**Код:**
```java
public synchronized T brokenTake() throws InterruptedException {
    // ПОМИЛКА: перевірка умови через if замість while!
    if (queue.isEmpty()) {
        wait(); // після spurious wakeup піде далі без перевірки!
    }
    // Може впасти з NoSuchElementException на порожній черзі!
    return queue.remove();
}
```

---

## 4. Як виправити: завжди while навколо wait()

Замініть if на while — це золотий стандарт Java-багатопоточності. Щоразу, коли потік прокидається від notifyAll() або випадкового spurious wakeup і знову отримує монітор, він повторно перевіряє умову queue.isEmpty(). Якщо черга все ще порожня, потік просто повертається у wait() і не зламає інваріант програми.

* **while (isEmpty())**: повторна перевірка; після кожного wakeup
* **queue.remove()**: елемент гарантовано є; notifyAll() ✅

**Код:**
```java
public synchronized T safeTake() throws InterruptedException {
    // ПРАВИЛЬНО: повторна перевірка умови у циклі while
    while (queue.isEmpty()) {
        wait(); // безпечно при spurious wakeup і кількох Consumer
    }
    T item = queue.remove();
    notifyAll(); // будимо Producer, бо звільнилося місце
    return item;
}
```

---

## 5. Безпечна заміна: інтерфейс BlockingQueue

У реальному продакшн-коді майже ніколи не пишуть wait()/notifyAll() вручну для Producer/Consumer. Замість цього використовують готову потокобезпечну чергу BlockingQueue (наприклад, ArrayBlockingQueue або LinkedBlockingQueue) із пакета java.util.concurrent. Методи put() і take() уже містять усередині правильні цикли очікування, замки та захист від spurious wakeup.

**Ручний wait()/notifyAll() vs BlockingQueue**
| Критерій | wait() / notifyAll() | BlockingQueue |
| :--- | :--- | :--- |
| Кількість коду | 15–25 рядків + синхронізація | 2 рядки: put() / take() |
| Ризик spurious wakeup / if | Високий при помилці | Відсутній |
| Підтримка таймаутів | Потрібні складні розрахунки | offer(e, time, unit) / poll(...) |
| Коли використовувати | Навчання, низькорівневі примітиви | 99% реальних задач |

**Код:**
```java
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

public class ModernProducerConsumer {
    private final BlockingQueue<String> queue = new ArrayBlockingQueue<>(10);

    public void produce(String task) throws InterruptedException {
        queue.put(task); // автоматично чекає, якщо черга повна
    }

    public String consume() throws InterruptedException {
        return queue.take(); // автоматично чекає, якщо черга порожня
    }
}
```

---

## 6. Методи BlockingQueue: поведінка при межах

BlockingQueue пропонує різні набори методів залежно від того, як ви хочете реагувати на заповнену або порожню чергу. put()/take() блокують потік назавжди, доки не з'явиться місце чи елемент. Якщо зависати не можна, використовуйте offer()/poll() із таймаутом, які повернуть false або null, якщо час очікування вичерпався.

**Операції BlockingQueue**
| Дія | Блокується | З таймаутом | Одразу (кидає виняток) |
| :--- | :--- | :--- | :--- |
| Вставити | put(e) | offer(e, t, u) | add(e) |
| Забрати | take() | poll(t, u) | remove() |
| Переглянути | — | — | element() |

**Код:**
```java
import java.util.concurrent.TimeUnit;

public boolean tryProduceWithTimeout(String task) throws InterruptedException {
    // Чекає не довше 500 мс, потім повертає false замість зависання
    return queue.offer(task, 500, TimeUnit.MILLISECONDS);
}

public String tryConsumeWithTimeout() throws InterruptedException {
    // Поверне null, якщо за 500 мс нічого не з'явилося
    return queue.poll(500, TimeUnit.MILLISECONDS);
}
```

---

## 7. Основні методи класу Thread: огляд

Щоб керувати життєвим циклом потоків Producer і Consumer, важливо знати базові методи класу Thread. start() створює новий потік ОС і запускає в ньому run(). join() змушує поточний потік дочекатися завершення іншого. sleep(ms) тимчасово призупиняє виконання потоку, але НЕ відпускає захоплені монітори.

**Ключові методи класу Thread**
| Метод | Що робить | Важливий нюанс |
| :--- | :--- | :--- |
| start() | Запускає новий потік виконання | Викликається лише один раз |
| join() | Чекає завершення іншого потоку | Кидає InterruptedException |
| sleep(ms) | Призупиняє поточний потік | НЕ звільняє synchronized-замок |
| interrupt() | Встановлює сигнал переривання | Коректний спосіб зупинки потоку |

**Код:**
```java
Thread worker = new Thread(() -> {
    try {
        Thread.sleep(200); // пауза 200 мс (замок НЕ відпускає!)
        System.out.println("Потік: " + Thread.currentThread().getName());
    } catch (InterruptedException e) {
        Thread.currentThread().interrupt(); // відновлюємо прапорець переривання
    }
}, "Consumer-1");

worker.start(); // запускає новий потік (не run()!)
worker.join();  // main чекає, поки Consumer-1 завершиться
```

---

## 8. Типова помилка: виклик run() замість start()

Початківці часто плутають worker.run() і worker.start(). Якщо викликати run() напряму, новий потік взагалі не створюється — код виконається синхронно у поточному потоці (наприклад, у main). Програма працюватиме послідовно без жодної багатопоточності, і це легко не помітити без перевірки Thread.currentThread().getName().

**Помилковий виклик t.run() у потоці main** (LIFO (Last In, First Out))
```text
[ t.run() ] — виконується у ТОМУ Ж потоці main ❌ <-- TOP
[ main() ] — потік main
```
**Console Output:** `Running in: main`

**Код:**
```java
Thread t = new Thread(() -> {
    // Виведе "main", а НЕ "Worker"!
    System.out.println("Running in: " + Thread.currentThread().getName());
}, "Worker");

t.run(); // ПОМИЛКА: це звичайний виклик методу в потоці main!
```

---

## 9. Як виправити: start(), коректна зупинка через interrupt()

Завжди запускайте потік через start(), а для коректної зупинки нескінченного циклу Consumer використовуйте прапорець переривання isInterrupted() та метод interrupt(). Заборонений застарілий метод stop() миттєво обриває потік і може залишити спільні дані пошкодженими. Перехопивши InterruptedException, відновлюйте прапорець через Thread.currentThread().interrupt(), якщо ви не виходите з циклу одразу.

**Правильний життєвий цикл потоку** (LIFO (Last In, First Out))
```text
[ catch (InterruptedException) ] — відновлює статус і робить break <-- TOP
[ Consumer-OK: while ] — перевіряє isInterrupted()
[ main() ] — викликає consumer.start()
```
**Console Output:** `Потік Consumer-OK коректно завершено`

**Код:**
```java
Thread consumer = new Thread(() -> {
    while (!Thread.currentThread().isInterrupted()) {
        try {
            String task = queue.take(); // чекає елемент
            System.out.println("Оброблено: " + task);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); // відновлюємо прапорець
            break; // коректно завершуємо роботу
        }
    }
}, "Consumer-OK");
consumer.start(); // запускає окремий потік!
// consumer.interrupt(); // сигнал для плавної зупинки
```

---

## Підсумок:

| № | Розділ | Короткий опис |
| :--- | :--- | :--- |
| 1 | **Ідея патерну Producer / Consumer** | Патерн Producer/Consumer розділяє виробників даних (Producer) і споживачів (Consumer) за допомогою спільного буфера обме… |
| 2 | **Як працюють wait() та notifyAll() на моніторі** | Методи wait(), notify() і notifyAll() належать класу Object і можуть викликатися лише всередині synchronized-блоку на то… |
| 3 | **Типова помилка: if замість while (spurious wakeup)** | Потік може прокинутися з wait() навіть тоді, коли ніхто не викликав notifyAll() — це називається хибним пробудженням (sp… |
| 4 | **Як виправити: завжди while навколо wait()** | Замініть if на while — це золотий стандарт Java-багатопоточності. Щоразу, коли потік прокидається від notifyAll() або ви… |
| 5 | **Безпечна заміна: інтерфейс BlockingQueue** | У реальному продакшн-коді майже ніколи не пишуть wait()/notifyAll() вручну для Producer/Consumer. Замість цього використ… |
| 6 | **Методи BlockingQueue: поведінка при межах** | BlockingQueue пропонує різні набори методів залежно від того, як ви хочете реагувати на заповнену або порожню чергу. put… |
| 7 | **Основні методи класу Thread: огляд** | Щоб керувати життєвим циклом потоків Producer і Consumer, важливо знати базові методи класу Thread. start() створює нови… |
| 8 | **Типова помилка: виклик run() замість start()** | Початківці часто плутають worker.run() і worker.start(). Якщо викликати run() напряму, новий потік взагалі не створюєтьс… |
| 9 | **Як виправити: start(), коректна зупинка через interrupt()** | Завжди запускайте потік через start(), а для коректної зупинки нескінченного циклу Consumer використовуйте прапорець пер… |

---


# Заняття 2.4. Семафори та м’ютекси у Java: Mutex, ReentrantLock vs Semaphore, permits, пул ресурсів і витік дозволів
---

## 1. Що таке Mutex (Mutual Exclusion) та приклад у Java

М’ютекс (Mutex — скорочення від Mutual Exclusion) — це механізм блокування, який гарантує, що в критичній секції одночасно перебуває лише один потік. У Java роль м’ютекса виконують монітор synchronized або явний замок ReentrantLock. Ключова властивість м’ютекса — поняття «власника» (ownership): відпустити замок має право лише той самий потік, який його захопив.

**Анатомія Mutex на базі ReentrantLock**
*Суворе правило: 1 замок — 1 потік-власник*

| Елемент | Роль | Пояснення |
| :--- | :--- | :--- |
| `mutex.lock()` | **Захоплення** | інші потоки чекають |
| `count++` | **Критична секція** | взаємне виключення |
| `mutex.unlock()` | **Звільнення** | тільки потік-власник |

> Якщо інший потік спробує викликати mutex.unlock(), JVM кине IllegalMonitorStateException.

**Код:**
```java
import java.util.concurrent.locks.ReentrantLock;

public class MutexCounter {
    private final ReentrantLock mutex = new ReentrantLock(); // 1 власник
    private int count = 0;

    public void increment() {
        mutex.lock(); // захоплення м'ютекса
        try {
            count++; // критична секція для 1 потоку
        } finally {
            mutex.unlock(); // відпустити може лише потік-власник
        }
    }
}
```

---

## 2. Semaphore та лічильник permits

Семафор (Semaphore) із пакета java.util.concurrent керує не правом власності, а лічильником вільних дозволів (permits). Метод acquire() зменшує лічильник на 1 (або блокує потік, якщо permits == 0), а release() збільшує його на 1. Це ідеальний інструмент для обмеження одночасного доступу до пулу з N ресурсів, наприклад з’єднань із базою даних або HTTP-клієнтів.

* **T1, T2, T3**: тримають permits; працюють з БД ✅
* **Semaphore(3)**: вільних permits: 0; черга очікування
* **Thread T4**: WAITING; чекає release()

**Код:**
```java
import java.util.concurrent.Semaphore;

public class ConnectionPoolLimiter {
    // Дозволяємо одночасно не більше 3 потоків
    private final Semaphore semaphore = new Semaphore(3);

    public void queryDatabase(String sql) throws InterruptedException {
        semaphore.acquire(); // permits: -1 (чекає, якщо 0)
        try {
            System.out.println("Виконую запит: " + sql);
        } finally {
            semaphore.release(); // permits: +1 (повертає дозвіл)
        }
    }
}
```

---

## 3. Відмінність Mutex / ReentrantLock від Semaphore

Головна різниця між Mutex/ReentrantLock і Semaphore — це концепція власності та реентерабельності. ReentrantLock належить конкретному потоку: лише він може його звільнити і може повторно заходити в нього без блокування. Semaphore не має власника: будь-який потік може викликати release() і навіть збільшити кількість дозволів понад початкову, якщо не контролювати виклики.

**Порівняння Mutex / ReentrantLock та Semaphore**
| Властивість | Mutex / ReentrantLock | Semaphore |
| :--- | :--- | :--- |
| Кількість потоків у секції | Завжди 1 | До N (кількість permits) |
| Власник замка (Ownership) | Є (тільки потік-власник) | Немає (будь-який потік) |
| Повторний вхід (Reentrant) | Так (лічильник holdCount) | Ні (ризик self-deadlock) |
| Типове призначення | Захист спільних даних | Обмеження доступу до пулу ресурсів |

**Код:**
```java
// ReentrantLock (Mutex): лише власник може розблокувати
ReentrantLock lock = new ReentrantLock();
lock.lock();   // holdCount = 1
lock.lock();   // holdCount = 2 (reentrant!)
lock.unlock(); // holdCount = 1
lock.unlock(); // holdCount = 0 (вільний)

// Semaphore(1): НЕ є реентерабельним!
Semaphore sem = new Semaphore(1);
sem.acquire(); // permits = 0
// sem.acquire(); // DEADLOCK навіть у тому ж потоці!
```

---

## 4. Обмеження доступу до пулу ресурсів (tryAcquire)

Коли ви працюєте з пулом ресурсів (наприклад, 3 одночасні завантаження файлів), іноді краще швидко відмовити користувачеві, ніж тримати потік у черзі вічно. Метод tryAcquire() із таймаутом перевіряє наявність вільного дозволу: якщо за вказаний час дозвіл не з'явився, він повертає false. Не забудьте викликати release() лише тоді, коли дозвіл справді було отримано.

**Безпечний tryAcquire() із таймаутом**
*Захист пулу ресурсів від перевантаження*

| Елемент | Роль | Пояснення |
| :--- | :--- | :--- |
| `tryAcquire(2, SECONDS)` | **Таймаут** | не блокує назавжди |
| `if (!acquired) return false` | **Швидка відмова** | release() НЕ викликаємо |
| `finally { release(); }` | **Повернення дозволу** | тільки після успіху |

> Якщо викликати release() при acquired == false, ви штучно збільшите permits понад ліміт!

**Код:**
```java
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

public boolean downloadWithLimit(String url) throws InterruptedException {
    boolean acquired = semaphore.tryAcquire(2, TimeUnit.SECONDS);
    if (!acquired) {
        return false; // сервер перевантажений, не чекаємо вічно
    }
    try {
        System.out.println("Завантажую: " + url);
        return true;
    } finally {
        semaphore.release(); // викликається ЛИШЕ якщо acquired == true
    }
}
```

---

## 5. Типова помилка: витік дозволів (Permit Leak)

Якщо викликати semaphore.release() у кінці методу без блоку finally, будь-який виняток усередині роботи з ресурсом призведе до витоку дозволу (permit leak). Лічильник permits зменшився на 1 при acquire(), але ніколи не повернувся назад. Після кількох таких помилок permits впаде до 0, і вся система назавжди зависне.

**Витік дозволів без finally** (LIFO (Last In, First Out))
```text
[ throw IllegalArgumentException ] — пропускає рядок 8 (release) <-- TOP
[ semaphore.acquire() ] — permits: 3 → 2
```
**Console Output:** `Permit втрачено назавжди! | Після 3 помилок permits == 0 → зависання`

**Код:**
```java
public void brokenUseResource(String task) throws InterruptedException {
    semaphore.acquire(); // permits зменшився на 1
    if (task == null) {
        // ПОМИЛКА: вихід через виняток ДО release()!
        throw new IllegalArgumentException("task is null");
    }
    System.out.println("Processing: " + task);
    semaphore.release(); // недосяжно при помилці → витік дозволу!
}
```

---

## 6. Як виправити: acquire() перед try, release() у finally

Правило для Semaphore ідентичне правилу для ReentrantLock: завжди викликайте acquire() безпосередньо перед блоком try, а release() — всередині finally. Якщо ж ви використовуєте tryAcquire(), поміщайте його в перевірку перед try, щоб гарантувати симетрію: рівно один release() на кожен успішний acquire().

**Гарантоване повернення дозволу через finally** (LIFO (Last In, First Out))
```text
[ finally { semaphore.release(); } ] — permits повернуто ✅ <-- TOP
[ try { ... } ] — виникає виняток
```
**Console Output:** `Витоку дозволів немає | Пул ресурсів залишається доступним`

**Код:**
```java
public void safeUseResource(String task) throws InterruptedException {
    semaphore.acquire(); // ЗАВЖДИ перед блоком try
    try {
        if (task == null) {
            throw new IllegalArgumentException("task is null");
        }
        System.out.println("Processing: " + task);
    } finally {
        semaphore.release(); // гарантовано повертає дозвіл!
    }
}
```

---

## Підсумок:

| № | Розділ | Короткий опис |
| :--- | :--- | :--- |
| 1 | **Що таке Mutex (Mutual Exclusion) та приклад у Java** | М’ютекс (Mutex — скорочення від Mutual Exclusion) — це механізм блокування, який гарантує, що в критичній секції одночас… |
| 2 | **Semaphore та лічильник permits** | Семафор (Semaphore) із пакета java.util.concurrent керує не правом власності, а лічильником вільних дозволів (permits). … |
| 3 | **Відмінність Mutex / ReentrantLock від Semaphore** | Головна різниця між Mutex/ReentrantLock і Semaphore — це концепція власності та реентерабельності. ReentrantLock належит… |
| 4 | **Обмеження доступу до пулу ресурсів (tryAcquire)** | Коли ви працюєте з пулом ресурсів (наприклад, 3 одночасні завантаження файлів), іноді краще швидко відмовити користуваче… |
| 5 | **Типова помилка: витік дозволів (Permit Leak)** | Якщо викликати semaphore.release() у кінці методу без блоку finally, будь-який виняток усередині роботи з ресурсом призв… |
| 6 | **Як виправити: acquire() перед try, release() у finally** | Правило для Semaphore ідентичне правилу для ReentrantLock: завжди викликайте acquire() безпосередньо перед блоком try, а… |

---


# Заняття 2.5. Бар’єри та лічильники у Java: одноразовий CountDownLatch, циклічний CyclicBarrier, їхні відмінності та типові сценарії використання
---

## 1. Що таке CountDownLatch та принцип його роботи

CountDownLatch — це одноразовий лічильник синхронізації, який змушує один або кілька потоків чекати, доки інші потоки не завершать певну кількість операцій. При створенні задається початкове значення N: робочі потоки викликають countDown(), зменшуючи лічильник на 1 (без блокування себе), а потоки-очікувачі викликають await(). Щойно лічильник досягає 0, «засувка» відкривається назавжди й усі потоки, які чекали, продовжують роботу.

**Анатомія CountDownLatch(3)**
*Одноразове очікування завершення N подій*

| Елемент | Роль | Пояснення |
| :--- | :--- | :--- |
| `new CountDownLatch(3)` | **Ініціалізація** | початковий лічильник N = 3 |
| `latch.countDown()` | **Сигнал завершення** | не блокує потік-виконавець |
| `latch.await()` | **Очікування** | блокує до N == 0 |

> CountDownLatch неможливо скинути назад у 3: після досягнення 0 усі наступні await() проходять миттєво.

**Код:**
```java
import java.util.concurrent.CountDownLatch;

public class ServiceStartup {
    public static void main(String[] args) throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(3); // чекаємо 3 сервіси
        for (int i = 1; i <= 3; i++) {
            int id = i;
            new Thread(() -> {
                System.out.println("Сервіс " + id + " готовий");
                latch.countDown(); // зменшує лічильник: 3 → 2 → 1 → 0
            }).start();
        }
        latch.await(); // main блокується, доки лічильник не стане 0
        System.out.println("Усі сервіси запущено. Старт додатку!");
    }
}
```

---

## 2. Типова помилка CountDownLatch: забутий countDown() при винятку

Якщо викликати latch.countDown() у кінці робочого методу без блоку finally, будь-яка помилка чи виняток перерве потік до декремента лічильника. У результаті значення назавжди застрягне на 1 або 2, і головний потік повисне на latch.await() навічно. Це одна з найпоширеніших причин зависання багатопоточних тестів та ініціалізації сервісів.

**Зависання на latch.await()** (LIFO (Last In, First Out))
```text
[ worker: throw RuntimeException ] — пропускає рядок 7 (countDown) <-- TOP
[ main: latch.await() ] — чекає count == 0 (зараз 1)
```
**Console Output:** `RuntimeException: БД недоступна | main завис на latch.await() ❌`

**Код:**
```java
new Thread(() -> {
    System.out.println("Підключаюсь до БД...");
    if (true) {
        // ПОМИЛКА: виняток перериває потік ДО countDown()!
        throw new RuntimeException("БД недоступна");
    }
    latch.countDown(); // недосяжний рядок → await() зависне назавжди!
}).start();
latch.await(); // вічне очікування без таймауту!
```

---

## 3. Як виправити: countDown() у finally + await() із таймаутом

Завжди розміщуйте latch.countDown() у блоці finally, щоб гарантувати зменшення лічильника навіть при збої. Крім того, у продакшн-коді використовуйте перевантажений метод await(timeout, unit), який повертає boolean: якщо за відведений час усі потоки не встигли, ви зможете коректно обробити таймаут і залогувати проблему.

**Гарантований countDown() через finally** (LIFO (Last In, First Out))
```text
[ main: await(5, SECONDS) ] — отримує керування вчасно <-- TOP
[ worker: finally ] — latch.countDown() виконано ✅
```
**Console Output:** `Лічильник успішно дійшов до 0 | Програма не зависла`

**Код:**
```java
new Thread(() -> {
    try {
        System.out.println("Підключаюсь до БД...");
        throw new RuntimeException("БД недоступна");
    } finally {
        latch.countDown(); // ГАРАНТОВАНО зменшить лічильник!
    }
}).start();

boolean ready = latch.await(5, java.util.concurrent.TimeUnit.SECONDS);
if (!ready) {
    System.out.println("Не всі сервіси встигли за 5 секунд!");
}
```

---

## 4. Що таке CyclicBarrier та принцип його роботи

CyclicBarrier — це циклічний бар’єр, біля якого група з N потоків чекає один на одного. Кожен потік викликає barrier.await() і зупиняється, доки не прийдуть усі N учасників. Щойно останній потік досягає бар’єра, виконується необов’язкова фінальна дія (barrier action), бар’єр автоматично скидається на початковий стан, і всі потоки одночасно рухаються до наступної фази.

* **Фаза 1**: T1, T2, T3 працюють; barrier.await()
* **CyclicBarrier(3)**: усі 3 на місці!; виконує barrierAction
* **Фаза 2 (повтор)**: лічильник скинуто; усі рухаються далі ✅

**Код:**
```java
import java.util.concurrent.CyclicBarrier;

public class PhasedSimulation {
    public static void main(String[] args) {
        CyclicBarrier barrier = new CyclicBarrier(3, () ->
            System.out.println("=== Усі 3 потоки завершили фазу ===")
        );
        for (int i = 1; i <= 3; i++) {
            int id = i;
            new Thread(() -> {
                try {
                    System.out.println("Потік " + id + ": фаза 1");
                    barrier.await(); // чекає, поки дійдуть усі 3
                    System.out.println("Потік " + id + ": фаза 2");
                    barrier.await(); // той самий бар'єр використовується повторно!
                } catch (Exception e) { e.printStackTrace(); }
            }).start();
        }
    }
}
```

---

## 5. Типова помилка: перевикористання CountDownLatch замість CyclicBarrier

CountDownLatch — це строго одноразовий лічильник (one-shot): він не має методу reset(), і щойно його внутрішній стан стає 0, ворота залишаються відкритими назавжди. У циклі з кількома раундами перша фаза відпрацює коректно, але вже на другій ітерації виклики latch.await() повертатимуться миттєво, не чекаючи на жоден потік. У результаті найшвидший потік пролетить уперед і почне читати або перезаписувати дані, які інші потоки ще не встигли оновити в попередній фазі — виникне класичний стан гонитви (race condition). Натомість CyclicBarrier після прибуття останнього потоку автоматично відновлює свій лічильник до початкового значення (parties), тому гарантує синхронізацію в кожному новому раунді без створення нових об'єктів.

* **Раунд 1 (Latch)**: count: 3 → 2 → 1 → 0; await() чекає всіх 3-х; ворота відкрито
* **Раунд 2 (ПОМИЛКА)**: count == 0 (назавжди); countDown() нічого не робить; await() НЕ чекає ❌
* **CyclicBarrier (OK)**: Раунд 1: 3 → 0 → reset(3); Раунд 2: знову чекає 3-х; порядок фаз збережено ✅

**Код:**
```java
import java.util.concurrent.*;

// ❌ ПОГАНО: один CountDownLatch на 2 раунди
CountDownLatch latch = new CountDownLatch(3);
for (int round = 1; round <= 2; round++) {
    System.out.println("Раунд " + round + " завершено (потік " + Thread.currentThread().getName() + ")");
    latch.countDown(); // У раунді 2 лічильник УЖЕ 0 — виклик ігнорується!
    latch.await();     // У раунді 2 повернеться МИТТЄВО без очікування!
    // -> Швидкий потік уже читає неповні дані Раунду 2!
}

// ✅ ДОБРЕ: CyclicBarrier автоматично скидається після кожного раунду
CyclicBarrier barrier = new CyclicBarrier(3, () -> System.out.println("--- Всі готові, старт наступного раунду ---"));
for (int round = 1; round <= 2; round++) {
    System.out.println("Раунд " + round + " завершено (потік " + Thread.currentThread().getName() + ")");
    barrier.await(); // Чекає всіх 3-х і САМ скидає лічильник для Раунду 2!
}
```

---

## 6. Підсумок: CountDownLatch vs CyclicBarrier

Вибирайте CountDownLatch, коли один або кілька потоків чекають на завершення зовнішніх подій (наприклад, ініціалізації модулів, завантаження конфігів або одночасного старту навантажувального тесту). Вибирайте CyclicBarrier, коли рівноправні потоки-учасники мають чекати один одного в кінці кожної фази та повторювати цей цикл кілька разів.

**Порівняння CountDownLatch та CyclicBarrier**
| Критерій | CountDownLatch | CyclicBarrier |
| :--- | :--- | :--- |
| Повторне використання | Ні (одноразовий) | Так (авто-скидання + reset()) |
| Хто кого чекає | Один/кілька потоків чекають N подій | N потоків чекають один одного |
| Дія після завершення | Немає | Опціональний Runnable (barrierAction) |
| Типовий сценарій | Старт додатку, очікування ініціалізації | Багатофазні обчислення, ігрові раунди |

**Код:**
```java
// 1. CountDownLatch: 1 раз дочекатися N подій (countDown != await)
CountDownLatch startup = new CountDownLatch(2);
// 2. CyclicBarrier: N потоків чекають ОДИН ОДНОГО багаторазово
CyclicBarrier phaseBarrier = new CyclicBarrier(2, () -> {
    System.out.println("Перехід до наступної фази!");
});
```

---

## Підсумок:

| № | Розділ | Короткий опис |
| :--- | :--- | :--- |
| 1 | **Що таке CountDownLatch та принцип його роботи** | CountDownLatch — це одноразовий лічильник синхронізації, який змушує один або кілька потоків чекати, доки інші потоки не… |
| 2 | **Типова помилка CountDownLatch: забутий countDown() при винятку** | Якщо викликати latch.countDown() у кінці робочого методу без блоку finally, будь-яка помилка чи виняток перерве потік до… |
| 3 | **Як виправити: countDown() у finally + await() із таймаутом** | Завжди розміщуйте latch.countDown() у блоці finally, щоб гарантувати зменшення лічильника навіть при збої. Крім того, у … |
| 4 | **Що таке CyclicBarrier та принцип його роботи** | CyclicBarrier — це циклічний бар’єр, біля якого група з N потоків чекає один на одного. Кожен потік викликає barrier.awa… |
| 5 | **Типова помилка: перевикористання CountDownLatch замість CyclicBarrier** | CountDownLatch — це строго одноразовий лічильник (one-shot): він не має методу reset(), і щойно його внутрішній стан ста… |
| 6 | **Підсумок: CountDownLatch vs CyclicBarrier** | Вибирайте CountDownLatch, коли один або кілька потоків чекають на завершення зовнішніх подій (наприклад, ініціалізації м… |

---