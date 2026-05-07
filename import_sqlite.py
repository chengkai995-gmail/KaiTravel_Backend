import sqlite3
import subprocess
import json

# 讀取 SQLite 資料
conn = sqlite3.connect('/Users/kai/Downloads/demo/pb_data/data.db')
conn.row_factory = sqlite3.Row
cursor = conn.cursor()
cursor.execute("SELECT name, notice, plate, employee_id FROM lion_lpr")
rows = cursor.fetchall()
conn.close()

print(f"共 {len(rows)} 筆資料待匯入")

# 產生 SQL INSERT 語句
sql_lines = []
for i, row in enumerate(rows):
    name = row['name'].replace("'", "''")
    notice = row['notice'].replace("'", "''")
    plate = row['plate'].replace("'", "''")
    employee_id = row['employee_id'].replace("'", "''")
    # email 用 employee_id 產生（因為原始資料沒有 email）
    email = f"user_{employee_id}@placeholder.com" if employee_id else f"user_{i}@placeholder.com"
    # 預設密碼 1234，role 為 EMPLOYEE
    sql_lines.append(
        f"INSERT INTO users (role_type, name, email, password, employee_id, notice, plate) "
        f"VALUES ('EMPLOYEE', '{name}', '{email}', '1234', '{employee_id}', '{notice}', '{plate}');"
    )

sql = "\n".join(sql_lines)

# 寫入暫存 SQL 檔
with open('/tmp/import_users.sql', 'w') as f:
    f.write(sql)

print(f"SQL 已寫入 /tmp/import_users.sql")
print("前 3 筆預覽：")
for line in sql_lines[:3]:
    print(line)

