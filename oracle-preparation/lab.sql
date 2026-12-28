-- Run in a fresh disposable Oracle 19c schema using Run Script.
-- DDL commits implicitly. This script expects these object names to be unused.
CREATE TABLE departments (
  department_id NUMBER PRIMARY KEY,
  department_name VARCHAR2(60) NOT NULL UNIQUE
);
CREATE TABLE employees (
  employee_id NUMBER PRIMARY KEY,
  first_name VARCHAR2(40) NOT NULL,
  department_id NUMBER REFERENCES departments(department_id),
  manager_id NUMBER REFERENCES employees(employee_id),
  hire_date DATE NOT NULL,
  salary NUMBER(10,2) NOT NULL CHECK (salary > 0),
  commission_pct NUMBER(4,2) CHECK (commission_pct BETWEEN 0 AND 1)
);
CREATE TABLE salary_audit (
  employee_id NUMBER NOT NULL,
  old_salary NUMBER(10,2),
  new_salary NUMBER(10,2),
  changed_at TIMESTAMP WITH TIME ZONE NOT NULL
);
INSERT INTO departments VALUES (10, 'Engineering');
INSERT INTO departments VALUES (20, 'Sales');
INSERT INTO departments VALUES (30, 'Research');
INSERT INTO departments VALUES (40, 'Finance');
INSERT INTO employees VALUES (101, 'Asha', 10, NULL, DATE '2023-01-10', 12000, NULL);
INSERT INTO employees VALUES (102, 'Ben', 10, 101, DATE '2024-02-15', 9000, NULL);
INSERT INTO employees VALUES (103, 'Chen', 10, 101, DATE '2025-01-15', 9000, NULL);
INSERT INTO employees VALUES (104, 'Divya', 20, 101, DATE '2024-03-01', 11000, 0.10);
INSERT INTO employees VALUES (105, 'Eva', 20, 104, DATE '2025-01-15', 8000, 0.05);
INSERT INTO employees VALUES (106, 'Farah', 30, 101, DATE '2025-04-01', 7500, NULL);
INSERT INTO employees VALUES (107, 'Ben', NULL, 101, DATE '2025-05-01', 7000, NULL);
COMMIT;
CREATE INDEX ix_emp_dept_salary ON employees(department_id, salary);
CREATE INDEX ix_emp_manager ON employees(manager_id);
CREATE INDEX ix_emp_hire_date ON employees(hire_date);
CREATE INDEX ix_emp_upper_name ON employees(UPPER(first_name));
SET SERVEROUTPUT ON
SELECT department_id, COUNT(*) AS headcount, AVG(salary) AS avg_salary
FROM employees GROUP BY department_id ORDER BY department_id;
