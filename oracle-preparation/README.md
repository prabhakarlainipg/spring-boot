# Oracle SQL and PL/SQL — client interview preparation

Use Oracle Database 19c as the baseline. Confirm your client's version before using newer features. Run lab.sql in a disposable schema using SQL*Plus, SQLcl or SQL Developer Run Script. DDL commits implicitly. The examples have not been executed against an Oracle instance here.

## 1. Database foundations

A relational database models entities as tables, rows and columns. A primary key identifies a row. A foreign key references a primary or unique key. A schema is a collection of objects owned by a database user.

Normalization reduces anomalies. 1NF uses single values within attributes for the chosen domain. 2NF removes partial dependencies on composite candidate keys. 3NF removes inappropriate transitive dependencies of non-key attributes. BCNF requires each determinant of a nontrivial functional dependency to be a superkey. For example, store department names in departments and reference them from employees. Denormalization trades maintenance complexity for specific read benefits.

Oracle instance and database:
- An instance has memory and background processes. SGA is shared; PGA is process-private memory.
- Database files include data files, control files and online redo logs. Blocks form extents, which form segments. Tablespaces organize storage.
- The buffer cache holds blocks. The shared pool includes cached SQL and PL/SQL. DBW writes dirty buffers to data files. LGWR writes redo to online logs. CKPT coordinates checkpoints.
- Undo supports rollback and consistent reads. Redo supports recovery of changes, including changes to undo blocks.
- A CDB can contain pluggable databases. Applications normally use a schema in a PDB.

SQL categories: SELECT queries data. DML includes INSERT, UPDATE, DELETE and MERGE. DDL includes CREATE, ALTER, DROP and TRUNCATE. Oracle commits before syntactically valid DDL and after successful DDL. Transaction control includes COMMIT, ROLLBACK and SAVEPOINT. GRANT and REVOKE manage privileges.

NUMBER stores decimal numeric values. VARCHAR2 holds variable-length text. CHAR is fixed length. DATE includes time to seconds. TIMESTAMP adds fractional seconds. TIMESTAMP WITH TIME ZONE includes time-zone information. CLOB and BLOB hold large text and binary data.

## 2. SQL fundamentals

~~~sql
SELECT employee_id, first_name, salary
FROM employees
WHERE salary >= 5000
ORDER BY salary DESC, employee_id;
~~~

Logical query processing is approximately FROM/JOIN, WHERE, GROUP BY, HAVING, SELECT, DISTINCT, ORDER BY and row limiting. The optimizer chooses physical execution. Without ORDER BY, row order is not guaranteed. AND binds more tightly than OR. BETWEEN includes endpoints. LIKE uses % for any length and _ for one character.

NULL means missing or unknown. Use IS NULL and IS NOT NULL. WHERE retains only TRUE. Oracle treats an empty character string as NULL. Arithmetic with NULL generally yields NULL.

~~~sql
SELECT employee_id, NVL(commission_pct, 0) AS commission,
       CASE WHEN salary >= 10000 THEN 'HIGH' ELSE 'STANDARD' END AS band
FROM employees;
~~~

COALESCE returns the first non-null expression and short-circuits. NVL can involve implicit conversion. NULLIF(a,b) returns NULL when equal. Common functions include UPPER, LOWER, TRIM, SUBSTR, INSTR, LENGTH, ROUND and MOD. Date functions include ADD_MONTHS, MONTHS_BETWEEN, LAST_DAY and TRUNC.

~~~sql
SELECT employee_id FROM employees
WHERE hire_date >= DATE '2025-01-01'
  AND hire_date <  DATE '2026-01-01';
~~~

Half-open date ranges include all times in the period and can support a normal date index. Use explicit formats with TO_DATE, TO_TIMESTAMP and TO_CHAR. Avoid relying on NLS settings.

## 3. Joins and set operations

Inner joins return matches. Left joins preserve all left rows with nulls for missing matches. Right and full joins preserve corresponding unmatched sides. Cross joins produce combinations. Self joins use aliases for the same table.

~~~sql
SELECT e.employee_id, e.first_name, d.department_name
FROM employees e
LEFT JOIN departments d ON d.department_id = e.department_id;

SELECT e.first_name AS employee, m.first_name AS manager
FROM employees e
LEFT JOIN employees m ON m.employee_id = e.manager_id;
~~~

A WHERE predicate on the nullable side can remove unmatched rows. Put a condition in ON when it should constrain matches while preserving left rows. Check cardinality to avoid multiplying rows.

