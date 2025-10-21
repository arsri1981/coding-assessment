package com.assessment;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

public class EmployeeAnalyzerTest {
    
    public static void main(String[] args) {
        System.out.println("Running Employee Analyzer Tests...");
        System.out.println("===================================");
        
        boolean allTestsPassed = true;
        
        allTestsPassed &= testEmployeeCreation();
        allTestsPassed &= testManagerSalaryAnalysis();
        allTestsPassed &= testCSVLoading();
        allTestsPassed &= testUnderpaidManager();
        allTestsPassed &= testOverpaidManager();
        allTestsPassed &= testWithinRangeManager();
        
        System.out.println("===================================");
        if (allTestsPassed) {
            System.out.println("All tests PASSED!");
        } else {
            System.out.println("Some tests FAILED!");
            System.exit(1);
        }
    }
    
    private static boolean testEmployeeCreation() {
        System.out.println("\nTest: Employee Creation");
        try {
            Employee emp = new Employee(1, "John", "Doe", 50000, null);
            assert emp.getId() == 1 : "ID mismatch";
            assert emp.getFirstName().equals("John") : "First name mismatch";
            assert emp.getLastName().equals("Doe") : "Last name mismatch";
            assert emp.getSalary() == 50000 : "Salary mismatch";
            assert emp.getManagerId() == null : "Manager ID should be null";
            assert emp.getFullName().equals("John Doe") : "Full name mismatch";
            
            System.out.println("  ✓ PASSED");
            return true;
        } catch (AssertionError e) {
            System.out.println("  ✗ FAILED: " + e.getMessage());
            return false;
        }
    }
    
    private static boolean testManagerSalaryAnalysis() {
        System.out.println("\nTest: Manager Salary Analysis");
        try {
            Employee manager = new Employee(1, "Manager", "One", 60000, null);
            double avgSubordinateSalary = 40000;
            
            ManagerSalaryAnalysis analysis = new ManagerSalaryAnalysis(manager, avgSubordinateSalary);
            
            assert analysis.getAverageSubordinateSalary() == 40000 : "Average salary mismatch";
            assert analysis.getMinExpectedSalary() == 48000 : "Min expected salary should be 48000 (40000 * 1.20)";
            assert analysis.getMaxExpectedSalary() == 60000 : "Max expected salary should be 60000 (40000 * 1.50)";
            assert analysis.getStatus().equals("WITHIN_RANGE") : "Status should be WITHIN_RANGE";
            
            System.out.println("  ✓ PASSED");
            return true;
        } catch (AssertionError e) {
            System.out.println("  ✗ FAILED: " + e.getMessage());
            return false;
        }
    }
    
    private static boolean testCSVLoading() {
        System.out.println("\nTest: CSV Loading");
        try {
            File tempFile = File.createTempFile("test_employees", ".csv");
            tempFile.deleteOnExit();
            
            try (FileWriter writer = new FileWriter(tempFile)) {
                writer.write("id,firstName,lastName,salary,managerId\n");
                writer.write("1,John,Doe,100000,\n");
                writer.write("2,Jane,Smith,50000,1\n");
            }
            
            EmployeeAnalyzer analyzer = new EmployeeAnalyzer();
            analyzer.loadFromCSV(tempFile.getAbsolutePath());
            
            List<Employee> employees = analyzer.getEmployees();
            assert employees.size() == 2 : "Should load 2 employees, got " + employees.size();
            
            Employee emp1 = employees.stream().filter(e -> e.getId() == 1).findFirst().orElse(null);
            assert emp1 != null : "Employee 1 not found";
            assert emp1.getManagerId() == null : "Employee 1 should have no manager";
            
            Employee emp2 = employees.stream().filter(e -> e.getId() == 2).findFirst().orElse(null);
            assert emp2 != null : "Employee 2 not found";
            assert emp2.getManagerId() == 1 : "Employee 2 should have manager ID 1";
            
            System.out.println("  ✓ PASSED");
            return true;
        } catch (IOException e) {
            System.out.println("  ✗ FAILED: " + e.getMessage());
            return false;
        } catch (AssertionError e) {
            System.out.println("  ✗ FAILED: " + e.getMessage());
            return false;
        }
    }
    
