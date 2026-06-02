# Enterprise Hospital Automation Simulation

This project is a Java-based simulation of a hospital's daily operations. It is designed to demonstrate core software engineering principles, including **Domain-Driven Design (DDD)**, **Separation of Concerns**, and the **Dependency Inversion Principle** using Repository interfaces.

> **Note on Project Structure:** For the sake of simplicity and immediate execution as a simulation, **all classes and interfaces are housed within a single file** (`HospitalAutomationEnterprise.java`). While physically condensed, the code is logically separated into strict architectural layers.

## 🏗 Logical Architecture

The code within the single file is structured into distinct layers to promote maintainability and testability:

* **Domain Entities:** The core business objects (`Patient`, `Doctor`, `Nurse`, `Surgery`, `Examination`, `SurgeryMaterial`).
* **Repositories (Data Access Layer):** Interfaces (`ExaminationRepository`, `SurgeryRepository`) abstract away the data storage mechanisms. They are backed by in-memory implementations (`InMemoryExaminationRepository`, `InMemorySurgeryRepository`) for simulation purposes.
* **Services (Business Logic Layer):** Classes orchestrating the use cases and enforcing strict business rules (`ExaminationService`, `SurgeryService`, `HospitalAnalyticsService`).

## 📋 Features and Business Rules

The system enforces several critical, real-world business constraints:
* **Examination Rules:** A patient can be examined a maximum of **3 times per month**.
* **Surgery Rules:**
  * A patient is limited to **1 surgery per year**.
  * A surgery requires at least **1 operator doctor**. Non-operator doctors cannot participate.
  * A maximum of **5 nurses** can assist in a single surgery.
* **Cost Calculation:** Surgeries calculate total costs dynamically based on the surgery fees of the participating doctors and the unit prices/quantities of the materials used.
* **Reporting:** Includes analytical features to find the patient with the most examinations in a given year and to calculate the highest recorded surgery cost.

## 🚀 How to Run

Since everything is contained in a single file, running the project is straightforward:

1.  Ensure you have **Java 8 or higher** installed on your system.
2.  Clone or download this repository.
3.  Open the `HospitalAutomationEnterprise.java` file in your preferred IDE (e.g., IntelliJ IDEA, Eclipse) or a simple text editor.
4.  Run the `main` method located inside the `HospitalAutomationEnterprise` class.
  * *Alternatively, via command line:*
    ```bash
    javac HospitalAutomationEnterprise.java
    java dev.asadmaiga.HospitalAutomationEnterprise
    ```

The console will output the simulation results, including intercepted business rule violations and generated reports.

## 🛠 Built With

* **Java (JDK 8+)**: Utilizing the Stream API and the `java.time` package for robust date handling.