~~~sql
SELECT d.department_id FROM departments d
WHERE NOT EXISTS (
  SELECT 1 FROM employees e WHERE e.department_id = d.department_id
);
~~~

EXISTS tests for a match. NOT IN can yield UNKNOWN when its subquery contains NULL. UNION ALL concatenates results. UNION removes duplicates. INTERSECT returns common distinct rows. MINUS returns distinct rows in the first query absent from the second. Corresponding columns must have compatible type groups.

## 4. Aggregates and subqueries

COUNT(*) counts rows; COUNT(column) counts non-null values. SUM and AVG ignore null inputs and return NULL for no non-null inputs. GROUP BY forms groups; HAVING filters groups.

~~~sql
SELECT department_id, COUNT(*) AS headcount, AVG(salary) AS avg_salary
FROM employees
GROUP BY department_id
HAVING COUNT(*) >= 2;
~~~

A scalar subquery returns one value or NULL for zero rows; multiple rows raise an error. A correlated subquery references the outer query. The optimizer may transform it.

~~~sql
SELECT e.employee_id, e.salary FROM employees e
WHERE e.salary > (
  SELECT AVG(x.salary) FROM employees x
  WHERE x.department_id = e.department_id
);
~~~

A WITH clause names a query block. Oracle may inline or materialize it. Recursive subquery factoring uses an anchor and recursive member connected with UNION ALL. Oracle does not use the RECURSIVE keyword. ROLLUP adds hierarchical subtotals, CUBE generates all grouping combinations, and GROUPING SETS selects particular groupings. GROUPING distinguishes generated subtotal nulls from real nulls.

~~~sql
SELECT department_id, SUM(salary), GROUPING(department_id) AS is_total
FROM employees GROUP BY ROLLUP(department_id);
~~~

## 5. Analytic SQL

Analytics calculate across related rows without collapsing them. PARTITION BY defines groups, ORDER BY defines sequence, and a frame defines the rows used for calculation. Filter analytic results in an outer query in 19c.

~~~sql
SELECT * FROM (
  SELECT employee_id, department_id, salary,
         ROW_NUMBER() OVER (
           PARTITION BY department_id ORDER BY salary DESC, employee_id
         ) AS rn
  FROM employees
) WHERE rn <= 3;
~~~

ROW_NUMBER gives unique sequence numbers. RANK gives tied ranks with gaps. DENSE_RANK gives tied ranks without gaps. Use dense rank ordered by salary alone for top distinct salary levels. Use a tie-breaker for deterministic row numbers.

~~~sql
SELECT employee_id,
       SUM(salary) OVER (
         PARTITION BY department_id ORDER BY hire_date, employee_id
         ROWS BETWEEN UNBOUNDED PRECEDING AND CURRENT ROW
       ) AS running_salary,
       LAG(salary) OVER (
         PARTITION BY department_id ORDER BY hire_date, employee_id
       ) AS previous_salary
FROM employees;
~~~

LAG and LEAD access adjacent rows. FIRST_VALUE and LAST_VALUE depend on the frame. With ORDER BY, the default frame for applicable functions is RANGE BETWEEN UNBOUNDED PRECEDING AND CURRENT ROW, including peers. For the last value of the whole partition specify UNBOUNDED FOLLOWING. ROWS uses physical positions; RANGE uses ordering values. Other patterns include moving averages, percentiles, gaps and islands, conditional aggregation, PIVOT and UNPIVOT.

## 6. DML, constraints and transactions

INSERT adds rows, UPDATE changes them, DELETE removes them. MERGE conditionally updates or inserts. Ensure source rows do not cause multiple updates to the same target row. A MERGE does not replace a unique constraint under concurrency.

~~~sql
SAVEPOINT before_raise;
UPDATE employees SET salary = salary * 1.05 WHERE department_id = 10;
ROLLBACK TO before_raise;
~~~

COMMIT makes changes permanent and releases transaction locks. ROLLBACK undoes uncommitted changes. ROLLBACK TO restores a savepoint without ending the transaction. Choose commit boundaries at the business operation level.

Primary keys require uniqueness and non-null values. UNIQUE permits multiple nulls in a single-column key. Foreign keys enforce references. Indexing child foreign keys can reduce locking and scanning issues when parent keys change. CHECK rejects FALSE, and UNKNOWN can pass, so add NOT NULL when needed. Deferrable constraints can be checked at commit if declared and deferred.

