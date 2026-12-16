package com.core.java.java8.streams.employee;

import java.util.*;
import java.util.stream.Collectors;

public class FindDeptWithHighestTotalSalary {
    public static void main(String[] args) {
        List<Employee> employees = Arrays.asList(
                new Employee(1, "Amit", "IT", 80000, 30),
                new Employee(2, "Rahul", "HR", 50000, 28),
                new Employee(3, "Priya", "IT", 90000, 35),
                new Employee(4, "Sneha", "Finance", 70000, 32),
                new Employee(5, "Vijay", "IT", 100000, 40),
                new Employee(6, "Neha", "HR", 60000, 29)
        );

        Map.Entry<String, Double> deptWithHighestTotalSalary = employees.stream()
                .collect(Collectors.groupingBy(Employee::getDepartment, Collectors.summingDouble(Employee::getSalary)))
                .entrySet().stream()
                .max(Map.Entry.comparingByValue()).orElse(null);

        System.out.println(deptWithHighestTotalSalary);


    }
}