    private static boolean testUnderpaidManager() {
        System.out.println("\nTest: Underpaid Manager Detection");
        try {
            File tempFile = File.createTempFile("test_underpaid", ".csv");
            tempFile.deleteOnExit();
            
            try (FileWriter writer = new FileWriter(tempFile)) {
                writer.write("id,firstName,lastName,salary,managerId\n");
                writer.write("1,Manager,One,50000,\n");
                writer.write("2,Employee,Two,45000,1\n");
                writer.write("3,Employee,Three,50000,1\n");
            }
            
            EmployeeAnalyzer analyzer = new EmployeeAnalyzer();
            analyzer.loadFromCSV(tempFile.getAbsolutePath());
            
            List<ManagerSalaryAnalysis> underpaid = analyzer.getUnderpaidManagers();
            assert underpaid.size() == 1 : "Should have 1 underpaid manager, got " + underpaid.size();
            
            ManagerSalaryAnalysis analysis = underpaid.get(0);
            assert analysis.getManager().getId() == 1 : "Wrong manager identified";
            assert analysis.isUnderpaid() : "Manager should be underpaid";
            
            // Average subordinate salary: (45000 + 50000) / 2 = 47500
            // Min expected: 47500 * 1.20 = 57000
            // Manager salary: 50000 < 57000, so underpaid
            
            System.out.println("  ✓ PASSED");
            return true;
        } catch (IOException e) {
            System.out.println("  ✗ FAILED: " + e.getMessage());
            return false;
        } catch (AssertionError e) {
            System.out.println("  ✗ FAILED: " + e.getMessage());
            return false;
        }
    }
    
    private static boolean testOverpaidManager() {
        System.out.println("\nTest: Overpaid Manager Detection");
        try {
            File tempFile = File.createTempFile("test_overpaid", ".csv");
            tempFile.deleteOnExit();
            
            try (FileWriter writer = new FileWriter(tempFile)) {
                writer.write("id,firstName,lastName,salary,managerId\n");
                writer.write("1,Manager,One,100000,\n");
                writer.write("2,Employee,Two,40000,1\n");
                writer.write("3,Employee,Three,50000,1\n");
            }
            
            EmployeeAnalyzer analyzer = new EmployeeAnalyzer();
            analyzer.loadFromCSV(tempFile.getAbsolutePath());
            
            List<ManagerSalaryAnalysis> overpaid = analyzer.getOverpaidManagers();
            assert overpaid.size() == 1 : "Should have 1 overpaid manager, got " + overpaid.size();
            
            ManagerSalaryAnalysis analysis = overpaid.get(0);
            assert analysis.getManager().getId() == 1 : "Wrong manager identified";
            assert analysis.isOverpaid() : "Manager should be overpaid";
            
            // Average subordinate salary: (40000 + 50000) / 2 = 45000
            // Max expected: 45000 * 1.50 = 67500
            // Manager salary: 100000 > 67500, so overpaid
            
            System.out.println("  ✓ PASSED");
            return true;
        } catch (IOException e) {
            System.out.println("  ✗ FAILED: " + e.getMessage());
            return false;
        } catch (AssertionError e) {
            System.out.println("  ✗ FAILED: " + e.getMessage());
            return false;
        }
    }
    
    private static boolean testWithinRangeManager() {
        System.out.println("\nTest: Within Range Manager Detection");
        try {
            File tempFile = File.createTempFile("test_within_range", ".csv");
            tempFile.deleteOnExit();
            
            try (FileWriter writer = new FileWriter(tempFile)) {
                writer.write("id,firstName,lastName,salary,managerId\n");
                writer.write("1,Manager,One,60000,\n");
                writer.write("2,Employee,Two,45000,1\n");
                writer.write("3,Employee,Three,50000,1\n");
            }
            
            EmployeeAnalyzer analyzer = new EmployeeAnalyzer();
            analyzer.loadFromCSV(tempFile.getAbsolutePath());
            
            List<ManagerSalaryAnalysis> analyses = analyzer.analyzeManagers();
            assert analyses.size() == 1 : "Should have 1 manager analysis";
            
            ManagerSalaryAnalysis analysis = analyses.get(0);
            assert !analysis.isUnderpaid() : "Manager should not be underpaid";
            assert !analysis.isOverpaid() : "Manager should not be overpaid";
            assert analysis.getStatus().equals("WITHIN_RANGE") : "Manager should be within range";
            
            // Average subordinate salary: (45000 + 50000) / 2 = 47500
            // Min expected: 47500 * 1.20 = 57000
            // Max expected: 47500 * 1.50 = 71250
            // Manager salary: 60000, which is between 57000 and 71250
            
            System.out.println("  ✓ PASSED");
            return true;
        } catch (IOException e) {
            System.out.println("  ✗ FAILED: " + e.getMessage());
            return false;
        } catch (AssertionError e) {
            System.out.println("  ✗ FAILED: " + e.getMessage());
            return false;
        }
    }
}