DELETE is transactional and can fire row triggers. TRUNCATE is DDL with implicit commits and cannot be rolled back as ordinary DML. DROP removes the object. Sequences generate values independently of transaction rollback and can have gaps. Identity columns are another key-generation option.

ACID means atomicity, consistency, isolation and durability. Oracle's default READ COMMITTED provides statement-level read consistency. A query sees a consistent snapshot plus its own transaction's changes. Undo reconstructs older versions. Two successive queries can see different committed data. SERIALIZABLE provides transaction-level consistency and can raise ORA-08177 on conflicting writes. Read-only transactions provide consistent snapshots for queries.

~~~sql
SELECT employee_id, salary FROM employees
WHERE employee_id = 101 FOR UPDATE NOWAIT;
~~~

FOR UPDATE locks selected rows until transaction end or relevant rollback. NOWAIT raises immediately if locked. WAIT n bounds waiting. SKIP LOCKED can support competing workers with careful queue design. Deadlocks can cause ORA-00060. Acquire locks consistently and handle rollback deliberately.

## 7. Schema objects and hierarchy

A view stores a query definition. Some views are updatable under restrictions. A materialized view stores results and needs refresh. Refresh may be complete or fast when eligible, on demand or on commit depending on definition. Query rewrite requires eligibility and configuration.

B-tree indexes support selective equality and range access. Composite index order should reflect access patterns, particularly leading columns. Skip scans are sometimes possible. A covering index can avoid table access. Function-based indexes support expressions such as UPPER(first_name). Bitmap indexes can suit analytical workloads and are generally unsuitable for frequently updated OLTP tables. Indexes consume space and add DML overhead.

~~~sql
CREATE INDEX ix_emp_dept_salary ON employees(department_id, salary);
CREATE INDEX ix_emp_upper_name ON employees(UPPER(first_name));
~~~

Partitioning divides large tables or indexes by range, list, hash or combinations. Pruning can reduce scanned data. Local indexes align with table partitions; global indexes span partitions. Availability and licensing depend on deployment.

~~~sql
SELECT employee_id, first_name, LEVEL AS depth,
       SYS_CONNECT_BY_PATH(first_name, '/') AS path
FROM employees
START WITH manager_id IS NULL
CONNECT BY NOCYCLE PRIOR employee_id = manager_id;
~~~

NOCYCLE prevents infinite traversal of loops. CONNECT_BY_ISCYCLE identifies cycle-related rows.

## 8. PL/SQL fundamentals

PL/SQL adds procedural control, variables, exceptions and stored program units to SQL. An anonymous block has optional DECLARE, required BEGIN and END, and optional EXCEPTION. The slash on its own line is a client command in script mode.

~~~sql
SET SERVEROUTPUT ON
DECLARE
  v_salary employees.salary%TYPE;
BEGIN
  SELECT salary INTO v_salary FROM employees WHERE employee_id = 101;
  DBMS_OUTPUT.PUT_LINE('Salary: ' || v_salary);
EXCEPTION
  WHEN NO_DATA_FOUND THEN
    DBMS_OUTPUT.PUT_LINE('Employee missing');
END;
/
~~~

%TYPE anchors a variable to a column or variable type. %ROWTYPE declares a record matching a row structure. SELECT INTO expects exactly one row. Zero rows raises NO_DATA_FOUND; multiple rows raises TOO_MANY_ROWS. An aggregate without GROUP BY normally returns one row even on empty input. Control structures include IF, ELSIF, CASE, LOOP, WHILE and numeric FOR.

~~~sql
DECLARE
  CURSOR c_emp IS SELECT employee_id FROM employees WHERE department_id = 10;
  v_id employees.employee_id%TYPE;
BEGIN
  OPEN c_emp;
  LOOP
    FETCH c_emp INTO v_id;
    EXIT WHEN c_emp%NOTFOUND;
    DBMS_OUTPUT.PUT_LINE(v_id);
  END LOOP;
  CLOSE c_emp;
END;
/
~~~

Cursor FOR loops open, fetch and close automatically. Explicit cursors provide manual control. Attributes include %FOUND, %NOTFOUND, %ROWCOUNT and %ISOPEN. After DML, SQL%ROWCOUNT gives affected rows. Read implicit cursor attributes immediately after relevant SQL.

## 9. Procedures, functions and packages

A procedure performs an operation and can return values through OUT or IN OUT parameters. A function returns a value. SQL-callable functions have restrictions. Avoid side effects because SQL evaluation count and order can vary. Packages have a specification for public declarations and a body for implementation and private members.

