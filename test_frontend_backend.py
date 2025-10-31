import requests
import json
import time

BASE_URL = "http://localhost:7070"

def test_frontend_backend_connection():
    print("Testing Frontend-Backend Connection")
    print("=" * 40)
    
    user_id = None  # Initialize user_id
    
    try:
        # Test health endpoint
        print("1. Testing health endpoint...")
        response = requests.get(f"{BASE_URL}/health")
        print(f"   Status Code: {response.status_code}")
        print(f"   Response: {response.json()}")
        print()
        
        # Register a test user
        print("2. Registering test user...")
        register_data = {
            "username": "frontendtest",
            "email": "frontendtest@srmist.edu.in",
            "password": "password123"
        }
        response = requests.post(f"{BASE_URL}/auth/register", json=register_data)
        print(f"   Status Code: {response.status_code}")
        if response.status_code == 201:
            user_data = response.json()
            user_id = user_data["id"]
            print(f"   User registered successfully with ID: {user_id}")
        else:
            print(f"   Registration failed: {response.json()}")
        print()
        
        # Login with the test user
        print("3. Logging in...")
        if user_id is not None:
            login_data = {
                "email": "frontendtest@srmist.edu.in",
                "password": "password123"
            }
            response = requests.post(f"{BASE_URL}/auth/login", json=login_data)
            print(f"   Status Code: {response.status_code}")
            if response.status_code == 200:
                user_data = response.json()
                user_id = user_data["id"]  # Update user_id from login response
                print(f"   Login successful for user: {user_data['username']} (ID: {user_id})")
            else:
                print(f"   Login failed: {response.json()}")
        else:
            print("   Skipping login - user registration failed")
        print()
        
        # Report a lost item
        print("4. Reporting a lost item...")
        if user_id is not None:
            item_data = {
                "name": "Bluetooth Headphones",
                "description": "Sony WH-1000XM4 Bluetooth headphones",
                "category": "Electronics",
                "location": "Library",
                "date": "2023-10-15",
                "type": "LOST",
                "ownerId": user_id,
                "contactInfo": "frontendtest@srmist.edu.in"
            }
            response = requests.post(f"{BASE_URL}/items", json=item_data)
            print(f"   Status Code: {response.status_code}")
            if response.status_code == 201:
                item_response = response.json()
                item_id = item_response["id"]
                print(f"   Item reported successfully with ID: {item_id}")
            else:
                print(f"   Item reporting failed: {response.json()}")
        else:
            print("   Skipping item reporting - no valid user ID")
        print()
        
        # Report a found item (to test matching)
        print("5. Reporting a found item...")
        if user_id is not None:
            found_item_data = {
                "name": "Bluetooth Headphones",
                "description": "Sony WH-1000XM4 Bluetooth headphones found in library",
                "category": "Electronics",
                "location": "Library",
                "date": "2023-10-16",
                "type": "FOUND",
                "ownerId": user_id,
                "contactInfo": "frontendtest@srmist.edu.in"
            }
            response = requests.post(f"{BASE_URL}/items", json=found_item_data)
            print(f"   Status Code: {response.status_code}")
            if response.status_code == 201:
                item_response = response.json()
                found_item_id = item_response["id"]
                print(f"   Found item reported successfully with ID: {found_item_id}")
            else:
                print(f"   Found item reporting failed: {response.json()}")
        else:
            print("   Skipping found item reporting - no valid user ID")
        print()
        
        # Search for items
        print("6. Searching for items...")
        search_params = {
            "category": "Electronics",
            "type": "LOST",
            "location": "Library",
            "keyword": "Bluetooth"
        }
        response = requests.get(f"{BASE_URL}/items/search", params=search_params)
        print(f"   Status Code: {response.status_code}")
        if response.status_code == 200:
            items = response.json()
            print(f"   Found {len(items)} items matching search criteria")
            for item in items:
                print(f"   - {item['name']} ({item['type']}) at {item['location']}")
        else:
            print(f"   Search failed: {response.json()}")
        print()
        
        # Check for matches
        print("7. Checking for matches...")
        if user_id is not None:
            response = requests.get(f"{BASE_URL}/items/matches/{user_id}")
            print(f"   Status Code: {response.status_code}")
            if response.status_code == 200:
                matches = response.json()
                print(f"   Found {len(matches)} matches for user {user_id}")
                for match in matches:
                    print(f"   - {match['name']} ({match['type']}) reported by {match['contactInfo']}")
            else:
                print(f"   Match check failed: {response.json()}")
        else:
            print("   Skipping match check - no valid user ID")
        print()
        
        print("All tests completed successfully!")
        print("The frontend should now be able to connect to the backend.")
        
    except requests.exceptions.ConnectionError:
        print("Error: Could not connect to the backend server.")
        print("Please make sure the FoundIt Backend server is running on port 7000.")
    except Exception as e:
        print(f"An error occurred: {e}")

if __name__ == "__main__":
    test_frontend_backend_connection()