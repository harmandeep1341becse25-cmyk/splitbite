# SplitBite (Core Java + JDBC + MySQL)

## Requirements
- JDK 8 or later
- MySQL Server 8.x
- MySQL Connector/J JAR (the official JDBC driver)

## Setup
1. Run `database.sql` in MySQL Workbench or the MySQL command line.
2. Open `dao/DBConnection.java` and set `USER` and `PASSWORD` for your MySQL account.
3. Download the official MySQL Connector/J JAR and place it in the project folder (or note its path).
4. Compile and run using the commands in the project instructions.

## Notes
- Passwords are stored as SHA-256 hashes, not plain text. For a production application, use a password hashing algorithm designed for passwords (such as bcrypt/Argon2) with a salt; this beginner project intentionally uses only the Java standard library.
- The group creator is included as the first member.
- Group status values are OPEN, CLOSED and COMPLETED.
- The last member receives any rounding remainder so saved shares add up exactly to the bill.
- The JDBC driver is the only required external dependency; no frameworks are used.