~~~sql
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
    IF SQL%ROWCOUNT = 0 THEN
      RAISE_APPLICATION_ERROR(-20002, 'Employee not found');
    END IF;
  END raise_salary;
  FUNCTION annual_salary(p_id IN NUMBER) RETURN NUMBER IS
    v_salary employees.salary%TYPE;
  BEGIN
    SELECT salary INTO v_salary FROM employees WHERE employee_id = p_id;
    RETURN v_salary * 12;
  END annual_salary;
END pay_api;
/
~~~

The caller controls the transaction. IN is the default mode. Overloading permits distinguishable signatures. Package state can persist per session, which matters with connection pools. AUTHID DEFINER and AUTHID CURRENT_USER control privilege and name-resolution behavior. Definer's rights is the default. Stored definer-rights code generally needs direct object grants for static SQL.

## 10. Exceptions and diagnostics

Predefined exceptions include NO_DATA_FOUND, TOO_MANY_ROWS, ZERO_DIVIDE, DUP_VAL_ON_INDEX and INVALID_NUMBER. PRAGMA EXCEPTION_INIT associates a named exception with an Oracle error. RAISE propagates an exception. RAISE_APPLICATION_ERROR uses codes from -20000 through -20999.

Use SQLCODE, SQLERRM, DBMS_UTILITY.FORMAT_ERROR_STACK and FORMAT_ERROR_BACKTRACE for diagnostics. In WHEN OTHERS, log appropriate context and re-raise unless recovery is intentional. A failing SQL statement is rolled back at statement level. An unhandled exception from a submitted PL/SQL call can roll back the call's work at the host/database statement boundary. Previously committed work remains committed.

~~~sql
BEGIN
  pay_api.raise_salary(101, 5);
EXCEPTION
  WHEN OTHERS THEN
    DBMS_OUTPUT.PUT_LINE(DBMS_UTILITY.FORMAT_ERROR_BACKTRACE);
    RAISE;
END;
/
ROLLBACK;
~~~

Inspect compilation errors with SHOW ERRORS or USER_ERRORS. USER_OBJECTS reports status and USER_SOURCE contains stored source. DBMS_APPLICATION_INFO instruments module and action names.

## 11. Collections and bulk processing

Associative arrays are indexed by integers or strings. Nested tables can be sparse after deletions. Varrays have a declared maximum size and are dense. Methods include COUNT, FIRST, LAST, EXISTS, NEXT, PRIOR, EXTEND and DELETE, depending on type.

Prefer one set-based SQL statement when possible. BULK COLLECT fetches batches and FORALL sends DML binds in batches, reducing context switches. Bound memory with LIMIT on an explicit cursor.

~~~sql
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
      UPDATE employees SET salary = salary * 1.01
      WHERE employee_id = v_ids(i);
  END LOOP;
  CLOSE c;
END;
/
ROLLBACK;
~~~

FORALL is a bulk DML statement. For sparse collections use INDICES OF or VALUES OF as appropriate. SAVE EXCEPTIONS continues iterations after errors and raises ORA-24381 afterward. Inspect SQL%BULK_EXCEPTIONS for ERROR_INDEX and ERROR_CODE, and SQL%BULK_ROWCOUNT for affected rows per iteration. Decide whether to roll back partial work. Bulk SQL does not support remote tables, and parallel DML is disabled with bulk SQL.

## 12. Dynamic SQL and security

Static SQL is preferable when structure is known. Native dynamic SQL uses EXECUTE IMMEDIATE for known bind and result shapes. OPEN FOR can return a dynamic query through a ref cursor. DBMS_SQL supports unknown column counts or types at compile time.

~~~sql
DECLARE
  v_count NUMBER;
  v_dept NUMBER := 10;
BEGIN
  EXECUTE IMMEDIATE
    'SELECT COUNT(*) FROM employees WHERE department_id = :d'
    INTO v_count USING v_dept;
  DBMS_OUTPUT.PUT_LINE(v_count);
END;
/
~~~

Bind data values. Identifiers cannot be bound. Use an explicit allowlist and appropriate DBMS_ASSERT validation for dynamic identifiers. Never concatenate untrusted values into SQL. Grant only required privileges or execute rights on APIs. Roles are generally disabled in definer-rights stored code. Protect sensitive data in logs. Understand auditing, encryption and masking.

## 13. Triggers

