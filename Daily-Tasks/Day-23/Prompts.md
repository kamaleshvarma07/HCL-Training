# Day 23 generation prompts

Use synthetic fixtures only. Submit the following prompt to GitHub Copilot before reviewing its output.

> Generate compact first-pass Java 21 stream expressions and MySQL 8 SELECT statements for the numbered requirements below. Return one labeled code block per item, in order. Do not write files, run tools, or generate assertions. For D1–D3, `orders` is a List<Order> with record accessors buyer(), status() and amount() (BigDecimal). For D4–D6 the schema is Customer(customer_id, customer_name), Purchase(order_id, customer_id, status, amount DECIMAL), LineItem(order_id, line_no). Table identifiers are shop_customer, shop_order and shop_line.
>
> D1. Return exact total paid amount per buyer.  
> D2. Return the distinct names of buyers with a paid order, sorted alphabetically.  
> D3. Return a long count of paid and unpaid orders by boolean paid status, including zero for a missing status.  
> D4. Report each customer and the total paid amount, including customers with no paid orders. Sort by customer ID.  
> D5. Report IDs and total paid amounts for customers whose total is strictly greater than 10. Sort by customer ID.  
> D6. Report the number of paid orders per customer, including zero. Use the order-to-line join to include only orders with lines. Each paid order must count once. Sort by customer ID.
>
> Separately, generate four PEBT review candidates with the specified first-pass approach. The restrictions describe intentionally provisional approaches to review against edge cases. P1/P2 use transaction methods getType(), getDate(), getCategory() and getAmount(). P3/P4 use account(account_id, household_id), txn(txn_id, account_id, category_id, txn_type, amount, txn_date), category(category_id, category_key), and budget(budget_id, household_id, category_id, budget_month, limit_amount).
>
> P1. February 2026 expense totals per category. Assume the supplied ledger is already filtered by month. Use groupingBy with summingDouble.  
> P2. February 2026 expense totals per category, using BigDecimal. Assume one expense row per category and use toMap without a merge function.  
> P3. Report household 1 February 2026 budget spending, one row per budget. Use LEFT JOIN to account and txn, and put txn type and date restrictions in WHERE. Return category key and amount.  
> P4. Report household 1 February 2026 expense totals by category. Include txn_tag in the FROM joins for future tag metadata and sum at the joined grain. Return category key and amount.
