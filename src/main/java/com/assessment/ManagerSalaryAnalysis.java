package com.assessment;

public class ManagerSalaryAnalysis {
    private Employee manager;
    private double averageSubordinateSalary;
    private double minExpectedSalary;
    private double maxExpectedSalary;
    private String status;

    public ManagerSalaryAnalysis(Employee manager, double averageSubordinateSalary) {
        this.manager = manager;
        this.averageSubordinateSalary = averageSubordinateSalary;
        this.minExpectedSalary = averageSubordinateSalary * 1.20;
        this.maxExpectedSalary = averageSubordinateSalary * 1.50;
        this.status = determineStatus();
    }

    private String determineStatus() {
        if (manager.getSalary() < minExpectedSalary) {
            return "UNDERPAID";
        } else if (manager.getSalary() > maxExpectedSalary) {
            return "OVERPAID";
        } else {
            return "WITHIN_RANGE";
        }
    }

    public Employee getManager() {
        return manager;
    }

    public double getAverageSubordinateSalary() {
        return averageSubordinateSalary;
    }

    public double getMinExpectedSalary() {
        return minExpectedSalary;
    }

    public double getMaxExpectedSalary() {
        return maxExpectedSalary;
    }

    public String getStatus() {
        return status;
    }

    public boolean isUnderpaid() {
        return "UNDERPAID".equals(status);
    }

    public boolean isOverpaid() {
        return "OVERPAID".equals(status);
    }

    @Override
    public String toString() {
        return String.format("Manager: %s (ID: %d), Salary: %.2f, Avg Subordinate Salary: %.2f, Expected Range: [%.2f - %.2f], Status: %s",
                manager.getFullName(),
                manager.getId(),
                manager.getSalary(),
                averageSubordinateSalary,
                minExpectedSalary,
                maxExpectedSalary,
                status);
    }
}