Triggers run automatically on events. DML triggers can run BEFORE or AFTER at statement or row level. Row triggers use :OLD and :NEW. Statement triggers fire once per statement even if no rows match. Compound triggers share state across timing sections for one statement.

~~~sql
CREATE OR REPLACE TRIGGER trg_salary_audit
AFTER UPDATE OF salary ON employees
FOR EACH ROW
BEGIN
  INSERT INTO salary_audit(employee_id, old_salary, new_salary, changed_at)
  VALUES (:NEW.employee_id, :OLD.salary, :NEW.salary, SYSTIMESTAMP);
END;
/
~~~

Ordinary triggers participate in the transaction and cannot commit or roll back it. A row trigger querying or modifying its own mutating table can raise ORA-04091. Consider compound triggers with after-statement processing or redesign. Autonomous transactions are independent and can commit separately, with consistency and deadlock risks. Use only for justified cases.

## 14. Performance and execution plans

Start with actual SQL, representative bind values, row counts, elapsed time, logical reads and waits. Measure before and after. The optimizer estimates cardinalities using statistics and chooses access paths and join methods. Low estimated cost does not guarantee speed.

~~~sql
SELECT /*+ gather_plan_statistics */ employee_id, salary
FROM employees WHERE department_id = 10;

SELECT * FROM TABLE(
  DBMS_XPLAN.DISPLAY_CURSOR(NULL, NULL, 'ALLSTATS LAST +PREDICATE')
);
~~~

Run the query to completion before inspecting the cursor. DISPLAY_CURSOR requires access to relevant dynamic performance views. EXPLAIN PLAN produces estimates and may differ from the executed cursor. Compare E-Rows with A-Rows, Starts, buffers and predicates. Identify the first major estimation mismatch.

Access paths include full table scan, index unique scan, range scan, full scan and fast full scan. Full scans can be optimal for large fractions of a table. Nested loops suit small driving sets with efficient inner lookups. Hash joins often suit larger equijoins. Sort merge joins can help certain joins.

Tune by selecting needed columns and rows, using set-based SQL, checking join cardinality and removing unnecessary DISTINCT. Avoid applying functions to indexed columns when a safe range rewrite is possible. Match bind types to column types. Consider function-based indexes when appropriate. Gather statistics with DBA coordination. Histograms can help skew; extended statistics can help correlated columns. Bind peeking and adaptive cursor sharing can produce different child cursors. Investigate blocking, I/O, CPU and temporary space. AWR, ASH and SQL Monitor require appropriate access and licensing.

~~~sql
SELECT employee_id FROM employees
WHERE hire_date >= DATE '2025-01-15'
  AND hire_date < DATE '2025-01-16';
~~~

This range can use a normal hire_date index, while TRUNC(hire_date) may require a function-based index or different plan.

## 15. Advanced production concepts

Readers usually do not block writers. Writers can block writers on the same row. Undo retention and workload affect long queries and ORA-01555 snapshot too old. Investigate undo pressure and duration.

Flashback Query can query historical committed data using AS OF SCN or TIMESTAMP when sufficient history and privileges exist. History is limited by undo or configured archival features.

~~~sql
SELECT employee_id, salary FROM employees
AS OF TIMESTAMP (SYSTIMESTAMP - INTERVAL '5' MINUTE)
WHERE employee_id = 101;
~~~

Bulk loads may use direct-path INSERT with restrictions and different locking behavior. External tables expose external data through SQL. SQL*Loader loads data. Reconcile counts and rejected records. Materialized views can accelerate repeated aggregations at refresh cost.

PL/SQL optimization and native compilation can help specific workloads. RESULT_CACHE requires understanding dependencies and session context. DETERMINISTIC promises equal results for equal inputs; do not declare it for functions dependent on mutable state. SQL calling PL/SQL functions can add context switches. Pipelined table functions stream rows to SQL with optimizer trade-offs. SYS_REFCURSOR is a weakly typed result handle.

~~~sql
CREATE OR REPLACE PROCEDURE get_department_employees(
  p_dept IN NUMBER, p_rows OUT SYS_REFCURSOR
) AS
BEGIN
  OPEN p_rows FOR
    SELECT employee_id, first_name, salary FROM employees
    WHERE department_id = p_dept ORDER BY employee_id;
END;
/
~~~

