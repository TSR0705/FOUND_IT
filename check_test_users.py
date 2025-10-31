import sqlite3

# Connect to the database
conn = sqlite3.connect('FoundItBackend/foundit.db')
cursor = conn.cursor()

# Check for test users
print("Test users in database:")
cursor.execute("SELECT id, username, email FROM users WHERE email LIKE '%testuser%'")
for row in cursor.fetchall():
    print(f"  ID: {row[0]}, Username: {row[1]}, Email: {row[2]}")

conn.close()