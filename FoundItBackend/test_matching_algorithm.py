import requests
import json
import time

BASE_URL = "http://localhost:7070"

def register_user(username, email, password):
    print(f"Registering user {username}...")
    data = {
        "username": username,
        "email": email,
        "password": password
    }
    response = requests.post(f"{BASE_URL}/auth/register", json=data)
    print(f"Status Code: {response.status_code}")
    print(f"Response: {response.json()}")
    print()
    return response

def create_item(name, description, category, location, date, type, owner_id, contact_info):
    print(f"Creating item: {name}...")
    data = {
        "name": name,
        "description": description,
        "category": category,
        "location": location,
        "date": date,
        "type": type,
        "ownerId": owner_id,
        "contactInfo": contact_info
    }
    response = requests.post(f"{BASE_URL}/items", json=data)
    print(f"Status Code: {response.status_code}")
    print(f"Response: {response.json()}")
    print()
    return response

def get_matches(user_id):
    print(f"Getting matches for user {user_id}...")
    response = requests.get(f"{BASE_URL}/items/matches/{user_id}")
    print(f"Status Code: {response.status_code}")
    print(f"Response: {response.json()}")
    print()
    return response

def test_matching_algorithm():
    print("Testing Matching Algorithm")
    print("=" * 50)
    
    try:
        # Register a user for testing
        register_response = register_user("testuser", "testuser@srmist.edu.in", "password123")
        if register_response.status_code != 201:
            print("Failed to register user, exiting...")
            return
        
        user_id = register_response.json()["id"]
        
        print("Test Case 1: Items with high match score (should match)")
        print("-" * 30)
        
        # Create a lost item
        lost_item = create_item(
            name="Water Bottle",
            description="Blue thermos water bottle",
            category="Accessories",
            location="Library",
            date="2023-10-15",
            type="LOST",
            owner_id=user_id,
            contact_info="testuser@srmist.edu.in"
        )
        
        time.sleep(1)  # Small delay to ensure different timestamps
        
        # Create a found item with high match score
        # Same category (+0.5), same location (+0.3), date within 3 days (+0.2) = 1.0 score
        found_item = create_item(
            name="Water Bottle",
            description="Blue thermos water bottle found in library",
            category="Accessories",
            location="Library",
            date="2023-10-16",
            type="FOUND",
            owner_id=user_id,
            contact_info="testuser@srmist.edu.in"
        )
        
        print("Test Case 2: Items with low match score (should NOT match)")
        print("-" * 30)
        
        # Create another lost item
        lost_item2 = create_item(
            name="Laptop",
            description="MacBook Pro",
            category="Electronics",
            location="Cafeteria",
            date="2023-10-10",
            type="LOST",
            owner_id=user_id,
            contact_info="testuser@srmist.edu.in"
        )
        
        time.sleep(1)  # Small delay to ensure different timestamps
        
        # Create a found item with low match score
        # Different category (0), different location (0), date not within 3 days (0) = 0.0 score
        found_item2 = create_item(
            name="Laptop",
            description="MacBook Pro found in dormitory",
            category="Computers",
            location="Dormitory",
            date="2023-10-01",
            type="FOUND",
            owner_id=user_id,
            contact_info="testuser@srmist.edu.in"
        )
        
        print("Checking matches for user...")
        print("-" * 30)
        get_matches(user_id)
        
        print("Test completed!")
        print("Expected: Only the first pair (Water Bottle) should be matched with a score >= 0.8")
        
    except requests.exceptions.ConnectionError:
        print("Error: Could not connect to the server. Please make sure the FoundIt Backend server is running on port 7000.")
    except Exception as e:
        print(f"An error occurred: {e}")

if __name__ == "__main__":
    test_matching_algorithm()