# coding-assessment
Coding Assessment

## Employee Salary Analysis Tool

This Java application analyzes employee CSV data to identify managers whose salaries fall outside acceptable ranges based on their direct subordinates' average salaries.

### Problem Statement

For each manager, the tool:
1. Calculates the average salary of their direct subordinates
2. Compares the manager's salary against thresholds:
   - **Minimum expected**: Average subordinate salary × 1.20 (120%)
   - **Maximum expected**: Average subordinate salary × 1.50 (150%)
3. Identifies managers earning:
   - **Less than** the minimum threshold (underpaid)
   - **More than** the maximum threshold (overpaid)

### CSV Format

The input CSV file should have the following columns:
```
id,firstName,lastName,salary,managerId
```

- `id`: Unique employee identifier
- `firstName`: Employee's first name
- `lastName`: Employee's last name
- `salary`: Employee's salary
- `managerId`: ID of the employee's manager (empty for top-level managers)

### Building the Application

```bash
javac -d build src/main/java/com/assessment/*.java
```

### Running the Analysis

```bash
java -cp build com.assessment.Main data/employees.csv
```

### Running Tests

```bash
javac -d build src/main/java/com/assessment/*.java src/test/java/com/assessment/*.java
java -ea -cp build com.assessment.EmployeeAnalyzerTest
```

### Example Output

```
=== Employee Salary Analysis Report ===
Total employees: 12
Total managers: 3

No managers earning less than 120% of average subordinate salary.

Managers earning MORE than 150% of average subordinate salary:
----------------------------------------------------------------
Manager: John Doe (ID: 1), Salary: 100000.00, Avg Subordinate Salary: 57666.67, Expected Range: [69200.00 - 86500.00], Status: OVERPAID
  Excess: $13500.00

Manager: Charlie Brown (ID: 5), Salary: 80000.00, Avg Subordinate Salary: 42333.33, Expected Range: [50800.00 - 63500.00], Status: OVERPAID
  Excess: $16500.00

Managers within acceptable range (120%-150%): 1
```

### Sample Data

Sample CSV files are provided in the `data/` directory for testing purposes:
- `employees.csv` - Main example with 12 employees, showing overpaid managers
- `underpaid_manager.csv` - Example demonstrating an underpaid manager
- `underpaid_example.csv` - Additional example with complex hierarchy
