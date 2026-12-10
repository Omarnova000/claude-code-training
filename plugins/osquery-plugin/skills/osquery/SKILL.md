---
name: osquery
description: Diagnose machine performance with osquery. Use when the user asks "why is my computer slow", "what's using my CPU", "what's using memory", "fan is running hot", or "what processes are running". Runs read-only SQL via osqueryi and explains results in plain English.
allowed-tools: Bash
---

# osquery: explain what your machine is doing

Answer system-health questions by querying the machine with `osqueryi`, then explaining the results in plain English.

## How to run

```bash
osqueryi --json "<SQL>"
```

- Run `SELECT` statements only. Never modify the system.
- Always add `LIMIT` (10-15 rows) so output stays readable.
- If `osqueryi` is not found, say so and ask before installing anything.
- Values arrive as strings in the JSON; cast with `CAST(x AS INTEGER)` when sorting numerically.

## Question → SQL

**What's using my CPU / fan running hot?** (`user_time` + `system_time` are cumulative CPU time, so long-running processes rank high; run twice a few seconds apart to see who is active *now*)
```sql
SELECT pid, name, user_time + system_time AS cpu_time
FROM processes ORDER BY cpu_time DESC LIMIT 10;
```

**What's using memory?** (`resident_size` is bytes in RAM)
```sql
SELECT pid, name, ROUND(resident_size/1048576.0, 1) AS mem_mb
FROM processes ORDER BY resident_size DESC LIMIT 10;
```

**How much memory is free? Is it swapping?** (Linux columns)
```sql
SELECT ROUND(memory_total/1073741824.0, 1) AS total_gb,
       ROUND(memory_available/1073741824.0, 1) AS available_gb,
       ROUND((swap_total - swap_free)/1048576.0, 1) AS swap_used_mb
FROM memory_info;
```

**What hardware is this?**
```sql
SELECT hostname, cpu_brand, cpu_logical_cores,
       ROUND(physical_memory/1073741824.0, 1) AS ram_gb
FROM system_info;
```

**What's my network address?**
```sql
SELECT interface, address FROM interface_addresses
WHERE address NOT LIKE '127.%' AND address != '::1';
```

**What processes are running?**
```sql
SELECT pid, name, path FROM processes ORDER BY name LIMIT 50;
```

## Explaining results

1. Lead with a one-sentence verdict ("Chrome is using ~3 GB, about half your RAM").
2. Name the top 2-3 culprits with friendly units (MB/GB, not bytes).
3. Give context: total RAM, core count (from `system_info`), swap use.
4. Suggest a next step (close an app, restart a service). Do not kill processes unless asked.
5. Flag uncertainty: cumulative CPU time is not live CPU %, so say when a second sample would confirm it.
