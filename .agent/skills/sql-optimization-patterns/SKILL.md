---
name: sql-optimization-patterns
description: Transform slow database queries into lightning-fast operations through systematic optimization, proper indexing, and query plan analysis.
source: wshobson/agents
---

# SQL Optimization Patterns

Transform slow database queries into lightning-fast operations through systematic optimization, proper indexing, and query plan analysis.

## When to Use This Skill

- Debugging slow-running queries
- Designing performant database schemas
- Optimizing application response times
- Reducing database load and costs
- Improving scalability for growing datasets
- Analyzing EXPLAIN query plans
- Implementing efficient indexes
- Resolving N+1 query problems

## Core Concepts

### 1. Query Execution Plans (EXPLAIN)

Understanding EXPLAIN output is fundamental to optimization.

**MySQL EXPLAIN:**
```sql
-- 基本 EXPLAIN
EXPLAIN SELECT * FROM users WHERE email = 'user@example.com';

-- 格式化输出
EXPLAIN FORMAT=JSON SELECT u.*, o.order_total
FROM users u
JOIN orders o ON u.id = o.user_id
WHERE u.created_at > DATE_SUB(NOW(), INTERVAL 30 DAY);
```

**Key Metrics to Watch:**
- `type: ALL` - Full table scan (usually slow for large tables)
- `type: ref` - Using index (good)
- `type: eq_ref` - Using unique index (best for joins)
- `possible_keys` - Indexes MySQL could use
- `key` - Index actually used
- `rows` - Estimated rows examined
- `Extra: Using index` - Index-only scan (excellent)
- `Extra: Using filesort` - Extra sorting needed (can be slow)
- `Extra: Using temporary` - Using temp table (can be slow)

### 2. Index Strategies

Indexes are the most powerful optimization tool.

**MySQL Index Types:**
- **B-Tree**: Default, good for equality and range queries
- **FULLTEXT**: Full-text search
- **SPATIAL**: Geometric data (GIS)

```sql
-- 标准 B-Tree 索引
CREATE INDEX idx_users_email ON users(email);

-- 复合索引 (顺序很重要!)
CREATE INDEX idx_orders_user_status ON orders(user_id, status);

-- 前缀索引 (适用于长字符串)
CREATE INDEX idx_users_email_prefix ON users(email(20));

-- 全文索引
CREATE FULLTEXT INDEX idx_posts_content ON posts(title, body);

-- 唯一索引
CREATE UNIQUE INDEX idx_users_email_unique ON users(email);
```

### 3. Query Optimization Patterns

**Avoid SELECT *:**
```sql
-- Bad: Fetches unnecessary columns
SELECT * FROM users WHERE id = 123;

-- Good: Fetch only what you need
SELECT id, email, name FROM users WHERE id = 123;
```

**Use WHERE Clause Efficiently:**
```sql
-- Bad: Function prevents index usage
SELECT * FROM users WHERE LOWER(email) = 'user@example.com';

-- Good: Store normalized data
SELECT * FROM users WHERE email = 'user@example.com';

-- Or use generated column with index
ALTER TABLE users ADD COLUMN email_lower VARCHAR(255) 
    GENERATED ALWAYS AS (LOWER(email)) STORED;
CREATE INDEX idx_users_email_lower ON users(email_lower);
```

**Optimize JOINs:**
```sql
-- Good: Filter before join using subquery
SELECT u.name, o.total
FROM (SELECT * FROM users WHERE created_at > '2024-01-01') u
JOIN orders o ON u.id = o.user_id;
```

## Optimization Patterns

### Pattern 1: Eliminate N+1 Queries

**Problem: N+1 Query Anti-Pattern (in MyBatis-Plus):**
```java
// Bad: Executes N+1 queries
List<User> users = userMapper.selectList(wrapper);
for (User user : users) {
    List<Order> orders = orderMapper.selectByUserId(user.getId());
    // Process orders
}
```

**Solution: Use JOINs or Batch Loading:**
```java
// Good: Single query with JOIN (通过自定义 SQL 或 XML)
// 或使用 MyBatis-Plus 的 selectMaps + JOIN

// Better: Batch load orders
List<Long> userIds = users.stream().map(User::getId).toList();
LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
wrapper.in(Order::getUserId, userIds);
List<Order> allOrders = orderMapper.selectList(wrapper);

// Group by user_id
Map<Long, List<Order>> ordersByUser = allOrders.stream()
    .collect(Collectors.groupingBy(Order::getUserId));
```

### Pattern 2: Optimize Pagination

