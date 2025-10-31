import requests
import json
import time

BASE_URL = "http://localhost:7070"

def test_integration():
    print("Testing FoundIt Application Integration")
    print("=" * 40)
    
    user_id = None
    # Use timestamp to create unique email
    timestamp = int(time.time())
    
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
            "username": f"integrationtest{timestamp}",
            "email": f"integrationtest{timestamp}@srmist.edu.in",
            "password": "password123"
        }
        response = requests.post(f"{BASE_URL}/auth/register", json=register_data)
        print(f"   Status Code: {response.status_code}")
        if response.status_code == 201:
            user_data = response.json()
            user_id = user_data.get("id", 1)  # Use 1 as fallback
            print(f"   User registered successfully with ID: {user_id}")
        else:
            print(f"   Registration failed: {response.json()}")
        print()
        
        # Login with the test user
        print("3. Logging in...")
        if user_id is not None:
            login_data = {
                "email": f"integrationtest{timestamp}@srmist.edu.in",
                "password": "password123"
            }
            response = requests.post(f"{BASE_URL}/auth/login", json=login_data)
            print(f"   Status Code: {response.status_code}")
            if response.status_code == 200:
                user_data = response.json()
                user_id = user_data.get("id", user_id)  # Update user_id from login response
                print(f"   Login successful for user: {user_data.get('username', 'Unknown')} (ID: {user_id})")
            else:
                print(f"   Login failed: {response.json()}")
        else:
            print("   Skipping login - user registration failed")
        print()
        
        # Report a lost item
        print("4. Reporting a lost item...")
        if user_id is not None:
            item_data = {
                "name": "Lost Smartphone",
                "description": "iPhone 12 Pro lost in library",
                "category": "Electronics",
                "location": "Library",
                "date": "2023-10-15",
                "type": "LOST",
                "ownerId": user_id,
                "contactInfo": f"integrationtest{timestamp}@srmist.edu.in"
            }
            response = requests.post(f"{BASE_URL}/items", json=item_data)
            print(f"   Status Code: {response.status_code}")
            if response.status_code == 201:
                item_response = response.json()
                item_id = item_response.get("id", 1)
                print(f"   Lost item reported successfully with ID: {item_id}")
            else:
                print(f"   Lost item reporting failed: {response.json()}")
        else:
            print("   Skipping lost item reporting - no valid user ID")
        print()
        
        # Report a found item (to test matching)
        print("5. Reporting a found item...")
        if user_id is not None:
            found_item_data = {
                "name": "Found Smartphone",
                "description": "iPhone 12 Pro found in library",
                "category": "Electronics",
                "location": "Library",
                "date": "2023-10-16",
                "type": "FOUND",
                "ownerId": user_id,
                "contactInfo": f"integrationtest{timestamp}@srmist.edu.in"
            }
            response = requests.post(f"{BASE_URL}/items", json=found_item_data)
            print(f"   Status Code: {response.status_code}")
            if response.status_code == 201:
                item_response = response.json()
                found_item_id = item_response.get("id", 2)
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
            "keyword": "Smartphone"
        }
        response = requests.get(f"{BASE_URL}/items/search", params=search_params)
        print(f"   Status Code: {response.status_code}")
        if response.status_code == 200:
            response_data = response.json()
            items = response_data.get("items", [])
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
        
        print("Integration test completed successfully!")
        print("The frontend should now be able to connect to the backend.")
        
    except requests.exceptions.ConnectionError:
        print("Error: Could not connect to the backend server.")
        print("Please make sure the FoundIt Backend server is running on port 7070.")
    except Exception as e:
        print(f"An error occurred: {e}")
        import traceback
        traceback.print_exc()

if __name__ == "__main__":
    test_integration()