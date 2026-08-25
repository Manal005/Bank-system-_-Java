# Banking Management System

A multi-threaded Java application that simulates a bank management system. The project demonstrates core Object-Oriented Programming (OOP) principles, dynamic data structures, and custom thread-safe transaction processing built from scratch.

---

## Features

- **Customer Management:** Supports Individual, Business, and Hybrid customer types.
- **Account Types:** Supports General, Saving (with minimum balance rules), and Daily accounts (with daily withdrawal limits).
- **Concurrent Transactions:** Handles deposits, withdrawals, and transfers using multi-threading with custom deadlock prevention and transaction rollback mechanism.
- **Simulation Mode:** Includes an interactive CLI menu and a 100-client stress test to verify concurrent transaction processing.

---

## How It Works

The system models customers, accounts, and transactions as separate objects, with each transaction processed on its own thread. A custom locking strategy prevents deadlocks when multiple transactions touch the same account at once, and any failed transaction is automatically rolled back to keep account balances consistent.

---

## Project Structure

The project follows a simple OOP structure separating customers, accounts, and transaction logic into distinct classes, with a main class driving the CLI and simulation.

---

## Setup and Running

### Prerequisites
- JDK 8 or higher

### Commands

```bash
javac BankSystem.java
java BankSystem
```

---

## Usage

Once running, the CLI menu lets you create customers, open accounts, and perform deposits, withdrawals, and transfers. A built-in stress test can also simulate 100 concurrent clients to demonstrate the system's thread safety.
