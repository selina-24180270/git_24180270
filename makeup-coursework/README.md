# Курсова работа – Козметична колекция (грим)

GUI приложение на **Java (Swing)**, което комуникира с **MS SQL Server** чрез **JDBC**.
Работи с една таблица – `makeup` (марка, продукт, категория, нюанс, цена, оценка, срок на годност).

## Функционалности

| Меню → опция | SQL операция |
|---|---|
| Данни → Обнови таблицата | `SELECT` |
| Данни → Добавяне на продукт | `INSERT` |
| Данни → Редактиране на ред | `UPDATE` (допълнително условие) |
| Данни → Изтриване на ред | `DELETE` |
| Файл → Изход | – |

Всички заявки са параметризирани (`PreparedStatement`).

## Структура

```
src/MakeupCoursework.java   – приложението
sql/schema.sql              – създава база makeupdb и таблицата makeup (за локална работа)
sql/schema_uni.sql          – създава таблицата makeup в готовата база ebookshop (университетски сървър)
```

## Стартиране

1. Изпълнете `sql/schema.sql` (или `sql/schema_uni.sql`) в SQL Server Management Studio.
2. Изтеглете [Microsoft JDBC Driver for SQL Server](https://learn.microsoft.com/en-us/sql/connect/jdbc/microsoft-jdbc-driver-for-sqlserver)
   и добавете `.jar` файловете от папка `jars` към проекта
   (VS Code → Java Projects → Referenced Libraries → „+“).
3. Задайте параметрите за връзка – по един от двата начина:
   - **променлива на средата `DB_URL`**, например:
     ```
     jdbc:sqlserver://localhost;DatabaseName=makeupdb;encrypt=true;trustServerCertificate=true;user=sa;password=ВАШАТА_ПАРОЛА
     ```
   - или заменете `serveraddress`, `somedb`, `sa`, `somepassword` в полето `connectionUrl` в `MakeupCoursework.java`.
4. Компилирайте и стартирайте (JDK 11+):
   ```
   javac -encoding UTF-8 -cp "lib/*" -d bin src/MakeupCoursework.java
   java -cp "bin;lib/*" MakeupCoursework      (Windows)
   java -cp "bin:lib/*" MakeupCoursework      (Linux/macOS)
   ```
   (където `lib/` съдържа JDBC драйвера). Във VS Code може просто да натиснете „Run“.

## Настройка на локален SQL Server Express

Ако връзката не работи на локална машина, проверете:

1. **SQL Server Configuration Manager** → SQL Server Network Configuration → Protocols for SQLEXPRESS:
   `TCP/IP` и `Named Pipes` трябва да са **Enabled** (след промяна рестартирайте услугата SQL Server).
2. **Потребител `sa`** (SSMS → Security → Logins → sa → Properties):
   - General: задайте парола;
   - Status: *Permission to connect* = **Grant**, *Login* = **Enabled**.
3. **Server Properties → Security**: режим **SQL Server and Windows Authentication mode**
   (след промяна рестартирайте услугата).
4. **Защитна стена**: разрешете входящ порт **1433** (TCP).

Примерен низ за връзка (SQL Server Authentication):

```
jdbc:sqlserver://localhost;DatabaseName=makeupdb;encrypt=true;trustServerCertificate=true;user=sa;password=ВАШАТА_ПАРОЛА
```

или с порт: `jdbc:sqlserver://localhost:1433;DatabaseName=makeupdb;...`

## Технологии

Java 11+, Swing, JDBC, Microsoft JDBC Driver 12.6, MS SQL Server.
