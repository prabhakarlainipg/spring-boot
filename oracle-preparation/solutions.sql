-- Run lab.sql first. Solutions to README assignments 1–12.
-- 1. Above department average (exclude unassigned employees).
SELECT e.employee_id, e.salary FROM employees e
WHERE e.salary > (SELECT AVG(x.salary) FROM employees x
                  WHERE x.department_id = e.department_id);
-- 2. Empty departments
SELECT d.* FROM departments d WHERE NOT EXISTS
 (SELECT 1 FROM employees e WHERE e.department_id = d.department_id);
-- 3. Second distinct salary
SELECT DISTINCT salary FROM (
 SELECT salary, DENSE_RANK() OVER (ORDER BY salary DESC) AS r FROM employees
) WHERE r = 2;
-- 4. Two employees per department, ties broken by ID
SELECT * FROM (
 SELECT employee_id, department_id, salary,
 ROW_NUMBER() OVER (PARTITION BY department_id ORDER BY salary DESC, employee_id) rn
 FROM employees WHERE department_id IS NOT NULL
) WHERE rn <= 2 ORDER BY department_id, rn;
-- 5. Manager and hierarchy depth
SELECT e.employee_id, e.first_name, m.first_name AS manager, e.depth
FROM (SELECT employee_id, first_name, manager_id, LEVEL AS depth
      FROM employees START WITH manager_id IS NULL
      CONNECT BY NOCYCLE PRIOR employee_id = manager_id) e
LEFT JOIN employees m ON m.employee_id = e.manager_id;
-- 6. Running totals
SELECT employee_id, department_id,
 SUM(salary) OVER (PARTITION BY department_id ORDER BY hire_date, employee_id
 ROWS BETWEEN UNBOUNDED PRECEDING AND CURRENT ROW) AS running_total
FROM employees ORDER BY department_id, hire_date, employee_id;
-- 7. Duplicate names
SELECT first_name, COUNT(*) AS n FROM employees
GROUP BY first_name HAVING COUNT(*) > 1;
-- 8. Package API
CREATE OR REPLACE PACKAGE pay_api AS
 PROCEDURE raise_salary(p_id IN NUMBER, p_pct IN NUMBER);
 FUNCTION annual_salary(p_id IN NUMBER) RETURN NUMBER;
END pay_api;
/
CREATE OR REPLACE PACKAGE BODY pay_api AS
 PROCEDURE raise_salary(p_id IN NUMBER, p_pct IN NUMBER) IS
 BEGIN
  IF p_pct IS NULL OR p_pct < 0 OR p_pct > 20 THEN
   RAISE_APPLICATION_ERROR(-20001, 'Invalid percentage');
  END IF;
  UPDATE employees SET salary = salary * (1 + p_pct / 100)
  WHERE employee_id = p_id;
  IF SQL%ROWCOUNT = 0 THEN RAISE_APPLICATION_ERROR(-20002, 'Employee not found'); END IF;
 END;
 FUNCTION annual_salary(p_id IN NUMBER) RETURN NUMBER IS
  v_salary employees.salary%TYPE;
 BEGIN
  SELECT salary INTO v_salary FROM employees WHERE employee_id = p_id;
  RETURN v_salary * 12;
 END;
END pay_api;
/
SHOW ERRORS PACKAGE BODY pay_api
-- 9. Audit trigger and rollback
CREATE OR REPLACE TRIGGER trg_salary_audit
AFTER UPDATE OF salary ON employees FOR EACH ROW
BEGIN
 INSERT INTO salary_audit(employee_id, old_salary, new_salary, changed_at)
 VALUES (:NEW.employee_id, :OLD.salary, :NEW.salary, SYSTIMESTAMP);
END;
/
SAVEPOINT audit_test;
BEGIN pay_api.raise_salary(101, 5); END;
/
SELECT * FROM salary_audit;
ROLLBACK TO audit_test;
SELECT * FROM salary_audit;
-- 10. Set-based update, then bounded bulk update. Compare on larger test data.
SAVEPOINT perf_test;
UPDATE employees SET salary = salary * 1.01 WHERE department_id = 10;
ROLLBACK TO perf_test;
DECLARE
 CURSOR c IS SELECT employee_id FROM employees WHERE department_id = 10;
 TYPE t_ids IS TABLE OF employees.employee_id%TYPE;
 v_ids t_ids;
BEGIN
 OPEN c;
 LOOP
  FETCH c BULK COLLECT INTO v_ids LIMIT 100;
  EXIT WHEN v_ids.COUNT = 0;
  FORALL i IN 1 .. v_ids.COUNT
   UPDATE employees SET salary = salary * 1.01 WHERE employee_id = v_ids(i);
 END LOOP;
 CLOSE c;
END;
/
ROLLBACK TO perf_test;
-- 11. Actual plan (requires privileges to read performance views)
SELECT /*+ gather_plan_statistics */ employee_id FROM employees
WHERE hire_date >= DATE '2025-01-15' AND hire_date < DATE '2025-01-16';
SELECT * FROM TABLE(DBMS_XPLAN.DISPLAY_CURSOR(NULL,NULL,'ALLSTATS LAST +PREDICATE'));
SELECT /*+ gather_plan_statistics */ employee_id FROM employees
WHERE TRUNC(hire_date) = DATE '2025-01-15';
SELECT * FROM TABLE(DBMS_XPLAN.DISPLAY_CURSOR(NULL,NULL,'ALLSTATS LAST +PREDICATE'));
-- 12. In session A: UPDATE employees SET salary=salary+1 WHERE employee_id=101;
-- In session B: SELECT employee_id FROM employees WHERE employee_id=101 FOR UPDATE NOWAIT;
-- B should receive a resource busy error while A holds the lock. ROLLBACK both sessions.
ROLLBACK;
