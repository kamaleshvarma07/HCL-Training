# Day 23 Copilot validation log

Source: GitHub Copilot Chat, local session record `11713355-3e68-402f-bd78-c4deefdaa44f`. The chat asked for Java 1–3 and SQL 1–3 from the six existing written requirements. These map in order to D1–D6 in [Prompts.md](Prompts.md). The six snippets below are the original Copilot response.

## Java 1

```java
Map<String, BigDecimal> totals = orders.stream()
    .filter(order -> "PAID".equalsIgnoreCase(order.status()))
    .collect(Collectors.groupingBy(
        Order::buyer,
        TreeMap::new,
        Collectors.reducing(BigDecimal.ZERO, Order::amount, BigDecimal::add)
    ));
```

## Java 2

```java
List<String> buyers = orders.stream()
    .filter(order -> "PAID".equalsIgnoreCase(order.status()))
    .map(Order::buyer)
    .distinct()
    .sorted()
    .toList();
```

## Java 3

```java
Map<Boolean, Long> counts = orders.stream()
    .collect(Collectors.partitioningBy(
        order -> "PAID".equalsIgnoreCase(order.status()),
        Collectors.counting()
    ));
```

## SQL 1

```sql
SELECT
    c.customer_id,
    c.customer_name,
    COALESCE(SUM(o.amount), 0.00) AS total_paid_amount
FROM shop_customer AS c
LEFT JOIN shop_order AS o
    ON o.customer_id = c.customer_id
   AND o.status = 'PAID'
GROUP BY c.customer_id, c.customer_name
ORDER BY c.customer_id;
```

## SQL 2

```sql
SELECT
    customer_id,
    SUM(amount) AS total_paid_amount
FROM shop_order
WHERE status = 'PAID'
GROUP BY customer_id
HAVING SUM(amount) > 10.00
ORDER BY customer_id;
```

## SQL 3

```sql
SELECT
    c.customer_id,
    c.customer_name,
    COUNT(DISTINCT po.order_id) AS paid_order_count
FROM shop_customer AS c
LEFT JOIN (
    SELECT DISTINCT
        o.order_id,
        o.customer_id
    FROM shop_order AS o
    INNER JOIN shop_line AS l
        ON l.order_id = o.order_id
    WHERE o.status = 'PAID'
) AS po
    ON po.customer_id = c.customer_id
GROUP BY c.customer_id, c.customer_name
ORDER BY c.customer_id;
```

## Review and corrections

| Solution | Comparison with the prompt | Disposition |
| --- | --- | --- |
| Java 1 / D1 | Paid filter, buyer grouping, and exact BigDecimal addition meet the requirement. The TreeMap also orders the keys. | Accepted with string status. For the enum fixture, use the predicate below. |
| Java 2 / D2 | Filters paid orders before mapping, removes duplicate buyers, and sorts the names. | Accepted with string status. For the enum fixture, use the predicate below. |
| Java 3 / D3 | Boolean partitioning and counting return both keys, including missing-status and empty-input cases. | Accepted with string status. For the enum fixture, use the predicate below. |
| SQL 1 / D4 | Starts with all customers, keeps the status filter in ON, groups by both customer columns, and uses COALESCE for zero. | Accepted unchanged. |
| SQL 2 / D5 | Filters individual rows by paid status in WHERE and applies the strict threshold to the aggregate in HAVING. | Accepted unchanged. |
| SQL 3 / D6 | The inner join requires a line. Deduplication prevents a multi-line order from contributing twice. The outer join preserves zero-count customers. The customer name is an additional identifying column. | Accepted unchanged. |

The three original Java snippets used `String.equalsIgnoreCase`. Direct compilation against the existing `Order.status()` enum failed with `Status cannot be converted to String`. With the same fixture values exposed as strings, the original snippets compiled and passed. Replacing only the status predicate at each site made all three pass against the existing enum fixture as well. The prompt specifies a status accessor and leaves its return type open. The original snippets perform no external mutation.

```java
order -> order.status() == Status.PAID
```

SQL 3 must exclude paid orders without a matching `shop_line` because D6 explicitly says to include only orders with lines. Paid orders 2 (Ada) and 7 (Drew) had no line rows. Each customer therefore had one qualifying order. Ada's qualifying order 1 had two lines and counted once. All five customers appeared. The original query uses DISTINCT at two levels, which is redundant for this report. Its result is correct. All three original queries are SELECT-only and were run against the session-local synthetic tables on an isolated MySQL instance.

## Observed execution

The Java run used the order rows and known answers in [StreamPipelineCheck.java](StreamPipelineCheck.java), with the status-type adaptation described above. MySQL loaded the setup section of [reports.sql](reports.sql) in the same connection as each original query. The verifier asserted every returned row, including SQL 3's additional customer name column. The earlier [PEBT log](../../Project/Personal-Expense-Budget-Tracker/AI-USAGE.md) records the four separate Codex corrections.

```text
Java 1 original on enum fixture: 31: error: method equalsIgnoreCase in class String cannot be applied to given types;
strings: PASS Java 1 {Ada=0.30, Ben=10.00, Drew=10.01}
enum-fix: PASS Java 1 {Ada=0.30, Ben=10.00, Drew=10.01}
Java 2 original on enum fixture: 31: error: method equalsIgnoreCase in class String cannot be applied to given types;
strings: PASS Java 2 [Ada, Ben, Drew]
enum-fix: PASS Java 2 [Ada, Ben, Drew]
Java 3 original on enum fixture: 32: error: method equalsIgnoreCase in class String cannot be applied to given types;
strings: PASS Java 3 mixed {false=2, true=5}
PASS Java 3 paid only {false=0, true=1}
PASS Java 3 empty {false=0, true=0}
enum-fix: PASS Java 3 mixed {false=2, true=5}
PASS Java 3 paid only {false=0, true=1}
PASS Java 3 empty {false=0, true=0}
MySQL 8.0.46
PASS SQL 1 original
1	Ada	0.30
2	Ben	10.00
3	Cy	0.00
4	Drew	10.01
5	Eve	0.00
PASS SQL 2 original
4	10.01
PASS SQL 3 original
1	Ada	1
2	Ben	1
3	Cy	0
4	Drew	1
5	Eve	0
PASS paid orders without matching lines (excluded)
2
7
```
