# Order Service Persistence Layer (Threads, Virtual Threads & JDBC)

Beginner-friendly solution for **Set 1 – Order Service Persistence Layer** (Java Track – Day 17 Assignment: Threads, Virtual Threads and JDBC).

## Project Structure

```text
order-service-persistence/
├── .gitignore
├── README.md
├── docs/
│   └── console-evidence.txt
├── sql/
│   └── schema.sql
└── src/
    └── main/
        └── java/
            └── com/
                └── orderservice/
                    ├── DbConfig.java
                    ├── Order.java
                    ├── OrderSummary.java
                    ├── OrderDao.java
                    └── OrderServiceApp.java
```

## Prerequisites (Beginner Setup)

1. **Java 21+** (required for `Executors.newVirtualThreadPerTaskExecutor()` and `record` types).
2. **MySQL 8+** running locally.
3. **MySQL Connector/J JAR** (`mysql-connector-j-8.x.x.jar`) placed in a `lib/` folder (or on your classpath).

## Step-by-Step Setup & Run

1. **Load the MySQL schema, view, and stored procedure:**
   ```bash
   mysql -u root -p < sql/schema.sql
   ```
2. *(Optional)* Set your MySQL credentials if they differ from `root` / `root`:
   ```bash
   export DB_URL="jdbc:mysql://localhost:3306/order_service_db?useSSL=false&allowPublicKeyRetrieval=true"
   export DB_USER="root"
   export DB_PASSWORD="your_password"
   ```
3. **Compile the Java files:**
   ```bash
   javac -d out src/main/java/com/orderservice/*.java
   ```
4. **Run the application (include the MySQL JDBC driver JAR on the classpath):**
   ```bash
   java -cp "out:lib/*" com.orderservice.OrderServiceApp
   ```
   *(On Windows PowerShell/CMD, use a semicolon instead of a colon: `java -cp "out;lib/*" com.orderservice.OrderServiceApp`)*

## How to Push to GitHub

1. Create a new repository on GitHub (for example, `order-service-persistence`).
2. Inside `order-service-persistence`, run:
   ```bash
   git init
   git add .
   git commit -m "Complete Day 17 Set 1: Order Service Persistence Layer"
   git branch -M main
   git remote add origin https://github.com/<your-username>/order-service-persistence.git
   git push -u origin main
   ```

## Why Each Task Needs Its Own Connection (Task 5 Explanation)

* **Not Thread-Safe:** A single JDBC `Connection` manages one physical TCP socket and one transaction state (`autoCommit`, `commit()`, `rollback()`).
* **Transaction Interference:** If Thread A and Thread B share one `Connection`, Thread B calling `commit()` or `rollback()` will prematurely commit or roll back Thread A's uncommitted SQL statements.
* **ResultSet & Statement Collisions:** Executing two queries simultaneously on the same connection corrupts packet framing or closes active `ResultSet` objects mid-read. Giving every concurrent task its own `Connection` inside `try-with-resources` guarantees thread safety and transaction isolation.
