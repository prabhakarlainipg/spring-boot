package com.core.java.java8.streams.employee;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class FindEmpSalGreaterThanX {
    public static void main(String[] args) {
        List<Employee> employees = Arrays.asList(
                new Employee(1, "Amit", "IT", 80000, 30),
                new Employee(2, "Rahul", "HR", 50000, 28),
                new Employee(3, "Priya", "IT", 90000, 35),
                new Employee(4, "Sneha", "Finance", 70000, 32),
                new Employee(5, "Vijay", "IT", 100000, 40),
                new Employee(6, "Neha", "HR", 60000, 29)
        );

        List<Employee> empsGreaterThan70KSalary = employees.stream()
                .filter(e->e.getSalary()>70000)
                .toList();
        System.out.println(empsGreaterThan70KSalary);
        empsGreaterThan70KSalary.forEach(e->System.out.println(e.getName()));
    }
}
