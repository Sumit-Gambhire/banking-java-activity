<h1 align="center">🏦 Java Banking System</h1>

<p align="center">
  <strong>A secure, console-based banking application built with Java that demonstrates Object-Oriented principles and file-based data persistence.</strong>
</p>

---

## ✨ Features

- **🔐 User Management:** Secure login and registration system. Only authenticated users can access their financial data.
- **💼 Account Management:** Choose between **Savings** and **Current** accounts. Each type has its own rules (e.g., overdraft limits or interest rates).
- **💸 Transactions:** Effortlessly perform deposits, withdrawals, and account-to-account transfers.
- **🛡️ Secure Authorizations:** A 4-digit PIN is strictly required for sensitive transactions like transferring funds or closing an account.
- **📜 Transaction History:** Keep track of all deposits, withdrawals, transfers, and applied interest with an automatically maintained history log.
- **💾 Data Persistence:** Built-in Java Object Serialization securely saves all accounts, transactions, and users locally, so nothing is lost when the app is shut down.

## 🛠️ Tech Stack

- **Java 8+**
- **Object-Oriented Programming (OOP):** Implementing inheritance, polymorphism, encapsulation, and abstraction.
- **File I/O:** Using `ObjectOutputStream` and `ObjectInputStream` for memory persistence.

## 🚀 Getting Started

### Prerequisites
You need to have Java (JDK) installed on your system. You can verify this by running:
```bash
java -version
javac -version
```

### Installation & Run Instructions

1. **Clone the repository:**
   ```bash
   git clone https://github.com/Sumit-Gambhire/banking-java-activity.git
   ```
2. **Navigate to the source directory:**
   ```bash
   cd banking-java-activity/src
   ```
3. **Compile the Java files:**
   ```bash
   javac banking/exceptions/*.java banking/models/*.java banking/services/*.java banking/ui/*.java
   ```
4. **Run the application:**
   ```bash
   java banking.ui.Main
   ```

## 📁 Project Structure

```text
src/
└── banking/
    ├── exceptions/      # Custom exception handling (e.g., InsufficientFundsException)
    ├── models/          # Core entities (User, Account, Transaction)
    ├── services/        # Business logic & File persistence (BankSystem, FileStorageService)
    └── ui/              # Console user interface entry point (Main)
```

## 📝 License

This project is open-source and available for educational purposes. Feel free to fork it, modify it, and use it to learn Java!