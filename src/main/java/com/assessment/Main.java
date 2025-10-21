package com.assessment;

import java.io.IOException;

public class Main {
    public static void main(String[] args) {
        if (args.length == 0) {
            System.out.println("Usage: java com.assessment.Main <path-to-employee-csv>");
            System.out.println("Example: java com.assessment.Main data/employees.csv");
            return;
        }

        String csvFilePath = args[0];
        EmployeeAnalyzer analyzer = new EmployeeAnalyzer();

        try {
            System.out.println("Loading employee data from: " + csvFilePath);
            analyzer.loadFromCSV(csvFilePath);
            System.out.println();

            analyzer.printAnalysisReport();

        } catch (IOException e) {
            System.err.println("Error reading CSV file: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
