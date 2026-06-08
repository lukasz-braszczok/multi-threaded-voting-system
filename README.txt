# Multi-threaded Online Voting System (Client-Server Architecture)

**Author:** Łukasz Braszczok

This repository contains a complete distributed network system for conducting real-time polls. The system utilizes TCP/IP sockets, safe transaction-backed MySQL persistence, and a JavaFX desktop user interface.

---

## 🛠️ How to Run the Project

### 1. Database Configuration
* Ensure you have a running MySQL server instance (e.g., via XAMPP).
* Import the `database_setup.sql` file using your preferred database management tool (DBeaver, DataGrip, or phpMyAdmin).
* Database connection credentials can be found and altered in:
  `src/main/java/com/voting/server/DatabaseManager.java` (Default configuration uses `root` with no password).

### 2. Executing the Application
Follow this exact execution order to establish the socket architecture properly:
1. **Run the Server Backend first:** Execute the `main` method inside `com.voting.server.ServerApp`.
2. **Run the Graphical Client:** Execute the `main` method inside `com.voting.client.Launcher`.

---

## 🔑 Demo Accounts

You can log into the client application using these pre-configured startup credentials:

| Role | Username | Password |
| :--- | :--- | :--- |
| **Administrator** | `admin` | `admin123` |
| **Standard User** | `jan` | `1234` |

---

## 📚 Technical Documentation
* Complete code documentation generated via Javadoc is available under the `javadoc/index.html` directory structure.