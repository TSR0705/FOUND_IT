import requests
import json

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

def search_items(category=None, type=None, location=None, start_date=None, end_date=None, keyword=None):
    print("Searching items...")
    params = {}
    if category:
        params["category"] = category
    if type:
        params["type"] = type
    if location:
        params["location"] = location
    if start_date:
        params["startDate"] = start_date
    if end_date:
        params["endDate"] = end_date
    if keyword:
        params["keyword"] = keyword
    
    response = requests.get(f"{BASE_URL}/items/search", params=params)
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

def update_item_status(item_id, status):
    print(f"Updating item {item_id} status to {status}...")
    data = {
        "status": status
    }
    response = requests.put(f"{BASE_URL}/items/{item_id}/status", json=data)
    print(f"Status Code: {response.status_code}")
    print(f"Response: {response.json()}")
    print()
    return response

def test_health():
    print("Testing Health Endpoint...")
    response = requests.get(f"{BASE_URL}/health")
    print(f"Status Code: {response.status_code}")
    print(f"Response: {response.json()}")
    print()
    return response

if __name__ == "__main__":
    print("Testing FoundIt Backend Item Endpoints")
    print("=" * 50)
    
    try:
        # Test health endpoint
        test_health()
        
        # Register a user for testing
        register_response = register_user("testuser", "testuser@srmist.edu.in", "password123")
        if register_response.status_code != 201:
            print("Failed to register user, exiting...")
            exit(1)
        
        user_id = register_response.json()["id"]
        
        # Create a lost item
        create_item(
            name="Water Bottle",
            description="Blue thermos water bottle",
            category="Accessories",
            location="Library",
            date="2023-10-15",
            type="LOST",
            owner_id=user_id,
            contact_info="testuser@srmist.edu.in"
        )
        
        # Create a found item
        create_item(
            name="Water Bottle",
            description="Blue thermos water bottle",
            category="Accessories",
            location="Cafeteria",
            date="2023-10-14",
            type="FOUND",
            owner_id=user_id,
            contact_info="testuser@srmist.edu.in"
        )
        
        # Search items
        search_items(category="Accessories")
        search_items(type="LOST")
        search_items(location="Library")
        search_items(keyword="Water")
        search_items(start_date="2023-10-10", end_date="2023-10-20")
        
        # Get matches
        get_matches(user_id)
        
        # Update item status
        update_item_status(1, "MATCHED")
        update_item_status(1, "RESOLVED")
        
        # Test invalid status update
        update_item_status(1, "INVALID_STATUS")
        
        # Test invalid item ID
        update_item_status(99999, "MATCHED")
        
        print("All tests completed!")
        
    except requests.exceptions.ConnectionError:
        print("Error: Could not connect to the server. Please make sure the FoundIt Backend server is running on port 7000.")
    except Exception as e:
        print(f"An error occurred: {e}")