package com.assessment;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

public class EmployeeAnalyzer {
    private List<Employee> employees;
    private Map<Integer, List<Employee>> employeesByManager;

    public EmployeeAnalyzer() {
        this.employees = new ArrayList<>();
        this.employeesByManager = new HashMap<>();
    }

    public void loadFromCSV(String filePath) throws IOException {
        employees.clear();
        employeesByManager.clear();

        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            boolean isHeader = true;

            while ((line = br.readLine()) != null) {
                if (isHeader) {
                    isHeader = false;
                    continue;
                }

                String[] fields = line.split(",", -1);
                if (fields.length < 5) {
                    System.err.println("Skipping invalid line: " + line);
                    continue;
                }

                try {
                    int id = Integer.parseInt(fields[0].trim());
                    String firstName = fields[1].trim();
                    String lastName = fields[2].trim();
                    double salary = Double.parseDouble(fields[3].trim());
                    Integer managerId = (fields.length < 5 || fields[4].trim().isEmpty()) ? null : Integer.parseInt(fields[4].trim());

                    Employee employee = new Employee(id, firstName, lastName, salary, managerId);
                    employees.add(employee);

                    // Group by manager
                    if (managerId != null) {
                        employeesByManager.computeIfAbsent(managerId, k -> new ArrayList<>()).add(employee);
                    }
                } catch (NumberFormatException e) {
                    System.err.println("Error parsing line: " + line + " - " + e.getMessage());
                }
            }
        }
    }

    public List<ManagerSalaryAnalysis> analyzeManagers() {
        List<ManagerSalaryAnalysis> analyses = new ArrayList<>();

        // Find all managers (employees who have direct reports)
        Set<Integer> managerIds = employeesByManager.keySet();

        for (Integer managerId : managerIds) {
            // Find the manager employee
            Employee manager = employees.stream()
                    .filter(e -> e.getId() == managerId)
                    .findFirst()
                    .orElse(null);

            if (manager == null) {
                System.err.println("Manager with ID " + managerId + " not found in employee list");
                continue;
            }

            // Get subordinates
            List<Employee> subordinates = employeesByManager.get(managerId);
            if (subordinates.isEmpty()) {
                continue;
            }

            // Calculate average subordinate salary
            double averageSalary = subordinates.stream()
                    .mapToDouble(Employee::getSalary)
                    .average()
                    .orElse(0.0);

            ManagerSalaryAnalysis analysis = new ManagerSalaryAnalysis(manager, averageSalary);
            analyses.add(analysis);
        }

        return analyses;
    }

    public List<ManagerSalaryAnalysis> getUnderpaidManagers() {
        return analyzeManagers().stream()
                .filter(ManagerSalaryAnalysis::isUnderpaid)
                .collect(Collectors.toList());
    }

    public List<ManagerSalaryAnalysis> getOverpaidManagers() {
        return analyzeManagers().stream()
                .filter(ManagerSalaryAnalysis::isOverpaid)
                .collect(Collectors.toList());
    }

    public void printAnalysisReport() {
        List<ManagerSalaryAnalysis> allAnalyses = analyzeManagers();
        List<ManagerSalaryAnalysis> underpaid = getUnderpaidManagers();
        List<ManagerSalaryAnalysis> overpaid = getOverpaidManagers();

        System.out.println("=== Employee Salary Analysis Report ===");
        System.out.println("Total employees: " + employees.size());
        System.out.println("Total managers: " + allAnalyses.size());
        System.out.println();

        if (!underpaid.isEmpty()) {
            System.out.println("Managers earning LESS than 120% of average subordinate salary:");
            System.out.println("----------------------------------------------------------------");
            for (ManagerSalaryAnalysis analysis : underpaid) {
                System.out.println(analysis);
                double shortfall = analysis.getMinExpectedSalary() - analysis.getManager().getSalary();
                System.out.println("  Shortfall: $" + String.format("%.2f", shortfall));
                System.out.println();
            }
        } else {
            System.out.println("No managers earning less than 120% of average subordinate salary.");
            System.out.println();
        }

        if (!overpaid.isEmpty()) {
            System.out.println("Managers earning MORE than 150% of average subordinate salary:");
            System.out.println("----------------------------------------------------------------");
            for (ManagerSalaryAnalysis analysis : overpaid) {
                System.out.println(analysis);
                double excess = analysis.getManager().getSalary() - analysis.getMaxExpectedSalary();
                System.out.println("  Excess: $" + String.format("%.2f", excess));
                System.out.println();
            }
        } else {
            System.out.println("No managers earning more than 150% of average subordinate salary.");
            System.out.println();
        }

        // Show managers within acceptable range
        long withinRange = allAnalyses.stream()
                .filter(a -> !a.isUnderpaid() && !a.isOverpaid())
                .count();
        System.out.println("Managers within acceptable range (120%-150%): " + withinRange);
    }

    public List<Employee> getEmployees() {
        return new ArrayList<>(employees);
    }
}
