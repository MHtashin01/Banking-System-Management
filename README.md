# Banking System Management Application

A comprehensive, Java-based Desktop Banking System Management Application built using **Java Swing** and object-oriented programming principles. This system provides a full-featured interface for both general bank users (customers) and administrators, offering account management, transaction processing, data persistence, and interest calculations.

---

## 📁 Repository Structure

```text
Banking_System_Management/
├── accounts/
│   ├── BankAccount.java                 # Abstract base class for all bank accounts
│   ├── CheckingAccount.java             # Checking account implementation
│   ├── SavingsAccount.java              # Savings account implementation with interest
│   ├── InterestBearing.java             # Interface for accounts earning interest
│   ├── Transaction.java                 # Handles transaction history & records
│   └── InsufficientFundsException.java  # Custom exception for overdraft/insufficient balance
├── app/
│   └── RunSystem.java                   # Main application entry point
├── gui/
│   ├── SystemGUI.java                   # Core GUI base framework/window management
│   ├── LoginUI.java                     # User and Admin authentication interface
│   ├── RegistrationUI.java              # New customer account registration screen
│   ├── UserUI.java                      # Customer dashboard (deposits, withdrawals, transfers)
│   └── AdminUI.java                     # Administrative dashboard (user management, logs)
├── utilities/
│   ├── Repository.java                  # Data storage abstraction and state management
│   └── SystemData.java                  # System configuration and static data constants
└── bank_data.ser                        # Serialized data store for persistent system state
```

---

## ✨ Features

### 👤 Customer / User Capabilities
- **Account Registration & Login**: Secure account creation and authentication mechanism.
- **Multiple Account Types**: Support for **Checking** and **Savings** accounts.
- **Financial Operations**:
  - **Deposit**: Add funds into selected accounts.
  - **Withdrawal**: Safely withdraw funds with validation against overdrafts via `InsufficientFundsException`.
  - **Transfers**: Transfer funds seamlessly between accounts.
- **Transaction History**: Real-time logging of deposit, withdrawal, and transfer records.
- **Interest Earnings**: Savings accounts implement the `InterestBearing` interface for calculated interest accruals.

### 🛡️ Administrative Capabilities
- **User & Account Management**: Overview of registered bank users and active accounts.
- **System Monitoring**: View all system transactions and log activity across the bank network.
- **Data Persistence**: Uses Java Serialization (`bank_data.ser`) via `Repository.java` to persist system state between application runs.

---

## 🛠️ Technology Stack

- **Language**: Java (JDK 8 or higher recommended)
- **GUI Framework**: Java Swing & AWT (`javax.swing`, `java.awt`)
- **Data Persistence**: Java Object Serialization (`.ser`)
- **Architecture**: Object-Oriented Design (Inheritance, Interfaces, Encapsulation, Custom Exceptions)

---

## 🚀 Getting Started

### Prerequisites
- **Java Development Kit (JDK)**: Version 8, 11, 17, or later installed.
- **IDE** (Optional): IntelliJ IDEA, Eclipse, NetBeans, or VS Code.

### Compilation & Running from Command Line

1. **Clone or Download** the repository and navigate to the project directory:
   ```bash
   cd Banking_System_Management
   ```

2. **Compile all Java source files**:
   ```bash
   javac -d bin accounts/*.java app/*.java gui/*.java utilities/*.java
   ```

3. **Run the Application**:
   ```bash
   java -cp bin app.RunSystem
   ```

---

## 🔒 Error Handling & Data Security

- **Insufficient Funds Handling**: Custom runtime exception `InsufficientFundsException` prevents valid account balances from falling into disallowed negative states.
- **State Persistence**: Customer balances, user accounts, and transaction histories are automatically loaded and saved to `bank_data.ser` through the `Repository` class upon system startup and shutdown.

---

## 📜 License

This project is open-source and available for educational and personal use.