SQL trace and TKPROF help identify statement costs with appropriate access. RMAN backs up and restores files; media recovery applies redo. ARCHIVELOG supports point-in-time recovery with appropriate backups and logs. Data Guard maintains standby databases for availability and disaster recovery. RAC allows multiple instances to access a shared database. Developers should understand recovery objectives and deployment rollback plans.

## 16. Interview questions and answers

1. WHERE versus HAVING? WHERE filters input rows; HAVING filters groups.
2. UNION versus UNION ALL? UNION removes duplicates; UNION ALL preserves them.
3. Why can NOT IN surprise you? NULL can make comparisons UNKNOWN. Use NOT EXISTS for a matching anti-join.
4. COUNT(*) versus COUNT(col)? The first counts rows, the second non-null values.
5. ROW_NUMBER, RANK, DENSE_RANK? Unique numbering, tied ranks with gaps, tied ranks without gaps.
6. Primary key versus unique? A primary key also requires non-null values. One primary key and multiple unique constraints are possible.
7. DELETE versus TRUNCATE? DELETE is transactional DML. TRUNCATE is DDL with implicit commits.
8. What is a transaction? A logical unit of work ending in commit or rollback.
9. What is read consistency? Queries see a consistent snapshot, using undo when needed.
10. Why bind variables? They separate values from SQL text and can improve cursor sharing.
11. What is a composite index? An index on multiple columns or expressions. Order reflects access patterns.
12. What causes ORA-01555? Required older undo information is no longer available for a consistent read.
13. What is a package? A specification exposes public items and a body implements them.
14. What is a mutating table error? Prohibited access to a table being modified by the triggering statement.
15. BULK COLLECT versus FORALL? One fetches batches; the other batches DML binds.
16. Why avoid COMMIT in reusable procedures? It can break the caller's transaction boundary.
17. What is an autonomous transaction? An independent transaction whose commit does not commit the parent.
18. How do you diagnose a slow query? Reproduce with representative values, inspect actual plan and waits, compare estimates and actual rows, change one factor and remeasure.
19. What is a deadlock? A cycle of sessions waiting for resources held by each other. Oracle detects it and reports an error to a participant.
20. What does SELECT INTO do on no rows? It raises NO_DATA_FOUND unless the query still produces a row, such as a scalar aggregate.
21. Why can a sequence have gaps? Rollbacks, caching and concurrent use.
22. What is the difference between ROWS and RANGE? ROWS uses row positions; RANGE uses ordering values and includes peers.

## 17. Practice assignments

1. Find employees earning above their department average.
2. Find departments with no employees.
3. Find the second highest distinct salary.
4. Return top two earners per department with an explicit tie policy.
5. Show each employee's manager and hierarchy depth.
6. Calculate running salary totals ordered by hire date and ID.
7. Find duplicate first names and counts.
8. Write a procedure rejecting invalid raises and missing employees.
9. Implement a salary audit trigger and verify rollback removes both changes.
10. Compare row-by-row, set-based and bounded bulk updates.
11. Explain an actual plan for a date range query and compare a function-wrapped version.
12. Open two sessions, update the same row and observe blocking and NOWAIT. Roll back both.

## 18. Four-week schedule

Week 1: foundations, SQL basics, joins, grouping and subqueries. Solve 1–3 and explain NULL semantics.
Week 2: analytics, transactions, constraints, indexes and plans. Solve 4–7 and 11–12.
Week 3: PL/SQL blocks, cursors, packages, exceptions, triggers and bulk operations. Solve 8–10.
Week 4: dynamic SQL, security, advanced diagnosis and mock interviews. Rebuild the lab from memory.

Readiness check: write queries without autocomplete, explain NULLs and ties, demonstrate transaction behavior, read an actual plan, and discuss error handling and privilege boundaries.

## Oracle references

- [Database Concepts 19c](https://docs.oracle.com/en/database/oracle/oracle-database/19/cncpt/)
- [SQL Language Reference 19c](https://docs.oracle.com/en/database/oracle/oracle-database/19/sqlrf/)
- [PL/SQL Language Reference 19c](https://docs.oracle.com/en/database/oracle/oracle-database/19/lnpls/)
- [Bulk SQL and Bulk Binding](https://docs.oracle.com/en/database/oracle/oracle-database/19/lnpls/bulk-sql-and-bulk-binding.html)
- [SQL Tuning Guide 19c](https://docs.oracle.com/en/database/oracle/oracle-database/19/tgsql/)
- [Database Performance Tuning Guide 19c](https://docs.oracle.com/en/database/oracle/oracle-database/19/tgdba/)
