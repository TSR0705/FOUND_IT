import sqlite3

# Connect to the database
conn = sqlite3.connect('FoundItBackend/foundit.db')
cursor = conn.cursor()

# Delete demo data
print("Cleaning demo data from database...")

# Delete demo users (those with demo emails)
cursor.execute("DELETE FROM users WHERE email IN ('john.doe@srmist.edu.in', 'jane.smith@srmist.edu.in', 'robert.johnson@srmist.edu.in', 'emily.williams@srmist.edu.in')")
demo_users_deleted = cursor.rowcount
print(f"Deleted {demo_users_deleted} demo users")

# Delete demo items (those with demo names)
cursor.execute("DELETE FROM items WHERE name IN ('Black Wallet', 'Samsung Galaxy Buds', 'Calculus Textbook', 'Silver Watch', 'House Keys', 'Blue Water Bottle', 'Laptop Charger', 'Student ID Card', 'Wireless Mouse', 'Sunglasses')")
demo_items_deleted = cursor.rowcount
print(f"Deleted {demo_items_deleted} demo items")

# Delete all matches
cursor.execute("DELETE FROM matches")
matches_deleted = cursor.rowcount
print(f"Deleted {matches_deleted} matches")

# Commit changes
conn.commit()

# Count remaining records
cursor.execute("SELECT COUNT(*) FROM users")
user_count = cursor.fetchone()[0]
cursor.execute("SELECT COUNT(*) FROM items")
item_count = cursor.fetchone()[0]

print(f"\nRemaining users: {user_count}")
print(f"Remaining items: {item_count}")

conn.close()

print("\nDatabase cleaned successfully!")