import sqlite3

# Connect to the database
conn = sqlite3.connect('FoundItBackend/foundit.db')
cursor = conn.cursor()

# Check users
print("Users in database:")
cursor.execute("SELECT username, email FROM users LIMIT 10")
for row in cursor.fetchall():
    print(f"  {row[0]} - {row[1]}")

# Check items
print("\nItems in database:")
cursor.execute("SELECT name, category, type FROM items LIMIT 10")
for row in cursor.fetchall():
    print(f"  {row[0]} - {row[1]} ({row[2]})")

# Count total records
cursor.execute("SELECT COUNT(*) FROM users")
user_count = cursor.fetchone()[0]
cursor.execute("SELECT COUNT(*) FROM items")
item_count = cursor.fetchone()[0]

print(f"\nTotal users: {user_count}")
print(f"Total items: {item_count}")

conn.close()