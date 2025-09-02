javac -d target src/main/java/com/lss/App.java
• javac: це команда для виклику компілятора Java.
• -d target:вказує компілятору, куди складати скомпільовані .class файли. У нашому випадку — в теку target.
javac автоматично створить усередині неї структуру тек, що відповідає пакету (com/lss).
• src/main/java/com/lss/App.java: це шлях до вашого вихідного файлу.

java -cp target com.lss.helloWorld.App
• java: команда для запуску Java-програми.
• -cp target: прапор -cp (або -classpath) вказує шлях до класів (classpath). Ми кажемо віртуальній машині Java шукати класи, починаючи з
теки target.
• com.lss.helloWorld.App: це повне ім'я класу (fully qualified class name), що містить метод main. Важливо вказувати ім'я класу разом із пакетом, але
без розширення .class.