**Bad: OFFSET on Large Tables:**
```sql
-- Slow for large offsets
SELECT * FROM users ORDER BY created_at DESC LIMIT 20 OFFSET 100000;
```

**Good: Cursor-Based Pagination:**
```sql
-- Much faster: Use cursor (last seen ID)
SELECT * FROM users 
WHERE created_at < '2024-01-15 10:30:00'
ORDER BY created_at DESC 
LIMIT 20;

-- 需要索引
CREATE INDEX idx_users_created ON users(created_at DESC);
```

### Pattern 3: Aggregate Efficiently

**Optimize COUNT Queries:**
```sql
-- Bad: Counts all rows
SELECT COUNT(*) FROM orders;  -- Slow on large tables

-- Good: Filter before counting
SELECT COUNT(*) FROM orders 
WHERE created_at > DATE_SUB(NOW(), INTERVAL 7 DAY);

-- 使用覆盖索引
CREATE INDEX idx_orders_created ON orders(created_at);
```

**Optimize GROUP BY:**
```sql
-- Better: Filter first, then group
SELECT user_id, COUNT(*) as order_count
FROM orders 
WHERE status = 'completed'
GROUP BY user_id
HAVING COUNT(*) > 10;

-- Best: Use covering index
CREATE INDEX idx_orders_user_status ON orders(user_id, status);
```

### Pattern 4: Subquery Optimization

**Transform Correlated Subqueries:**
```sql
-- Bad: Correlated subquery (runs for each row)
SELECT u.name, u.email,
    (SELECT COUNT(*) FROM orders o WHERE o.user_id = u.id) as order_count
FROM users u;

-- Good: JOIN with aggregation
SELECT u.name, u.email, COUNT(o.id) as order_count
FROM users u
LEFT JOIN orders o ON o.user_id = u.id
GROUP BY u.id, u.name, u.email;
```

### Pattern 5: Batch Operations

**Batch INSERT:**
```sql
-- Bad: Multiple individual inserts
INSERT INTO users (name, email) VALUES ('Alice', 'alice@example.com');
INSERT INTO users (name, email) VALUES ('Bob', 'bob@example.com');

-- Good: Batch insert
INSERT INTO users (name, email) VALUES 
    ('Alice', 'alice@example.com'),
    ('Bob', 'bob@example.com'),
    ('Carol', 'carol@example.com');
```

**MyBatis-Plus Batch:**
```java
// Good: Use saveBatch
userService.saveBatch(userList, 1000);  // Batch size 1000
```

## Advanced Techniques

### Index Optimization for MySQL

```sql
-- 分析索引使用情况
SHOW INDEX FROM users;

-- 查看查询执行计划
EXPLAIN ANALYZE SELECT * FROM users WHERE email = 'test@example.com';

-- 优化表 (更新统计信息)
ANALYZE TABLE users;
OPTIMIZE TABLE users;
```

### Slow Query Log

```sql
-- 开启慢查询日志
SET GLOBAL slow_query_log = 'ON';
SET GLOBAL long_query_time = 1;  -- 超过1秒的查询

-- 查看慢查询
SHOW GLOBAL STATUS LIKE 'Slow_queries';
```

## Best Practices

1. **Index Selectively**: Too many indexes slow down writes
2. **Monitor Query Performance**: Use slow query logs
3. **Keep Statistics Updated**: Run `ANALYZE TABLE` regularly
4. **Use Appropriate Data Types**: Smaller types = better performance
5. **Normalize Thoughtfully**: Balance normalization vs performance
6. **Cache Frequently Accessed Data**: Use Redis caching
7. **Connection Pooling**: Use Druid or HikariCP
8. **Regular Maintenance**: Optimize tables, rebuild indexes

## Common Pitfalls

- **Over-Indexing**: Each index slows down INSERT/UPDATE/DELETE
- **Unused Indexes**: Waste space and slow writes
- **Missing Indexes**: Slow queries, full table scans
- **Implicit Type Conversion**: Prevents index usage
- **OR Conditions**: Can't use indexes efficiently
- **LIKE with Leading Wildcard**: `LIKE '%abc'` can't use index
- **Function in WHERE**: Prevents index usage unless functional index exists

## MySQL-Specific Tips

```sql
-- 查找缺失索引
SELECT * FROM information_schema.TABLES 
WHERE TABLE_SCHEMA = 'your_database' 
  AND TABLE_ROWS > 10000;

-- 查找未使用的索引 (需要开启 performance_schema)
SELECT * FROM sys.schema_unused_indexes;

-- 查找重复索引
SELECT * FROM sys.schema_redundant_indexes;
```
